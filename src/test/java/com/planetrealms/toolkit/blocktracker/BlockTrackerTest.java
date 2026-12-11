package com.planetrealms.toolkit.blocktracker;

import com.planetrealms.toolkit.blocktracker.data.ChunkMap;
import com.planetrealms.toolkit.blocktracker.data.PositionSet;
import com.planetrealms.toolkit.blocktracker.event.BlockChangeCause;
import com.planetrealms.toolkit.blocktracker.event.BlockChangeEvent;
import com.planetrealms.toolkit.blocktracker.event.BlockChangeType;
import com.planetrealms.toolkit.blocktracker.object.TrackedChunk;
import com.planetrealms.toolkit.utils.BlockUtils;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

class BlockTrackerTest {

    @AfterEach
    void tearDown() {
        BlockTrackerAPI.clearCallbacks();
        BlockTrackerAPI.setInstance(null, null);
    }

    @Test
    void positionSetAndTrackedChunkRoundTripPositiveAndNegativeCoordinates() {
        final TrackedChunk chunk = new TrackedChunk(null);
        assertTrue(chunk.isEmpty());

        assertTrue(chunk.track(0, 64, 0));
        assertFalse(chunk.track(0, 64, 0));
        assertTrue(chunk.track(-1, -64, -15));
        assertTrue(chunk.track(15, 319, 15));

        assertTrue(chunk.isTracked(0, 64, 0));
        assertTrue(chunk.isTracked(-1, -64, -15));
        assertTrue(chunk.isTracked(15, 319, 15));
        assertFalse(chunk.isTracked(1, 64, 0));

        final TrackedChunk restored = new TrackedChunk(chunk.toIntArray());
        assertTrue(restored.isTracked(0, 64, 0));
        assertTrue(restored.isTracked(-1, -64, -15));
        assertTrue(restored.isTracked(15, 319, 15));

        assertTrue(restored.untrack(-1, -64, -15));
        assertFalse(restored.isTracked(-1, -64, -15));
        assertEquals(PositionSet.blockKey(-1, -64, -15), PositionSet.blockKey(15, -64, 1));
    }

    @Test
    void chunkMapIndexesByChunkAndBlockCoordinatesAndRemovesCleanly() {
        final ChunkMap map = new ChunkMap();
        final TrackedChunk chunk = new TrackedChunk(null);
        map.put(-2, 3, chunk);

        assertSame(chunk, map.get(-2, 3));
        assertSame(chunk, map.getByBlock(-17, 48));
        assertSame(chunk, map.getByBlock(-32, 63));
        assertNull(map.getByBlock(-16, 48));

        assertSame(chunk, map.remove(-2, 3));
        assertNull(map.get(-2, 3));
    }

    @Test
    void blockChangeEventRespectsCancellationSupportedFlag() {
        final Block block = stubBlock(Material.STONE);

        final BlockChangeEvent cancellable = new BlockChangeEvent(
                block, BlockChangeType.CREATED, BlockChangeCause.PLAYER_PLACE, null, Material.STONE, true
        );
        cancellable.setCancelled(true);
        assertTrue(cancellable.isCancelled());

        final BlockChangeEvent notificationOnly = new BlockChangeEvent(
                block, BlockChangeType.REMOVED, BlockChangeCause.LIQUID_FLOW, null, Material.WATER, false
        );
        notificationOnly.setCancelled(true);
        assertFalse(notificationOnly.isCancelled());
    }

    @Test
    void apiChannelsDispatchAndIsolateGuardWorldAndTrackedCallbacks() {
        final Block block = stubBlock(Material.WHEAT);
        final List<String> log = new ArrayList<>();

        final Consumer<BlockChangeEvent> guard = event -> {
            log.add("guard:" + event.getCause());
            if (event.getCause() == BlockChangeCause.LIQUID_FLOW) {
                event.setCancelled(true);
            }
        };
        final Consumer<BlockChangeEvent> worldCb = event -> log.add("world:" + event.getChangeType() + ":" + event.getCause());
        final Consumer<BlockChangeEvent> trackedCb = event -> log.add("tracked:" + event.getChangeType() + ":" + event.getCause());

        BlockTrackerAPI.registerBlockGuard(guard);
        BlockTrackerAPI.registerWorldBlockChangedCallback(worldCb);
        BlockTrackerAPI.registerTrackedBlockChangedCallback(trackedCb);

        assertFalse(BlockTrackerAPI.callBlockGuards(
                new BlockChangeEvent(block, BlockChangeType.CREATED, BlockChangeCause.LIQUID_FLOW)
        ));
        assertTrue(BlockTrackerAPI.callBlockGuards(
                new BlockChangeEvent(block, BlockChangeType.CREATED, BlockChangeCause.PLAYER_PLACE)
        ));

        BlockTrackerAPI.notifyWorldBlockChanged(
                new BlockChangeEvent(block, BlockChangeType.REMOVED, BlockChangeCause.PHYSICS_DESTROY, false)
        );
        BlockTrackerAPI.notifyTrackedBlockChanged(
                new BlockChangeEvent(block, BlockChangeType.REMOVED, BlockChangeCause.GROWTH, false)
        );

        assertEquals(
                List.of(
                        "guard:LIQUID_FLOW",
                        "guard:PLAYER_PLACE",
                        "world:REMOVED:PHYSICS_DESTROY",
                        "tracked:REMOVED:GROWTH"
                ),
                log
        );

        BlockTrackerAPI.unregisterBlockGuard(guard);
        BlockTrackerAPI.unregisterWorldBlockChangedCallback(worldCb);
        BlockTrackerAPI.unregisterTrackedBlockChangedCallback(trackedCb);

        assertFalse(BlockTrackerAPI.hasBlockGuards());
        assertFalse(BlockTrackerAPI.hasWorldBlockChangedCallbacks());
        assertFalse(BlockTrackerAPI.hasTrackedBlockChangedCallbacks());
    }

    @Test
    void resolveBucketMaterialMapsAllBucketTypes() {
        assertEquals(Material.WATER, BlockUtils.resolveBucketMaterial(Material.WATER_BUCKET));
        assertEquals(Material.WATER, BlockUtils.resolveBucketMaterial(Material.AXOLOTL_BUCKET));
        assertEquals(Material.WATER, BlockUtils.resolveBucketMaterial(Material.COD_BUCKET));
        assertEquals(Material.LAVA, BlockUtils.resolveBucketMaterial(Material.LAVA_BUCKET));
        assertEquals(Material.POWDER_SNOW, BlockUtils.resolveBucketMaterial(Material.POWDER_SNOW_BUCKET));
        assertEquals(Material.STONE, BlockUtils.resolveBucketMaterial(Material.STONE));
    }

    private static Block stubBlock(final Material material) {
        return (Block) Proxy.newProxyInstance(
                Block.class.getClassLoader(),
                new Class<?>[]{Block.class},
                (_, method, _) -> switch (method.getName()) {
                    case "getType" -> material;
                    default -> throw new UnsupportedOperationException(method.getName());
                }
        );
    }
}
