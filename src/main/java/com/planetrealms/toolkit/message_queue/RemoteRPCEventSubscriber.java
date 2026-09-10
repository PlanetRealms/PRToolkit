package com.planetrealms.toolkit.message_queue;

import com.planetrealms.event.impl.rabbitmq.rpc.RPCEvent;
import com.planetrealms.event.impl.rabbitmq.rpc.RPCEventSubscriber;
import com.planetrealms.event.impl.rabbitmq.rpc.RPCResponse;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.protocol.PRProtocol.INSTANCE;

public interface RemoteRPCEventSubscriber<E extends RPCEvent<?>> extends RPCEventSubscriber<E> {

    @Override
    default @NotNull CompletableFuture<RPCResponse<?>> onEvent(@NotNull E e) {
        INSTANCE.getDebugLogger().debug(
                DebugSourceImpl.PROTOCOL_EVENTS,
                String.format("Received remote request event: %s", e)
        );

        return this.onEventInternal(e)
                .thenApply(passthrough -> {
                            INSTANCE.getDebugLogger().debug(
                                    DebugSourceImpl.PROTOCOL_EVENTS,
                                    String.format("Processed remote request event: %s, response: %s", e, passthrough)
                            );

                            return passthrough;
                        }
                );
    }

    @NotNull CompletableFuture<RPCResponse<?>> onEventInternal(@NotNull E event);
}
