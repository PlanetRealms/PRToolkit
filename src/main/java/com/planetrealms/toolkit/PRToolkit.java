package com.planetrealms.toolkit;

import com.planetrealms.commons.logger.LokiLogSink;
import com.planetrealms.protocol.logging.AudienceDebugLogger;
import dev.jorel.commandapi.CommandAPI;
import com.planetrealms.commons.PRCommons;
import com.planetrealms.commons.logger.DebugLevel;
import com.planetrealms.protocol.PRProtocol;
import com.planetrealms.protocol.server.ProtocolServerType;
import com.planetrealms.toolkit.actionbar.ActionBarManager;
import com.planetrealms.toolkit.blocktracker.BlockTracker;
import com.planetrealms.toolkit.logger.DebugLoggerFactory;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.toolkit.utils.EnchantmentUtils;
import dev.jorel.commandapi.CommandAPIPaperConfig;
import lombok.Getter;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.net.URI;

@Getter
public final class PRToolkit extends JavaPlugin {
    public static PRToolkit INSTANCE;
    public static PRCommons COMMONS;
    public static PRProtocol PROTOCOL;
    public static AudienceDebugLogger DEBUG_LOGGER;
    private LokiLogSink lokiLogSink;

    private String serverId;
    private ProtocolServerType serverType;
    private final TaskScheduler taskScheduler = new TaskScheduler();
    private ActionBarManager actionBarManager;
    private BlockTracker blockTracker;

    @Override
    public void onLoad() {
        INSTANCE = this;

        this.saveDefaultConfig();
        final FileConfiguration config = this.getConfig();
        this.serverId = config.getString("server-id");
        this.serverType = ProtocolServerType.valueOf(config.getString("server-type").toUpperCase());

        this.lokiLogSink = config.contains("loki-push-url")
                ? new LokiLogSink(URI.create(config.getString("loki-push-url")), serverId, this.getName())
                : null;
        DEBUG_LOGGER = DebugLoggerFactory.create(this.getLogger(), this, DebugLevel.INFO, lokiLogSink);

        CommandAPI.onLoad(new CommandAPIPaperConfig(this));
        EnchantmentUtils.initEnchantmentDisplayNames();
    }

    @Override
    public void onEnable() {
        CommandAPI.onEnable();

        COMMONS = PRCommons.init(new PRCommons(
                runnable -> taskScheduler.schedule(Tasks.async(this, ctx -> runnable.run()))
        ));
        PROTOCOL = PRProtocol.init(new PRProtocol(DEBUG_LOGGER, serverId, serverType));

        this.actionBarManager = new ActionBarManager(this, this.taskScheduler);
        this.blockTracker = new BlockTracker(this);
        this.blockTracker.enable();
    }

    @Override
    public void onDisable() {
        if (this.blockTracker != null) {
            this.blockTracker.disable();
        }
        CommandAPI.onDisable();
        taskScheduler.cancelAllTasks();
    }
}