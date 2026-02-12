package gg.mylittleplanet.toolkit.message_queue;

import gg.mylittleplanet.event.impl.rabbitmq.rpc.RPCEvent;
import gg.mylittleplanet.toolkit.MLPToolkit;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

/**
 * Base class for remote events that are sent over RabbitMQ.
 * Provides the instance ID of the server where the event originated.
 */
@Getter
@RequiredArgsConstructor
public abstract class RemoteRPCEvent<R> implements RPCEvent<R> {
    private final @NotNull String originServerId;

    public RemoteRPCEvent() {
        this.originServerId = MLPToolkit.INSTANCE.getServerId();
    }
}
