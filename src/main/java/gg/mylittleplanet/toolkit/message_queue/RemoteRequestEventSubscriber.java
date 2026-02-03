package gg.mylittleplanet.toolkit.message_queue;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.protocol.MLPProtocol.INSTANCE;

public interface RemoteRequestEventSubscriber<E extends RemoteRequestEvent<?>> extends EventSubscriber<E> {

    @Override
    default @NotNull CompletableFuture<Void> onEvent(@NotNull E e) {
        INSTANCE.getDebugLogger().debug(
                DebugSourceImpl.PROTOCOL_EVENTS,
                String.format("Received remote request event: %s", e)
        );

        return this.onEventInternal(e)
                .thenAccept(ignored ->
                        INSTANCE.getDebugLogger().debug(
                                DebugSourceImpl.PROTOCOL_EVENTS,
                                String.format("Sending remote event response: %s", e.getResponse())
                        )
                );
    }

    @NotNull CompletableFuture<Void> onEventInternal(@NotNull E event);
}
