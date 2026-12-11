package com.planetrealms.toolkit.blocktracker;

import com.planetrealms.toolkit.blocktracker.data.WorldMap;
import com.planetrealms.toolkit.blocktracker.event.BlockChangeCause;
import com.planetrealms.toolkit.blocktracker.event.BlockChangeEvent;
import com.planetrealms.toolkit.blocktracker.event.BlockChangeType;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@SuppressWarnings("UnusedReturnValue")
public final class BlockTrackingManager {
    private final WorldMap worldMap = new WorldMap();

    public void initializeWorld(final @NotNull World world) {
        final TrackedWorld trackedWorld = new TrackedWorld();
        for (final Chunk chunk : world.getLoadedChunks()) {
            trackedWorld.initializeChunk(chunk);
        }
        this.worldMap.put(world.getUID(), trackedWorld);
    }

    public void terminateWorld(final @NotNull World world) {
        final TrackedWorld trackedWorld = this.worldMap.remove(world.getUID());
        if (trackedWorld == null) {
            return;
        }
        for (final Chunk chunk : world.getLoadedChunks()) {
            trackedWorld.terminateChunk(chunk);
        }
    }

    public void initializeChunk(final @NotNull Chunk chunk) {
        final TrackedWorld trackedWorld = this.getOrInitializeWorld(chunk.getWorld());
        trackedWorld.initializeChunk(chunk);
    }

    public void terminateChunk(final @NotNull Chunk chunk) {
        final TrackedWorld trackedWorld = this.worldMap.get(chunk.getWorld().getUID());
        if (trackedWorld != null) {
            trackedWorld.terminateChunk(chunk);
        }
    }

    public void initializeLoadedWorlds() {
        Bukkit.getWorlds().forEach(this::initializeWorld);
    }

    public void terminateLoadedWorlds() {
        Bukkit.getWorlds().forEach(this::terminateWorld);
    }

    public boolean isTrackedByBlock(final @NotNull Block block) {
        return this.getOrInitializeWorld(block.getWorld()).isTrackedByBlock(block);
    }

    public boolean trackByBlock(final @NotNull Block block, final @NotNull BlockChangeCause cause) {
        if (!this.getOrInitializeWorld(block.getWorld()).trackByBlock(block)) {
            return false;
        }
        BlockTrackerAPI.notifyTrackedBlockChanged(
                new BlockChangeEvent(block, BlockChangeType.CREATED, cause, false)
        );
        return true;
    }

    public void trackByStates(final @NotNull Iterable<BlockState> states, final @NotNull BlockChangeCause cause) {
        for (final BlockState state : states) {
            if (this.getOrInitializeWorld(state.getWorld()).trackByState(state)) {
                BlockTrackerAPI.notifyTrackedBlockChanged(
                        new BlockChangeEvent(state.getBlock(), BlockChangeType.CREATED, cause, false)
                );
            }
        }
    }

    public boolean untrackByBlock(final @NotNull Block block, final @NotNull BlockChangeCause cause) {
        if (!this.getOrInitializeWorld(block.getWorld()).untrackByBlock(block)) {
            return false;
        }
        BlockTrackerAPI.notifyTrackedBlockChanged(
                new BlockChangeEvent(block, BlockChangeType.REMOVED, cause, false)
        );
        return true;
    }

    public void untrackByBlocks(final @NotNull Iterable<Block> blocks, final @NotNull BlockChangeCause cause) {
        for (final Block block : blocks) {
            this.untrackByBlock(block, cause);
        }
    }

    public void untrackByStates(final @NotNull Iterable<BlockState> states, final @NotNull BlockChangeCause cause) {
        for (final BlockState state : states) {
            if (this.getOrInitializeWorld(state.getWorld()).untrackByState(state)) {
                BlockTrackerAPI.notifyTrackedBlockChanged(
                        new BlockChangeEvent(state.getBlock(), BlockChangeType.REMOVED, cause, false)
                );
            }
        }
    }

    public boolean move(final @NotNull Block from, final @NotNull Block to, final @NotNull BlockChangeCause cause) {
        final TrackedWorld fromWorld = this.getOrInitializeWorld(from.getWorld());
        if (!fromWorld.untrackByBlock(from)) {
            return false;
        }
        this.getOrInitializeWorld(to.getWorld()).trackByBlock(to);
        BlockTrackerAPI.notifyTrackedBlockChanged(
                new BlockChangeEvent(from, BlockChangeType.MOVED, cause, to, null, false)
        );
        return true;
    }

