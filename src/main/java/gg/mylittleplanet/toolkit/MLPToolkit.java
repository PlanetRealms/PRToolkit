package gg.mylittleplanet.toolkit;

import dev.jorel.commandapi.CommandAPI;
import dev.jorel.commandapi.CommandAPIBukkitConfig;
import gg.mylittleplanet.commons.MLPCommons;
import gg.mylittleplanet.toolkit.actionbar.ActionBarManager;
import gg.mylittleplanet.toolkit.block.listener.BlockModifyListener;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.EnchantmentUtils;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public final class MLPToolkit extends JavaPlugin {
    public static MLPToolkit INSTANCE;
    public static MLPCommons COMMONS;
    private final TaskScheduler taskScheduler = new TaskScheduler();
    private ActionBarManager actionBarManager;

    @Override
    public void onLoad() {
        INSTANCE = this;
        COMMONS = MLPCommons.init(new MLPCommons(
                runnable -> taskScheduler.schedule(Tasks.async(this, ctx -> runnable.run()))
        ));
        CommandAPI.onLoad(new CommandAPIBukkitConfig(this)
                .shouldHookPaperReload(true)
        );
        EnchantmentUtils.initEnchantmentDisplayNames();
    }

    @Override
    public void onEnable() {
        CommandAPI.onEnable();
        Bukkit.getPluginManager().registerEvents(new BlockModifyListener(), this);
        this.actionBarManager = new ActionBarManager(this);
    }

    @Override
    public void onDisable() {
        CommandAPI.onDisable();
        taskScheduler.cancelAllTasks();
    }
}