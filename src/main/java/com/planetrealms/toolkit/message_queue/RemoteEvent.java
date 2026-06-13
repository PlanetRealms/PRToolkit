package com.planetrealms.toolkit.message_queue;

import com.planetrealms.event.impl.rabbitmq.RabbitEvent;
import com.planetrealms.toolkit.PRToolkit;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

/**
 * Base class for remote events that are sent over RabbitMQ.
 * Provides the instance ID of the server where the event originated.
 */
@Getter
@RequiredArgsConstructor
public abstract class RemoteEvent implements RabbitEvent {
    private final @NotNull String originServerId;

    public RemoteEvent() {
        this.originServerId = PRToolkit.INSTANCE.getServerId();
    }
}
