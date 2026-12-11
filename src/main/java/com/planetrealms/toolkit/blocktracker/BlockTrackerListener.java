package com.planetrealms.toolkit.blocktracker;

import com.destroystokyo.paper.event.block.BlockDestroyEvent;
import com.planetrealms.toolkit.blocktracker.event.BlockChangeCause;
import com.planetrealms.toolkit.blocktracker.event.BlockChangeEvent;
import com.planetrealms.toolkit.blocktracker.event.BlockChangeType;
import com.planetrealms.toolkit.utils.BlockUtils;
import io.papermc.paper.event.block.BlockBreakBlockEvent;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Directional;
import org.bukkit.block.data.type.Bed;
import org.bukkit.block.data.type.Piston;
import org.bukkit.block.data.type.PistonHead;
import org.bukkit.block.data.type.SmallDripleaf;
import org.bukkit.block.data.type.Stairs;
import org.bukkit.block.data.type.TrapDoor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockBurnEvent;
import org.bukkit.event.block.BlockDispenseEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockFadeEvent;
import org.bukkit.event.block.BlockFertilizeEvent;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.block.BlockGrowEvent;
import org.bukkit.event.block.BlockMultiPlaceEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.BlockSpreadEvent;
import org.bukkit.event.block.EntityBlockFormEvent;
import org.bukkit.event.block.LeavesDecayEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.event.world.StructureGrowEvent;
import org.bukkit.event.world.WorldLoadEvent;
import org.bukkit.event.world.WorldUnloadEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class BlockTrackerListener implements Listener {
    private static final String FALLING_BLOCK_METADATA_KEY = "prtoolkit_block_tracker";

    private final Plugin plugin;
    private final BlockTrackingManager trackingManager;

    BlockTrackerListener(final @NotNull Plugin plugin, final @NotNull BlockTrackingManager trackingManager) {
        this.plugin = plugin;
        this.trackingManager = trackingManager;
    }

    // =========================================================================
    // World & Chunk Lifecycle
    // =========================================================================

    @EventHandler
    public void onWorldLoad(final @NotNull WorldLoadEvent event) {
        this.trackingManager.initializeWorld(event.getWorld());
    }

    @EventHandler
    public void onWorldUnload(final @NotNull WorldUnloadEvent event) {
        this.trackingManager.terminateWorld(event.getWorld());
    }

    @EventHandler
    public void onChunkLoad(final @NotNull ChunkLoadEvent event) {
        this.trackingManager.initializeChunk(event.getChunk());
    }

    @EventHandler
    public void onChunkUnload(final @NotNull ChunkUnloadEvent event) {
        this.trackingManager.terminateChunk(event.getChunk());
    }

    // =========================================================================
    // Phase 1: Pre-Change World Guards (EventPriority.LOWEST, ALL blocks)
    // =========================================================================

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onBlockPlaceGuard(final @NotNull BlockPlaceEvent event) {
        if (event instanceof BlockMultiPlaceEvent || !BlockTrackerAPI.hasBlockGuards()) return;

        final Block block = event.getBlockPlaced();
        if (!callGuard(block, BlockChangeType.CREATED, BlockChangeCause.PLAYER_PLACE, null, block.getType())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onBlockMultiPlaceGuard(final @NotNull BlockMultiPlaceEvent event) {
        if (!BlockTrackerAPI.hasBlockGuards()) return;

        for (final BlockState state : event.getReplacedBlockStates()) {
            final Block block = state.getBlock();
            if (!callGuard(block, BlockChangeType.CREATED, BlockChangeCause.PLAYER_PLACE, null, block.getType())) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onBlockBreakGuard(final @NotNull BlockBreakEvent event) {
        if (!BlockTrackerAPI.hasBlockGuards()) return;

        for (final Block block : resolveMultiBlock(event.getBlock())) {
            if (!callGuard(block, BlockChangeType.REMOVED, BlockChangeCause.PLAYER_BREAK, null, Material.AIR)) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onPlayerBucketEmptyGuard(final @NotNull PlayerBucketEmptyEvent event) {
        if (!BlockTrackerAPI.hasBlockGuards()) return;

        final Material placed = BlockUtils.resolveBucketMaterial(event.getBucket());
        if (!callGuard(event.getBlock(), BlockChangeType.CREATED, BlockChangeCause.BUCKET_EMPTY, null, placed)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onPlayerBucketFillGuard(final @NotNull PlayerBucketFillEvent event) {
        if (!BlockTrackerAPI.hasBlockGuards()) return;

        if (!callGuard(event.getBlock(), BlockChangeType.REMOVED, BlockChangeCause.BUCKET_FILL, null, Material.AIR)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onPistonExtendGuard(final @NotNull BlockPistonExtendEvent event) {
        if (!BlockTrackerAPI.hasBlockGuards()) return;

        final BlockFace direction = event.getDirection();
        final Block pistonHead = event.getBlock().getRelative(direction);
        if (!callGuard(pistonHead, BlockChangeType.CREATED, BlockChangeCause.PISTON, null, Material.PISTON_HEAD)) {
            event.setCancelled(true);
            return;
        }

        for (final Block block : event.getBlocks()) {
            final Block destination = block.getRelative(direction);
            if (!callGuard(block, BlockChangeType.MOVED, BlockChangeCause.PISTON, destination, block.getType())) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onPistonRetractGuard(final @NotNull BlockPistonRetractEvent event) {
        if (!BlockTrackerAPI.hasBlockGuards()) return;

        final BlockFace direction = event.getDirection();
        final Block pistonHead = event.getBlock().getRelative(direction.getOppositeFace());
        if (!callGuard(pistonHead, BlockChangeType.REMOVED, BlockChangeCause.PISTON, null, Material.AIR)) {
            event.setCancelled(true);
            return;
        }

        if (!event.isSticky()) return;

        for (final Block block : event.getBlocks()) {
            final Block destination = block.getRelative(direction);
            if (!callGuard(block, BlockChangeType.MOVED, BlockChangeCause.PISTON, destination, block.getType())) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onBlockFromToGuard(final @NotNull BlockFromToEvent event) {
        if (!BlockTrackerAPI.hasBlockGuards()) return;

        final Block from = event.getBlock();
        final Block to = event.getToBlock();
        if (from.getType() == Material.DRAGON_EGG) {
            if (!callGuard(from, BlockChangeType.MOVED, BlockChangeCause.DRAGON_EGG, to, Material.DRAGON_EGG)) {
                event.setCancelled(true);
            }
            return;
        }

        if (!callGuard(to, BlockChangeType.CREATED, BlockChangeCause.LIQUID_FLOW, null, from.getType())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onBlockDispenseGuard(final @NotNull BlockDispenseEvent event) {
        if (!BlockTrackerAPI.hasBlockGuards()) return;

        final Block dispenser = event.getBlock();
        if (dispenser.getType() != Material.DISPENSER) return;
        if (!(dispenser.getBlockData() instanceof Directional directional)) return;

        final Material itemType = event.getItem().getType();
        final Block target = dispenser.getRelative(directional.getFacing());
        if (itemType == Material.BUCKET) {
            if (!callGuard(target, BlockChangeType.REMOVED, BlockChangeCause.DISPENSER, null, Material.AIR)) {
                event.setCancelled(true);
            }
            return;
        }

        if (isDispenserBlockPlacingItem(itemType)) {
            final Material placed = BlockUtils.resolveBucketMaterial(itemType);
            if (!callGuard(target, BlockChangeType.CREATED, BlockChangeCause.DISPENSER, null, placed)) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onEntityExplodeGuard(final @NotNull EntityExplodeEvent event) {
        if (!BlockTrackerAPI.hasBlockGuards()) return;

        event.blockList().removeIf(
                block -> !callGuard(block, BlockChangeType.REMOVED, BlockChangeCause.EXPLOSION, null, Material.AIR)
        );
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onBlockExplodeGuard(final @NotNull BlockExplodeEvent event) {
        if (!BlockTrackerAPI.hasBlockGuards()) return;

        event.blockList().removeIf(
                block -> !callGuard(block, BlockChangeType.REMOVED, BlockChangeCause.EXPLOSION, null, Material.AIR)
        );
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onStructureGrowGuard(final @NotNull StructureGrowEvent event) {
        if (!BlockTrackerAPI.hasBlockGuards()) return;

        for (final BlockState state : event.getBlocks()) {
            if (!callGuard(state.getBlock(), BlockChangeType.CREATED, BlockChangeCause.STRUCTURE_GROW, null, state.getType())) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onBlockFertilizeGuard(final @NotNull BlockFertilizeEvent event) {
        if (!BlockTrackerAPI.hasBlockGuards()) return;

        event.getBlocks().removeIf(
                state -> !callGuard(state.getBlock(), BlockChangeType.CREATED, BlockChangeCause.FERTILIZE, null, state.getType())
        );
        if (event.getBlocks().isEmpty()) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onBlockSpreadGuard(final @NotNull BlockSpreadEvent event) {
        if (!BlockTrackerAPI.hasBlockGuards()) return;

        if (!callGuard(event.getBlock(), BlockChangeType.CREATED, BlockChangeCause.SPREAD, null, event.getNewState().getType())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onEntityBlockFormGuard(final @NotNull EntityBlockFormEvent event) {
        if (!BlockTrackerAPI.hasBlockGuards()) return;

        if (!callGuard(event.getBlock(), BlockChangeType.CREATED, BlockChangeCause.ENTITY_CHANGE, null, event.getNewState().getType())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onEntityChangeBlockGuard(final @NotNull EntityChangeBlockEvent event) {
        if (!BlockTrackerAPI.hasBlockGuards()) return;

        final Block block = event.getBlock();
        final Material to = event.getTo();
        final BlockChangeCause cause = event.getEntity() instanceof FallingBlock
                ? BlockChangeCause.FALLING_BLOCK
                : BlockChangeCause.ENTITY_CHANGE;
        final BlockChangeType type = to.isAir() ? BlockChangeType.REMOVED : BlockChangeType.CREATED;

        if (!callGuard(block, type, cause, null, to)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onBlockBurnGuard(final @NotNull BlockBurnEvent event) {
        if (!BlockTrackerAPI.hasBlockGuards()) return;

        if (!callGuard(event.getBlock(), BlockChangeType.REMOVED, BlockChangeCause.BURN, null, Material.AIR)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onBlockFadeGuard(final @NotNull BlockFadeEvent event) {
        if (!BlockTrackerAPI.hasBlockGuards()) return;

        if (!callGuard(event.getBlock(), BlockChangeType.REMOVED, BlockChangeCause.FADE, null, event.getNewState().getType())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onLeavesDecayGuard(final @NotNull LeavesDecayEvent event) {
        if (!BlockTrackerAPI.hasBlockGuards()) return;

        if (!callGuard(event.getBlock(), BlockChangeType.REMOVED, BlockChangeCause.DECAY, null, Material.AIR)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onBlockDestroyGuard(final @NotNull BlockDestroyEvent event) {
        if (!BlockTrackerAPI.hasBlockGuards()) return;

        if (!callGuard(event.getBlock(), BlockChangeType.REMOVED, BlockChangeCause.PHYSICS_DESTROY, null, event.getNewState().getMaterial())) {
            event.setCancelled(true);
        }
    }

    // =========================================================================
    // Phase 2: Post-Change Tracking & World Notifications (EventPriority.MONITOR)
    // =========================================================================

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockPlaceMonitor(final @NotNull BlockPlaceEvent event) {
        if (event instanceof BlockMultiPlaceEvent) return;

        final Block block = event.getBlockPlaced();
        this.trackingManager.trackByBlock(block, BlockChangeCause.PLAYER_PLACE);
        notifyWorld(block, BlockChangeType.CREATED, BlockChangeCause.PLAYER_PLACE, null, block.getType());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockMultiPlaceMonitor(final @NotNull BlockMultiPlaceEvent event) {
        final List<BlockState> states = event.getReplacedBlockStates();
        this.trackingManager.trackByStates(states, BlockChangeCause.PLAYER_PLACE);
        if (BlockTrackerAPI.hasWorldBlockChangedCallbacks()) {
            for (final BlockState state : states) {
                final Block block = state.getBlock();
                notifyWorld(block, BlockChangeType.CREATED, BlockChangeCause.PLAYER_PLACE, null, block.getType());
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockBreakMonitor(final @NotNull BlockBreakEvent event) {
        final List<Block> blocks = resolveMultiBlock(event.getBlock());
        this.trackingManager.untrackByBlocks(blocks, BlockChangeCause.PLAYER_BREAK);
        if (BlockTrackerAPI.hasWorldBlockChangedCallbacks()) {
            for (final Block block : blocks) {
                notifyWorld(block, BlockChangeType.REMOVED, BlockChangeCause.PLAYER_BREAK, null, Material.AIR);
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockDestroyMonitor(final @NotNull BlockDestroyEvent event) {
        final Block block = event.getBlock();
        this.trackingManager.untrackByBlock(block, BlockChangeCause.PHYSICS_DESTROY);
        notifyWorld(block, BlockChangeType.REMOVED, BlockChangeCause.PHYSICS_DESTROY, null, event.getNewState().getMaterial());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockExplodeMonitor(final @NotNull BlockExplodeEvent event) {
        final List<Block> blocks = event.blockList();
        this.trackingManager.untrackByBlocks(blocks, BlockChangeCause.EXPLOSION);
        if (BlockTrackerAPI.hasWorldBlockChangedCallbacks()) {
            for (final Block block : blocks) {
                notifyWorld(block, BlockChangeType.REMOVED, BlockChangeCause.EXPLOSION, null, Material.AIR);
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityExplodeMonitor(final @NotNull EntityExplodeEvent event) {
        final List<Block> blocks = event.blockList();
        this.trackingManager.untrackByBlocks(blocks, BlockChangeCause.EXPLOSION);
        if (BlockTrackerAPI.hasWorldBlockChangedCallbacks()) {
            for (final Block block : blocks) {
                notifyWorld(block, BlockChangeType.REMOVED, BlockChangeCause.EXPLOSION, null, Material.AIR);
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockBurnMonitor(final @NotNull BlockBurnEvent event) {
        final Block block = event.getBlock();
        this.trackingManager.untrackByBlock(block, BlockChangeCause.BURN);
        notifyWorld(block, BlockChangeType.REMOVED, BlockChangeCause.BURN, null, Material.AIR);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPistonExtendMonitor(final @NotNull BlockPistonExtendEvent event) {
        final Block piston = event.getBlock();
        final List<Block> blocks = event.getBlocks();
        final BlockFace direction = event.getDirection();
        this.trackingManager.handlePistonExtend(piston, blocks, direction);

        if (!BlockTrackerAPI.hasWorldBlockChangedCallbacks()) return;

        final Set<Block> pushedSet = new HashSet<>(blocks);
        final Block pistonHead = piston.getRelative(direction);
        if (!pistonHead.getType().isAir() && !pushedSet.contains(pistonHead)) {
            notifyWorld(pistonHead, BlockChangeType.REMOVED, BlockChangeCause.PISTON, null, Material.PISTON_HEAD);
        }

        for (final Block block : blocks) {
            final Block target = block.getRelative(direction);
            if (!target.getType().isAir() && !pushedSet.contains(target)) {
                notifyWorld(target, BlockChangeType.REMOVED, BlockChangeCause.PISTON, null, block.getType());
            }
            notifyWorld(block, BlockChangeType.MOVED, BlockChangeCause.PISTON, target, block.getType());
        }

        notifyWorld(pistonHead, BlockChangeType.CREATED, BlockChangeCause.PISTON, null, Material.PISTON_HEAD);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPistonRetractMonitor(final @NotNull BlockPistonRetractEvent event) {
        final Block piston = event.getBlock();
        final List<Block> blocks = event.getBlocks();
        final BlockFace direction = event.getDirection();
        this.trackingManager.handlePistonRetract(piston, event.isSticky(), blocks, direction);

        if (!BlockTrackerAPI.hasWorldBlockChangedCallbacks()) return;

        final Block pistonHead = piston.getRelative(direction.getOppositeFace());
        notifyWorld(pistonHead, BlockChangeType.REMOVED, BlockChangeCause.PISTON, null, Material.AIR);

        if (!event.isSticky()) return;

        for (final Block block : blocks) {
            final Block target = block.getRelative(direction);
            notifyWorld(block, BlockChangeType.MOVED, BlockChangeCause.PISTON, target, block.getType());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onStructureGrowMonitor(final @NotNull StructureGrowEvent event) {
        final List<BlockState> states = event.getBlocks();
        this.trackingManager.untrackByStates(states, BlockChangeCause.STRUCTURE_GROW);

        if (!BlockTrackerAPI.hasWorldBlockChangedCallbacks()) return;

        for (final BlockState state : states) {
            final Block block = state.getBlock();
            if (state.getType() == block.getType()) continue;

            if (!block.getType().isAir()) {
                notifyWorld(block, BlockChangeType.REMOVED, BlockChangeCause.STRUCTURE_GROW, null, state.getType());
            }
            notifyWorld(block, BlockChangeType.CREATED, BlockChangeCause.STRUCTURE_GROW, null, state.getType());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockFertilizeMonitor(final @NotNull BlockFertilizeEvent event) {
        final Block block = event.getBlock();
        final Material type = block.getType();
        final List<BlockState> destinations = event.getBlocks();

        if (type == Material.CRIMSON_FUNGUS || type == Material.WARPED_FUNGUS) {
            this.trackingManager.untrackByBlock(block, BlockChangeCause.FERTILIZE);
        } else {
            this.trackingManager.trackByStates(destinations, BlockChangeCause.FERTILIZE);
        }

        if (!BlockTrackerAPI.hasWorldBlockChangedCallbacks()) return;

        for (final BlockState state : destinations) {
            notifyWorld(state.getBlock(), BlockChangeType.CREATED, BlockChangeCause.FERTILIZE, null, state.getType());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onLeavesDecayMonitor(final @NotNull LeavesDecayEvent event) {
        final Block block = event.getBlock();
        this.trackingManager.untrackByBlock(block, BlockChangeCause.DECAY);
        notifyWorld(block, BlockChangeType.REMOVED, BlockChangeCause.DECAY, null, Material.AIR);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockGrowMonitor(final @NotNull BlockGrowEvent event) {
        final Block block = event.getBlock();
        this.trackingManager.untrackByBlock(block, BlockChangeCause.GROWTH);
        notifyWorld(block, BlockChangeType.CREATED, BlockChangeCause.GROWTH, null, event.getNewState().getType());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockBreakBlockMonitor(final @NotNull BlockBreakBlockEvent event) {
        final Material sourceType = event.getSource().getType();
        if (sourceType == Material.PISTON || sourceType == Material.STICKY_PISTON) return;

        final Block block = event.getBlock();
        this.trackingManager.untrackByBlock(block, BlockChangeCause.LIQUID_FLOW);
        notifyWorld(block, BlockChangeType.REMOVED, BlockChangeCause.LIQUID_FLOW, null, sourceType);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityBlockFormMonitor(final @NotNull EntityBlockFormEvent event) {
        final Block block = event.getBlock();
        if (event.getEntity() instanceof Player) {
            this.trackingManager.trackByBlock(block, BlockChangeCause.ENTITY_CHANGE);
        }
        notifyWorld(block, BlockChangeType.CREATED, BlockChangeCause.ENTITY_CHANGE, null, event.getNewState().getType());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockFadeMonitor(final @NotNull BlockFadeEvent event) {
        final Block block = event.getBlock();
        final Material newType = event.getNewState().getType();
        this.trackingManager.untrackByBlock(block, BlockChangeCause.FADE);
        if (newType != block.getType()) {
            notifyWorld(block, BlockChangeType.REMOVED, BlockChangeCause.FADE, null, newType);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntitySpawnMonitor(final @NotNull EntitySpawnEvent event) {
        final Entity entity = event.getEntity();
        if (!(entity instanceof FallingBlock)) return;

        final Block block = entity.getLocation().getBlock();
        if (this.trackingManager.untrackByBlock(block, BlockChangeCause.FALLING_BLOCK)) {
            entity.setMetadata(FALLING_BLOCK_METADATA_KEY, new FixedMetadataValue(this.plugin, true));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityChangeBlockMonitor(final @NotNull EntityChangeBlockEvent event) {
        final Entity entity = event.getEntity();
        final Block block = event.getBlock();
        final Material to = event.getTo();
        final boolean fallingBlock = entity instanceof FallingBlock;

        if (fallingBlock && !to.isAir() && entity.hasMetadata(FALLING_BLOCK_METADATA_KEY)) {
            this.trackingManager.trackByBlock(block, BlockChangeCause.FALLING_BLOCK);
        } else if (!fallingBlock && to != block.getType()) {
            this.trackingManager.untrackByBlock(block, BlockChangeCause.ENTITY_CHANGE);
        }

        if (!BlockTrackerAPI.hasWorldBlockChangedCallbacks() || to == block.getType()) return;

        final BlockChangeCause cause = fallingBlock ? BlockChangeCause.FALLING_BLOCK : BlockChangeCause.ENTITY_CHANGE;
        if (!block.getType().isAir()) {
            notifyWorld(block, BlockChangeType.REMOVED, cause, null, to);
        }
        if (!to.isAir()) {
            notifyWorld(block, BlockChangeType.CREATED, cause, null, to);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockFromToMonitor(final @NotNull BlockFromToEvent event) {
        final Block from = event.getBlock();
        final Block to = event.getToBlock();
        if (from.getType() == Material.DRAGON_EGG) {
            this.trackingManager.move(from, to, BlockChangeCause.DRAGON_EGG);
            notifyWorld(from, BlockChangeType.MOVED, BlockChangeCause.DRAGON_EGG, to, Material.DRAGON_EGG);
            return;
        }

        if (!to.getType().isAir() && !to.isLiquid()) {
            this.trackingManager.untrackByBlock(to, BlockChangeCause.LIQUID_FLOW);
            notifyWorld(to, BlockChangeType.REMOVED, BlockChangeCause.LIQUID_FLOW, null, from.getType());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerBucketEmptyMonitor(final @NotNull PlayerBucketEmptyEvent event) {
        final Block block = event.getBlock();
        final Material placed = BlockUtils.resolveBucketMaterial(event.getBucket());
        this.trackingManager.trackByBlock(block, BlockChangeCause.BUCKET_EMPTY);

        if (!BlockTrackerAPI.hasWorldBlockChangedCallbacks()) return;

        if (!block.getType().isAir()
                && !block.isLiquid()
                && !(block.getType() == Material.KELP && placed == Material.WATER)) {
            notifyWorld(block, BlockChangeType.REMOVED, BlockChangeCause.BUCKET_EMPTY, null, placed);
        }
        notifyWorld(block, BlockChangeType.CREATED, BlockChangeCause.BUCKET_EMPTY, null, placed);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerBucketFillMonitor(final @NotNull PlayerBucketFillEvent event) {
        final Block block = event.getBlock();
        this.trackingManager.untrackByBlock(block, BlockChangeCause.BUCKET_FILL);
        notifyWorld(block, BlockChangeType.REMOVED, BlockChangeCause.BUCKET_FILL, null, Material.AIR);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockSpreadMonitor(final @NotNull BlockSpreadEvent event) {
        final Block source = event.getSource();
        final Block block = event.getBlock();
        if (this.trackingManager.isTrackedByBlock(source)) {
            this.trackingManager.trackByBlock(block, BlockChangeCause.SPREAD);
        }
        notifyWorld(block, BlockChangeType.CREATED, BlockChangeCause.SPREAD, null, event.getNewState().getType());
    }

    // =========================================================================
    // Helpers
    // =========================================================================

    private static boolean callGuard(
            final @NotNull Block block,
            final @NotNull BlockChangeType type,
            final @NotNull BlockChangeCause cause,
            final @Nullable Block destination,
            final @Nullable Material newMaterial
    ) {
        return BlockTrackerAPI.callBlockGuards(
                new BlockChangeEvent(block, type, cause, destination, newMaterial, true)
        );
    }

    private static void notifyWorld(
            final @NotNull Block block,
            final @NotNull BlockChangeType type,
            final @NotNull BlockChangeCause cause,
            final @Nullable Block destination,
            final @Nullable Material newMaterial
    ) {
        if (!BlockTrackerAPI.hasWorldBlockChangedCallbacks()) return;

        BlockTrackerAPI.notifyWorldBlockChanged(
                new BlockChangeEvent(block, type, cause, destination, newMaterial, false)
        );
    }

    private static @NotNull List<Block> resolveMultiBlock(final @NotNull Block block) {
        final BlockData blockData = block.getBlockData();
        final Block partner = switch (blockData) {
            case final Bisected bisected when !(blockData instanceof SmallDripleaf || blockData instanceof Stairs || blockData instanceof TrapDoor) ->
                    block.getRelative(bisected.getHalf() == Bisected.Half.BOTTOM ? BlockFace.UP : BlockFace.DOWN);
            case final Bed bed ->
                    block.getRelative(bed.getPart() == Bed.Part.FOOT ? bed.getFacing() : bed.getFacing().getOppositeFace());
            case final Piston piston when piston.isExtended() ->
                    block.getRelative(piston.getFacing());
            case final PistonHead pistonHead ->
                    block.getRelative(pistonHead.getFacing().getOppositeFace());
            default -> null;
        };

        return partner != null ? List.of(block, partner) : List.of(block);
    }

    private static boolean isDispenserBlockPlacingItem(final @NotNull Material material) {
        return Tag.SHULKER_BOXES.isTagged(material) || switch (material) {
            case WATER_BUCKET,
                 LAVA_BUCKET,
                 POWDER_SNOW_BUCKET,
                 COD_BUCKET,
                 SALMON_BUCKET,
                 PUFFERFISH_BUCKET,
                 TROPICAL_FISH_BUCKET,
                 AXOLOTL_BUCKET,
                 TADPOLE_BUCKET,
                 FLINT_AND_STEEL,
                 FIRE_CHARGE,
                 BONE_MEAL,
                 TNT,
                 CARVED_PUMPKIN,
                 WITHER_SKELETON_SKULL -> true;
            default -> false;
        };
    }
}
