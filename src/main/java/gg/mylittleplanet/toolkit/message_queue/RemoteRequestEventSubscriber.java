package gg.mylittleplanet.toolkit.message_queue;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.protocol.MLPProtocol.INSTANCE;

public interface RemoteRequestEventSubscriber<E extends RemoteEvent, R extends RemoteEvent> extends EventSubscriber<E, R> {

    @Override
    default @NotNull CompletableFuture<R> onEvent(@NotNull E e) {
        INSTANCE.getDebugLogger().debug(
                DebugSourceImpl.PROTOCOL_EVENTS,
                String.format("Received remote request event: %s", e)
        );

        return this.onEventInternal(e)
                .thenApply(passthrough -> {
                            INSTANCE.getDebugLogger().debug(
                                    DebugSourceImpl.PROTOCOL_EVENTS,
                                    String.format("Sending remote event response: %s", passthrough)
                            );

                            return passthrough;
                        }
                );
    }

    @NotNull CompletableFuture<R> onEventInternal(@NotNull E event);
}
