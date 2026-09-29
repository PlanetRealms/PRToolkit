package com.planetrealms.toolkit.actionbar;

import com.planetrealms.toolkit.date.CustomTimeUnit;
import com.planetrealms.toolkit.task.AbstractTask;
import com.planetrealms.toolkit.task.TaskConfiguration;
import com.planetrealms.toolkit.task.TaskContext;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

public class ActionBarTask extends AbstractTask {

    private final @NotNull ActionBarManager actionBarManager;

    public ActionBarTask(final @NotNull JavaPlugin plugin, final @NotNull ActionBarManager actionBarManager) {
        super(plugin);
        this.actionBarManager = actionBarManager;
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .timeUnit(CustomTimeUnit.TICKS)
                .interval(1L)
                .build();
    }

    @Override
    public void execute(final @NotNull TaskContext context) {
        this.actionBarManager.tick(Bukkit.getOnlinePlayers());
    }
}
