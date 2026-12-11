package com.planetrealms.toolkit.blocktracker;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

/**
 * Lifecycle manager for PRToolkit's built-in block tracker and world block-change event pipeline.
 */
public final class BlockTracker {
    private final Plugin plugin;
    @Getter
    private final BlockTrackingManager trackingManager;
    private final BlockTrackerListener listener;

    public BlockTracker(final @NotNull Plugin plugin) {
        this.plugin = plugin;
        this.trackingManager = new BlockTrackingManager();
        this.listener = new BlockTrackerListener(plugin, this.trackingManager);
    }

    public void enable() {
        BlockTrackerAPI.setInstance(this, this.plugin.getLogger());
        this.trackingManager.initializeLoadedWorlds();
        Bukkit.getPluginManager().registerEvents(this.listener, this.plugin);
    }

    public void disable() {
        HandlerList.unregisterAll(this.listener);
        this.trackingManager.terminateLoadedWorlds();
        BlockTrackerAPI.clearCallbacks();
        BlockTrackerAPI.setInstance(null, null);
    }
}
