package gg.mylittleplanet.toolkit;

import dev.jorel.commandapi.CommandAPI;
import dev.jorel.commandapi.CommandAPIBukkitConfig;
import gg.mylittleplanet.commons.MLPCommons;
import gg.mylittleplanet.commons.logger.DebugLevel;
import gg.mylittleplanet.commons.logger.DebugLogger;
import gg.mylittleplanet.protocol.MLPProtocol;
import gg.mylittleplanet.protocol.server.ProtocolServerType;
import gg.mylittleplanet.toolkit.actionbar.ActionBarManager;
import gg.mylittleplanet.toolkit.block.listener.BlockModifyListener;
import gg.mylittleplanet.toolkit.logger.DebugLoggerFactory;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.EnchantmentUtils;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public final class MLPToolkit extends JavaPlugin {
    public static MLPToolkit INSTANCE;
    public static MLPCommons COMMONS;
    public static MLPProtocol PROTOCOL;
    public static DebugLogger DEBUG_LOGGER;

    private String serverId;
    private ProtocolServerType serverType;
    private final TaskScheduler taskScheduler = new TaskScheduler();
    private ActionBarManager actionBarManager;

    @Override
    public void onLoad() {
        INSTANCE = this;
        DEBUG_LOGGER = DebugLoggerFactory.create(this.getLogger(), "MLPToolkit", DebugLevel.INFO);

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

        COMMONS = MLPCommons.init(new MLPCommons(
                runnable -> taskScheduler.schedule(Tasks.async(this, ctx -> runnable.run()))
        ));
        PROTOCOL = MLPProtocol.init(new MLPProtocol(DEBUG_LOGGER, serverId, serverType));

        Bukkit.getPluginManager().registerEvents(new BlockModifyListener(), this);
        this.actionBarManager = new ActionBarManager(this);
    }

    @Override
    public void onDisable() {
        CommandAPI.onDisable();
        taskScheduler.cancelAllTasks();
    }
}