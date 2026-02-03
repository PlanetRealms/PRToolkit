package gg.mylittleplanet.toolkit.message_queue;

import gg.mylittleplanet.event.impl.rabbitmq.RabbitEvent;
import gg.mylittleplanet.event.impl.rabbitmq.RabbitRequest;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.Nullable;

@Getter
@Setter
public abstract class RemoteRequestEvent<E extends RabbitEvent> extends RemoteEvent implements RabbitRequest<E> {
    private @Nullable E response;
}
