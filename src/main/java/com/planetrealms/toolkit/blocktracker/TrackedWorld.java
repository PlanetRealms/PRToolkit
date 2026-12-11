package com.planetrealms.toolkit.blocktracker;

import com.planetrealms.toolkit.blocktracker.data.ChunkMap;
import com.planetrealms.toolkit.blocktracker.object.TrackedChunk;
import org.bukkit.Chunk;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class TrackedWorld {
    public static final NamespacedKey DATA_KEY = new NamespacedKey("prtoolkit", "tracked_blocks");
    private static final NamespacedKey LEGACY_DATA_KEY = new NamespacedKey("blocktracker", "data");

    private final ChunkMap chunkMap = new ChunkMap();

    public void initializeChunk(final @NotNull Chunk chunk) {
        final PersistentDataContainer pdc = chunk.getPersistentDataContainer();
        int[] data = pdc.get(DATA_KEY, PersistentDataType.INTEGER_ARRAY);
        if (data == null) {
            data = pdc.get(LEGACY_DATA_KEY, PersistentDataType.INTEGER_ARRAY);
        }
        this.chunkMap.put(chunk.getX(), chunk.getZ(), new TrackedChunk(data));
    }

    public void terminateChunk(final @NotNull Chunk chunk) {
        final TrackedChunk trackedChunk = this.chunkMap.remove(chunk.getX(), chunk.getZ());
        if (trackedChunk == null) {
            return;
        }

        final PersistentDataContainer pdc = chunk.getPersistentDataContainer();
        pdc.remove(LEGACY_DATA_KEY);
        if (trackedChunk.isEmpty()) {
            pdc.remove(DATA_KEY);
        } else {
            pdc.set(DATA_KEY, PersistentDataType.INTEGER_ARRAY, trackedChunk.toIntArray());
        }
    }

    public boolean isTrackedByBlock(final @NotNull Block block) {
        final TrackedChunk chunk = this.getOrInitializeChunk(block.getWorld(), block.getX(), block.getZ());
        return chunk != null && chunk.isTracked(block.getX(), block.getY(), block.getZ());
    }

    public boolean trackByBlock(final @NotNull Block block) {
        final TrackedChunk chunk = this.getOrInitializeChunk(block.getWorld(), block.getX(), block.getZ());
        return chunk != null && chunk.track(block.getX(), block.getY(), block.getZ());
    }

    public boolean trackByState(final @NotNull BlockState state) {
        final TrackedChunk chunk = this.getOrInitializeChunk(state.getWorld(), state.getX(), state.getZ());
        return chunk != null && chunk.track(state.getX(), state.getY(), state.getZ());
    }

    public boolean untrackByBlock(final @NotNull Block block) {
        final TrackedChunk chunk = this.getOrInitializeChunk(block.getWorld(), block.getX(), block.getZ());
        return chunk != null && chunk.untrack(block.getX(), block.getY(), block.getZ());
    }

    public boolean untrackByState(final @NotNull BlockState state) {
        final TrackedChunk chunk = this.getOrInitializeChunk(state.getWorld(), state.getX(), state.getZ());
        return chunk != null && chunk.untrack(state.getX(), state.getY(), state.getZ());
    }

    private @Nullable TrackedChunk getOrInitializeChunk(final @NotNull World world, final int blockX, final int blockZ) {
        final int chunkX = blockX >> 4;
        final int chunkZ = blockZ >> 4;
        final TrackedChunk existing = this.chunkMap.get(chunkX, chunkZ);
        if (existing != null) {
            return existing;
        }

        if (!world.isChunkLoaded(chunkX, chunkZ)) {
            return null;
        }

        final Chunk chunk = world.getChunkAt(chunkX, chunkZ);
        this.initializeChunk(chunk);
        return this.chunkMap.get(chunkX, chunkZ);
    }
}
