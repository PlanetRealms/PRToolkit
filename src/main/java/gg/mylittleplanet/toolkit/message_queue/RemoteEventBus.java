package gg.mylittleplanet.toolkit.message_queue;

import com.google.gson.Gson;
import com.rabbitmq.client.Channel;
import gg.mylittleplanet.commons.logger.DebugLogger;
import gg.mylittleplanet.event.impl.rabbitmq.RabbitEvent;
import gg.mylittleplanet.event.impl.rabbitmq.RabbitEventBus;
import gg.mylittleplanet.event.registry.EventRegistry;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;


/**
 * A specialized event bus for handling remote events in a distributed system using RabbitMQ.
 * This class extends the RabbitEventBus to provide functionality specific to remote events.
 */
public class RemoteEventBus extends RabbitEventBus<RemoteEvent> {
    private final @NotNull JavaPlugin plugin;
    private final @NotNull TaskScheduler taskScheduler;
    private final @NotNull DebugLogger debugLogger;

    public RemoteEventBus(@NotNull JavaPlugin plugin,
                          @NotNull TaskScheduler taskScheduler,
                          @NotNull DebugLogger debugLogger,
                          @NotNull String exchangeName,
                          @NotNull Gson gson,
                          @NotNull Channel channel,
                          @NotNull EventRegistry<? super RemoteEvent> eventRegistry,
                          @NotNull EventExceptionHandler exceptionHandler,
                          @NotNull String instanceId) {
        super(exchangeName, gson, channel, instanceId, eventRegistry, exceptionHandler);
        this.plugin = plugin;
        this.taskScheduler = taskScheduler;
        this.debugLogger = debugLogger;
    }

    @Override
    public void postToServer(@NotNull RemoteEvent event, @NotNull String targetInstance) {
        final String className = event.getClass().getSimpleName();
        if (Bukkit.isStopping()) {
            debugLogger.debug(
                    DebugSourceImpl.REMOTE_EVENTS,
                    "Posting event to server while Bukkit is stopping: %s -> %s".formatted(className, targetInstance)
            );
            super.postToServer(event, targetInstance);
            return;
        }

        if (Bukkit.isPrimaryThread()) {
            debugLogger.debug(
                    DebugSourceImpl.REMOTE_EVENTS,
                    "Scheduling async postToServer: %s -> %s".formatted(className, targetInstance)
            );
            this.handlePlanetEventDebug(event, "Scheduling async postToServer of planet event: %s -> %s".formatted(className, targetInstance));
            taskScheduler.schedule(Tasks.async(plugin, ctx -> super.postToServer(event, targetInstance)));
        } else {
            debugLogger.debug(
                    DebugSourceImpl.REMOTE_EVENTS,
                    "Posting event to server: %s -> %s".formatted(className, targetInstance)
            );
            this.handlePlanetEventDebug(event, "Posting of planet event to server: %s -> %s".formatted(className, targetInstance));
            super.postToServer(event, targetInstance);
        }
    }

    @Override
    public void post(@NotNull RemoteEvent event) {
        final String className = event.getClass().getSimpleName();
        if (Bukkit.isStopping()) {
            debugLogger.debug(
                    DebugSourceImpl.REMOTE_EVENTS,
                    "Posting event while Bukkit is stopping: %s".formatted(className)
            );
            this.handlePlanetEventDebug(event, "Posting of planet event while stopping: %s".formatted(className));
            super.post(event);
            return;
        }

        if (Bukkit.isPrimaryThread()) {
            debugLogger.debug(
                    DebugSourceImpl.REMOTE_EVENTS,
                    "Scheduling async post: %s".formatted(className)
            );
            this.handlePlanetEventDebug(event, "Scheduling async post of planet event: %s".formatted(className));
            taskScheduler.schedule(Tasks.async(plugin, ctx -> super.post(event)));
        } else {
            debugLogger.debug(
                    DebugSourceImpl.REMOTE_EVENTS,
                    "Posting event: %s".formatted(className)
            );
            this.handlePlanetEventDebug(event, "Posting of planet event: %s".formatted(className));
            super.post(event);
        }
    }

    private void handlePlanetEventDebug(@NotNull RemoteEvent event, @NotNull String msg) {
        if (event.getClass().getSimpleName().toLowerCase().contains("planet"))
            debugLogger.debug(DebugSourceImpl.PLANET_EVENTS, msg);
    }
}
