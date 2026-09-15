package com.planetrealms.toolkit.message_queue;

import com.planetrealms.commons.logger.DebugLogger;
import com.planetrealms.event.EventSubscriber;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import org.jetbrains.annotations.NotNull;

public interface RemoteEventSubscriber<E> extends EventSubscriber<E, Void> {

    @NotNull DebugLogger getDebugLogger();

    @Override
    default Void onEvent(@NotNull E e) {
        this.getDebugLogger().debug(
                DebugSourceImpl.REMOTE_EVENTS,
                String.format("Received remote event: %s", e)
        );
        this.onEventInternal(e);
        return null;
    }

    void onEventInternal(@NotNull E event);
}
