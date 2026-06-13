package com.planetrealms.toolkit;

import dev.jorel.commandapi.CommandAPI;
import dev.jorel.commandapi.CommandAPIBukkitConfig;
import com.planetrealms.commons.PRCommons;
import com.planetrealms.commons.logger.DebugLevel;
import com.planetrealms.commons.logger.DebugLogger;
import com.planetrealms.protocol.PRProtocol;
import com.planetrealms.protocol.server.ProtocolServerType;
import com.planetrealms.toolkit.actionbar.ActionBarManager;
import com.planetrealms.toolkit.block.listener.BlockModifyListener;
import com.planetrealms.toolkit.logger.DebugLoggerFactory;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.toolkit.utils.EnchantmentUtils;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public final class PRToolkit extends JavaPlugin {
    public static PRToolkit INSTANCE;
    public static PRCommons COMMONS;
    public static PRProtocol PROTOCOL;
    public static DebugLogger DEBUG_LOGGER;

    private String serverId;
    private ProtocolServerType serverType;
    private final TaskScheduler taskScheduler = new TaskScheduler();
    private ActionBarManager actionBarManager;

    @Override
    public void onLoad() {
        INSTANCE = this;
        DEBUG_LOGGER = DebugLoggerFactory.create(this.getLogger(), "PRToolkit", DebugLevel.INFO);

        CommandAPI.onLoad(new CommandAPIBukkitConfig(this)
                .shouldHookPaperReload(true)
        );
        EnchantmentUtils.initEnchantmentDisplayNames();
    }

    @Override
    public void onEnable() {
        CommandAPI.onEnable();

        this.saveDefaultConfig();
        final FileConfiguration config = this.getConfig();
        this.serverId = config.getString("server-id");
        this.serverType = ProtocolServerType.valueOf(config.getString("server-type").toUpperCase());

        COMMONS = PRCommons.init(new PRCommons(
                runnable -> taskScheduler.schedule(Tasks.async(this, ctx -> runnable.run()))
        ));
        PROTOCOL = PRProtocol.init(new PRProtocol(DEBUG_LOGGER, serverId, serverType));

        Bukkit.getPluginManager().registerEvents(new BlockModifyListener(), this);
        this.actionBarManager = new ActionBarManager(this);
    }

    @Override
    public void onDisable() {
        CommandAPI.onDisable();
        taskScheduler.cancelAllTasks();
    }
}