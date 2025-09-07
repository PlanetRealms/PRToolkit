package gg.mylittleplanet.toolkit;

import gg.mylittleplanet.toolkit.block.listener.BlockModifyListener;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import dev.jorel.commandapi.CommandAPI;
import dev.jorel.commandapi.CommandAPIBukkitConfig;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public final class MLPToolkit extends JavaPlugin {
    public static MLPToolkit INSTANCE;
    private final TaskScheduler taskScheduler = new TaskScheduler();

    @Override
    public void onLoad() {
        INSTANCE = this;
        CommandAPI.onLoad(new CommandAPIBukkitConfig(this)
                .shouldHookPaperReload(true)
        );
    }

    @Override
    public void onEnable() {
        CommandAPI.onEnable();
        Bukkit.getPluginManager().registerEvents(new BlockModifyListener(), this);
    }

    @Override
    public void onDisable() {
        CommandAPI.onDisable();
        taskScheduler.cancelAllTasks();
    }
}