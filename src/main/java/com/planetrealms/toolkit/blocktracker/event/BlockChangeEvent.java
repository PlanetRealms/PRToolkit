package com.planetrealms.toolkit.blocktracker.event;

import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.Cancellable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Getter
public final class BlockChangeEvent implements Cancellable {
    private final @NotNull Block block;
    private final @NotNull BlockChangeType changeType;
    private final @NotNull BlockChangeCause cause;
    private final @Nullable Block destinationBlock;
    private final @Nullable Material newMaterial;
    private final boolean cancellationSupported;
    private boolean cancelled;

    public BlockChangeEvent(
            final @NotNull Block block,
            final @NotNull BlockChangeType changeType,
            final @NotNull BlockChangeCause cause
    ) {
        this(block, changeType, cause, null, null, true);
    }

    public BlockChangeEvent(
            final @NotNull Block block,
            final @NotNull BlockChangeType changeType,
            final @NotNull BlockChangeCause cause,
            final boolean cancellationSupported
    ) {
        this(block, changeType, cause, null, null, cancellationSupported);
    }

    public BlockChangeEvent(
            final @NotNull Block block,
            final @NotNull BlockChangeType changeType,
            final @NotNull BlockChangeCause cause,
            final @Nullable Block destinationBlock,
            final @Nullable Material newMaterial,
            final boolean cancellationSupported
    ) {
        this.block = block;
        this.changeType = changeType;
        this.cause = cause;
        this.destinationBlock = destinationBlock;
        this.newMaterial = newMaterial;
        this.cancellationSupported = cancellationSupported;
    }

    @Override
    public void setCancelled(final boolean cancelled) {
        if (cancelled && !this.cancellationSupported) {
            return;
        }
        this.cancelled = cancelled;
    }
}
