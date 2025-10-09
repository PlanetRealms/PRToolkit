package gg.mylittleplanet.toolkit.actionbar;

import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public class ActionBarTask extends AbstractTask {
    private final @NotNull ActionBarManager actionBarManager;

    public ActionBarTask(@NotNull JavaPlugin plugin, @NotNull ActionBarManager actionBarManager) {
        super(plugin);
        this.actionBarManager = actionBarManager;
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .async(true)
                .timeUnit(CustomTimeUnit.TICKS)
                .interval(1L)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext context) {
        // clean up map
        Set.copyOf(this.actionBarManager.getActionBarDataMap().entries()).stream()
                .filter(entry -> {
                    final Player player = Bukkit.getPlayer(entry.getKey());
                    if (player == null) return true;

                    final var actionBarData = entry.getValue();
                    final var condition = actionBarData.condition();
                    if (condition == null) return false;
                    final boolean cancel = !condition.test(player);

                    // clear action bar if faded out
                    if (cancel && !actionBarData.fadeOut())
                        player.sendActionBar(Component.empty());

                    return cancel;
                })
                .forEach(entry ->
                        this.actionBarManager.getActionBarDataMap()
                                .remove(entry.getKey(), entry.getValue())
                );

        this.actionBarManager.getActionBarDataMap().asMap()
                .forEach((playerId, data) -> data.stream()
                        .findFirst()
                        .ifPresent(actionBarData -> {
                            final var player = Bukkit.getPlayer(playerId);
                            player.sendActionBar(actionBarData.textProvider().apply(player));
                        })
                );
    }
}
