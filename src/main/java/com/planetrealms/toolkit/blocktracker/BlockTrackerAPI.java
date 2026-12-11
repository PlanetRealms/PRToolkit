package com.planetrealms.toolkit.blocktracker;

import com.planetrealms.toolkit.blocktracker.event.BlockChangeCause;
import com.planetrealms.toolkit.blocktracker.event.BlockChangeEvent;
import lombok.experimental.UtilityClass;
import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Unified block tracking and world block-change callback API backed by PRToolkit.
 *
 * <p>Provides three distinct callback channels:</p>
 * <ul>
 *     <li><strong>Block guards</strong> ({@link #registerBlockGuard}): run at {@code EventPriority.LOWEST}
 *     for <em>all</em> world block mutations (tracked and untracked) and may cancel the change when
 *     {@link BlockChangeEvent#isCancellationSupported()} is {@code true}. Ideal for border/region protection.</li>
 *     <li><strong>World block-changed callbacks</strong> ({@link #registerWorldBlockChangedCallback}): run at
 *     {@code EventPriority.MONITOR} after any world block mutation (tracked and untracked) commits.
 *     Ideal for systems like crops that must react to any removal regardless of player placement tracking.</li>
 *     <li><strong>Tracked block-changed callbacks</strong> ({@link #registerTrackedBlockChangedCallback}): run at
 *     {@code EventPriority.MONITOR} only when player-placed tracked state changes.</li>
 * </ul>
 */
@SuppressWarnings("unused")
@UtilityClass
public final class BlockTrackerAPI {
    private static volatile @Nullable BlockTracker instance;
    private static volatile @Nullable Logger logger;

    private static final List<Consumer<BlockChangeEvent>> BLOCK_GUARDS = new CopyOnWriteArrayList<>();
    private static final List<Consumer<BlockChangeEvent>> WORLD_BLOCK_CHANGED_CALLBACKS = new CopyOnWriteArrayList<>();
    private static final List<Consumer<BlockChangeEvent>> TRACKED_BLOCK_CHANGED_CALLBACKS = new CopyOnWriteArrayList<>();

    static void setInstance(final @Nullable BlockTracker tracker, final @Nullable Logger pluginLogger) {
        instance = tracker;
        logger = pluginLogger;
    }

    static void clearCallbacks() {
        BLOCK_GUARDS.clear();
        WORLD_BLOCK_CHANGED_CALLBACKS.clear();
        TRACKED_BLOCK_CHANGED_CALLBACKS.clear();
    }

    public static @Nullable BlockTracker getInstance() {
        return instance;
    }

    public static boolean isTracked(final @NotNull Block block) {
        final BlockTracker tracker = instance;
        return tracker != null && tracker.getTrackingManager().isTrackedByBlock(block);
    }

    public static boolean track(final @NotNull Block block) {
        final BlockTracker tracker = instance;
        return tracker != null && tracker.getTrackingManager().trackByBlock(block, BlockChangeCause.CUSTOM);
    }

    public static boolean untrack(final @NotNull Block block) {
        final BlockTracker tracker = instance;
        return tracker != null && tracker.getTrackingManager().untrackByBlock(block, BlockChangeCause.CUSTOM);
    }

    public static void registerBlockGuard(final @NotNull Consumer<BlockChangeEvent> guard) {
        BLOCK_GUARDS.add(guard);
    }

    public static void unregisterBlockGuard(final @NotNull Consumer<BlockChangeEvent> guard) {
        BLOCK_GUARDS.remove(guard);
    }

    public static void registerWorldBlockChangedCallback(final @NotNull Consumer<BlockChangeEvent> callback) {
        WORLD_BLOCK_CHANGED_CALLBACKS.add(callback);
    }

    public static void unregisterWorldBlockChangedCallback(final @NotNull Consumer<BlockChangeEvent> callback) {
        WORLD_BLOCK_CHANGED_CALLBACKS.remove(callback);
    }

    public static void registerTrackedBlockChangedCallback(final @NotNull Consumer<BlockChangeEvent> callback) {
        TRACKED_BLOCK_CHANGED_CALLBACKS.add(callback);
    }

    public static void unregisterTrackedBlockChangedCallback(final @NotNull Consumer<BlockChangeEvent> callback) {
        TRACKED_BLOCK_CHANGED_CALLBACKS.remove(callback);
    }

    static boolean hasBlockGuards() {
        return !BLOCK_GUARDS.isEmpty();
    }

    static boolean hasWorldBlockChangedCallbacks() {
        return !WORLD_BLOCK_CHANGED_CALLBACKS.isEmpty();
    }

    static boolean hasTrackedBlockChangedCallbacks() {
        return !TRACKED_BLOCK_CHANGED_CALLBACKS.isEmpty();
    }

    /**
     * Runs registered pre-change block guards.
     *
     * @return {@code true} if allowed, {@code false} if cancelled by any guard
     */
    static boolean callBlockGuards(final @NotNull BlockChangeEvent event) {
        if (BLOCK_GUARDS.isEmpty()) {
            return true;
        }
        notifyCallbacks(BLOCK_GUARDS, event, "BlockGuard");
        return !event.isCancelled();
    }

    static void notifyWorldBlockChanged(final @NotNull BlockChangeEvent event) {
        if (WORLD_BLOCK_CHANGED_CALLBACKS.isEmpty()) {
            return;
        }
        notifyCallbacks(WORLD_BLOCK_CHANGED_CALLBACKS, event, "WorldBlockChangedCallback");
    }

    static void notifyTrackedBlockChanged(final @NotNull BlockChangeEvent event) {
        if (TRACKED_BLOCK_CHANGED_CALLBACKS.isEmpty()) {
            return;
        }
        notifyCallbacks(TRACKED_BLOCK_CHANGED_CALLBACKS, event, "TrackedBlockChangedCallback");
    }

    private static void notifyCallbacks(
            final @NotNull List<Consumer<BlockChangeEvent>> callbacks,
            final @NotNull BlockChangeEvent event,
            final @NotNull String callbackName
    ) {
        for (final Consumer<BlockChangeEvent> callback : callbacks) {
            try {
                callback.accept(event);
            } catch (final Throwable t) {
                final Logger log = logger;
                if (log != null) {
                    log.log(Level.SEVERE, "Error executing " + callbackName, t);
                }
            }
        }
    }
}
