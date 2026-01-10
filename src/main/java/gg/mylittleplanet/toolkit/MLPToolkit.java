package gg.mylittleplanet.toolkit;

import dev.jorel.commandapi.CommandAPI;
import dev.jorel.commandapi.CommandAPIBukkitConfig;
import gg.mylittleplanet.commons.MLPCommons;
import gg.mylittleplanet.protocol.MLPProtocol;
import gg.mylittleplanet.protocol.ServerType;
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
    public static MLPProtocol PROTOCOL;

    private String serverId;
    private ServerType serverType;
    private final TaskScheduler taskScheduler = new TaskScheduler();
    private ActionBarManager actionBarManager;

    @Override
    public void onLoad() {
        INSTANCE = this;

        this.serverId = this.getConfig().getString("server-id");
        this.serverType = ServerType.valueOf(this.getConfig().getString("server-type"));

        COMMONS = MLPCommons.init(new MLPCommons(
                runnable -> taskScheduler.schedule(Tasks.async(this, ctx -> runnable.run()))
        ));
        PROTOCOL = MLPProtocol.init(new MLPProtocol(serverId, serverType));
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