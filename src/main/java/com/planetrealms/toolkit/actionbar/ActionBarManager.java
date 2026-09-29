package com.planetrealms.toolkit.actionbar;

import com.planetrealms.toolkit.task.TaskScheduler;
import lombok.Getter;
import lombok.NoArgsConstructor;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@NoArgsConstructor
public class ActionBarManager implements Listener {

    @Getter
    private final @NotNull Map<@NotNull UUID, @NotNull List<@NotNull ActionBar>> playerActionBars = new ConcurrentHashMap<>();
    @Getter
    private final @NotNull List<@NotNull ActionBar> globalActionBars = new CopyOnWriteArrayList<>();

    public ActionBarManager(final @NotNull JavaPlugin plugin, final @NotNull TaskScheduler scheduler) {
        scheduler.schedule(new ActionBarTask(plugin, this));
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    /**
     * Adds an action bar for a single player.
     */
    public @NotNull ActionBar addActionBar(final @NotNull Player player, final @NotNull ActionBar actionBar) {
        this.playerActionBars.computeIfAbsent(player.getUniqueId(), _ -> new CopyOnWriteArrayList<>()).add(actionBar);
        return actionBar;
    }

    /**
     * Adds an action bar for multiple players by cloning the bar for each player.
     */
    public void addActionBar(final @NotNull Collection<@NotNull Player> players, final @NotNull ActionBar actionBar) {
        for (final Player player : players)
            this.addActionBar(player, actionBar.copy());
    }

    /**
     * Adds a global action bar for all players.
     */
    public @NotNull ActionBar addGlobalActionBar(final @NotNull ActionBar actionBar) {
        this.globalActionBars.add(actionBar);
        return actionBar;
    }

    /**
     * Removes/cancels an action bar for a player.
     */
    public boolean removeActionBar(final @NotNull Player player, final @NotNull ActionBar actionBar) {
        actionBar.cancel();
        final List<ActionBar> list = this.playerActionBars.get(player.getUniqueId());
        if (list != null)
            return list.remove(actionBar);
        return false;
    }

    /**
     * Removes/cancels a global action bar.
     */
    public boolean removeGlobalActionBar(final @NotNull ActionBar actionBar) {
        actionBar.cancel();
        return this.globalActionBars.remove(actionBar);
    }

    /**
     * Gets all active action bars assigned specifically to a player.
     */
    public @NotNull List<@NotNull ActionBar> getPlayerActionBars(final @NotNull Player player) {
        final List<ActionBar> list = this.playerActionBars.get(player.getUniqueId());
        return list == null ? Collections.emptyList() : Collections.unmodifiableList(list);
    }

    /**
     * Internal method called on tick by ActionBarTask.
     * Evaluates active action bars, sends text to online players, and ticks down durations.
     */
    protected void tick(final @NotNull Collection<? extends @NotNull Player> onlinePlayers) {
        // Collect unique active player action bars to tick each instance exactly once
        final Set<ActionBar> uniquePlayerBarsToTick = Collections.newSetFromMap(new IdentityHashMap<>());

        // First, display top-priority passing action bar text to each online player
        for (final Player player : onlinePlayers) {
            final List<ActionBar> playerBars = this.playerActionBars.get(player.getUniqueId());

            final List<ActionBar> allBarsForPlayer = new ArrayList<>();
            if (playerBars != null) {
                allBarsForPlayer.addAll(playerBars);
                uniquePlayerBarsToTick.addAll(playerBars);
            }
            allBarsForPlayer.addAll(this.globalActionBars);

            // Sort by priority and creation order
            Collections.sort(allBarsForPlayer);

            // Find the highest priority action bar whose condition passes
            for (final ActionBar bar : allBarsForPlayer) {
                if (bar.isCancelled() || bar.isExpired())
                    continue;
                if (bar.passesCondition(player)) {
                    final Component text = bar.generateText(player);
                    player.sendActionBar(text);
                    break;
                }
            }
        }

        // Tick global action bars once and remove canceled/expired ones
        for (final ActionBar bar : this.globalActionBars)
            bar.tick();
        this.globalActionBars.removeIf(bar -> bar.isCancelled() || bar.isExpired());

        // Tick player action bars once and remove canceled/expired ones
        for (final ActionBar bar : uniquePlayerBarsToTick)
            bar.tick();

        this.playerActionBars.forEach((_, list) ->
                list.removeIf(bar -> bar.isCancelled() || bar.isExpired())
        );
    }

    @EventHandler(priority = EventPriority.MONITOR)
    private void onPlayerQuit(final @NotNull PlayerQuitEvent event) {
        final UUID uuid = event.getPlayer().getUniqueId();
        final List<ActionBar> list = this.playerActionBars.get(uuid);
        if (list != null) {
            list.removeIf(ActionBar::isRemoveOnLeave);
            if (list.isEmpty())
                this.playerActionBars.remove(uuid);
        }
    }
}
