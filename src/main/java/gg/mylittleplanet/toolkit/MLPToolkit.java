package gg.mylittleplanet.toolkit;

import gg.mylittleplanet.toolkit.task.TaskScheduler;
import dev.jorel.commandapi.CommandAPI;
import dev.jorel.commandapi.CommandAPIBukkitConfig;
import lombok.Getter;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

@Getter
public final class MLPToolkit extends JavaPlugin {
    public static MLPToolkit instance;
    public static Economy economy;
    private final TaskScheduler taskScheduler = new TaskScheduler();

    @Override
    public void onLoad() {
        instance = this;
        CommandAPI.onLoad(new CommandAPIBukkitConfig(this)
                .shouldHookPaperReload(true)
        );
    }

    @Override
    public void onEnable() {
        economy = Objects.requireNonNull(
                this.getServer().getServicesManager().getRegistration(Economy.class),
                "Economy service is not provided by any plugin"
        ).getProvider();
        CommandAPI.onEnable();
    }

    @Override
    public void onDisable() {
        CommandAPI.onDisable();
        taskScheduler.cancelAllTasks();
    }
}