package gg.mylittleplanet.toolkit.block.listener;

import gg.mylittleplanet.toolkit.block.event.BlockModifyEvent;
import gg.mylittleplanet.toolkit.block.event.BlockPistonLocationModifyEvent;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.PistonMoveReaction;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.world.StructureGrowEvent;

import java.util.List;

public class BlockModifyListener implements Listener {

    /**
     * Fire the BlockModifyEvent.
     * @param block Block to fire it with
     * @return Whether the event succeeded or not
     */
    private boolean fire(Block block) {
        return new BlockModifyEvent(block).callEvent();
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    private void onEntityChangeBlock(EntityChangeBlockEvent event) {
        final Block block = event.getBlock();
        if (event.getTo() != block.getType() && !this.fire(block))
            event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    private void onIgnite(BlockIgniteEvent event) {
        final Block block = event.getBlock();
        if (!this.fire(block))
            event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    private void onExplode(BlockExplodeEvent event) {
        event.blockList().removeIf(block -> !this.fire(block));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    private void onExplode(EntityExplodeEvent event) {
        event.blockList().removeIf(block -> !this.fire(block));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    private void onBurn(BlockBurnEvent event) {
        final Block block = event.getBlock();
        if (!this.fire(block))
            event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    private void onPiston(BlockPistonExtendEvent event) {
        this.onPiston(event.getBlocks(), event);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    private void onPiston(BlockPistonRetractEvent event) {
        this.onPiston(event.getBlocks(), event);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    private void onFade(BlockFadeEvent event) {
        final Block block = event.getBlock();

        if (block.getType() == Material.FIRE) return;
        if (event.getNewState().getType() != block.getType() && !this.fire(block))
            event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    private void onStructure(StructureGrowEvent event) {
        if (event.getBlocks().stream()
                .map(BlockState::getBlock)
                .anyMatch(block -> !this.fire(block)))
            event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    private void onFertilize(BlockFertilizeEvent event) {
        if (event.getBlocks().stream()
                .map(BlockState::getBlock)
                .anyMatch(block -> !this.fire(block)))
            event.setCancelled(true);
    }
    
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    private void onBlockChange(BlockFromToEvent event) {
        if (!this.fire(event.getToBlock()))
            event.setCancelled(true);
    }

    private void onPiston(List<Block> blocks, BlockPistonEvent bukkitEvent) {
        final Block piston = bukkitEvent.getBlock();
        final BlockFace direction = bukkitEvent.getDirection();

        // Fire event for the block at the new piston location
        final Location newLocation = piston.getLocation().add(
                direction.getModX(),
                direction.getModY(),
                direction.getModZ()
        );
        if (!this.fire(newLocation.getBlock())) {
            bukkitEvent.setCancelled(true);
        }

        blocks.forEach(block -> {
            final PistonMoveReaction reaction = block.getPistonMoveReaction();
            if (reaction == PistonMoveReaction.BREAK) {
                if (!this.fire(block))
                    bukkitEvent.setCancelled(true);
                return;
            }
            final Block destinationBlock = block.getRelative(direction);
            if (destinationBlock.equals(block)) return;
            if (!new BlockPistonLocationModifyEvent(block, destinationBlock).callEvent())
                bukkitEvent.setCancelled(true);
        });
    }

}