    void handlePistonExtend(
            final @NotNull Block piston,
            final @NotNull List<Block> blocks,
            final @NotNull BlockFace direction
    ) {
        final Block pistonHead = piston.getRelative(direction);
        final boolean pistonTracked = this.isTrackedByBlock(piston);
        final BlockChangeEvent headEvent = this.createSetTrackedEvent(pistonHead, pistonTracked, BlockChangeCause.PISTON);

        this.shiftByBlockList(
                blocks,
                direction,
                headEvent == null ? List.of() : List.of(headEvent),
                () -> {
                    final TrackedWorld world = this.getOrInitializeWorld(pistonHead.getWorld());
                    if (pistonTracked) {
                        world.trackByBlock(pistonHead);
                    } else {
                        world.untrackByBlock(pistonHead);
                    }
                }
        );
    }

    void handlePistonRetract(
            final @NotNull Block piston,
            final boolean sticky,
            final @NotNull List<Block> blocks,
            final @NotNull BlockFace direction
    ) {
        final Block pistonHead = piston.getRelative(direction.getOppositeFace());
        final boolean removeHead = this.isTrackedByBlock(piston) && this.isTrackedByBlock(pistonHead);
        final List<BlockChangeEvent> extraEvents = removeHead
                ? List.of(new BlockChangeEvent(pistonHead, BlockChangeType.REMOVED, BlockChangeCause.PISTON, false))
                : List.of();
        final Runnable extraMutation = removeHead
                ? () -> this.getOrInitializeWorld(pistonHead.getWorld()).untrackByBlock(pistonHead)
                : null;

        if (!sticky) {
            if (extraMutation != null) {
                extraMutation.run();
                BlockTrackerAPI.notifyTrackedBlockChanged(extraEvents.getFirst());
            }
            return;
        }

        this.shiftByBlockList(blocks, direction, extraEvents, extraMutation);
    }

    private void shiftByBlockList(
            final @NotNull List<Block> blocks,
            final @NotNull BlockFace direction,
            final @NotNull List<BlockChangeEvent> extraEvents,
            final @Nullable Runnable extraMutation
    ) {
        final ObjectList<Block> originalBlocks = new ObjectArrayList<>(blocks);
        final int size = originalBlocks.size();
        final boolean[] wasTracked = new boolean[size];
        final ObjectList<Block> targetBlocks = new ObjectArrayList<>(size);
        final Set<Block> originalSet = new HashSet<>(originalBlocks);
        final List<BlockChangeEvent> events = new ArrayList<>();

        for (int i = 0; i < size; i++) {
            final Block block = originalBlocks.get(i);
            final Block targetBlock = block.getRelative(direction);
            final boolean tracked = this.isTrackedByBlock(block);

            wasTracked[i] = tracked;
            targetBlocks.add(targetBlock);

            if (tracked) {
                events.add(new BlockChangeEvent(block, BlockChangeType.MOVED, BlockChangeCause.PISTON, targetBlock, null, false));
            } else if (!originalSet.contains(targetBlock) && this.isTrackedByBlock(targetBlock)) {
                events.add(new BlockChangeEvent(targetBlock, BlockChangeType.REMOVED, BlockChangeCause.PISTON, false));
            }
        }

        events.addAll(extraEvents);

        for (final Block block : originalBlocks) {
            this.getOrInitializeWorld(block.getWorld()).untrackByBlock(block);
        }

        for (int i = 0; i < size; i++) {
            final Block targetBlock = targetBlocks.get(i);
            final TrackedWorld world = this.getOrInitializeWorld(targetBlock.getWorld());
            if (wasTracked[i]) {
                world.trackByBlock(targetBlock);
            } else {
                world.untrackByBlock(targetBlock);
            }
        }

        if (extraMutation != null) {
            extraMutation.run();
        }

        for (final BlockChangeEvent event : events) {
            BlockTrackerAPI.notifyTrackedBlockChanged(event);
        }
    }

    private @Nullable BlockChangeEvent createSetTrackedEvent(
            final @NotNull Block block,
            final boolean tracked,
            final @NotNull BlockChangeCause cause
    ) {
        final boolean currentlyTracked = this.isTrackedByBlock(block);
        if (currentlyTracked == tracked) {
            return null;
        }
        return new BlockChangeEvent(
                block,
                tracked ? BlockChangeType.CREATED : BlockChangeType.REMOVED,
                cause,
                false
        );
    }

    private @NotNull TrackedWorld getOrInitializeWorld(final @NotNull World world) {
        final UUID worldId = world.getUID();
        final TrackedWorld existing = this.worldMap.get(worldId);
        if (existing != null) {
            return existing;
        }
        this.initializeWorld(world);
        return this.worldMap.get(worldId);
    }
}
