package com.planetrealms.toolkit.block.event;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.block.Block;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.block.BlockEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Event triggered when is moved by a piston.
 * Does not fire when the piston destroys a block.
 */
@Getter
@Setter
// FIXME when move blocks are moved with one piston, this starts causing issues. The event should have all the blocks at once, not one event per block
//      use blocktracker from github
public class BlockPistonLocationModifyEvent extends BlockEvent implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();

    private final Block newBlock;
    private boolean cancelled;
    public BlockPistonLocationModifyEvent(@NotNull Block theBlock, @NotNull Block newBlock) {
        super(theBlock);
        this.newBlock = newBlock;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }
}
