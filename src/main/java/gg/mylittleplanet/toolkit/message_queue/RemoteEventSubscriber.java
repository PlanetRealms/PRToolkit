package gg.mylittleplanet.toolkit.message_queue;

import gg.mylittleplanet.commons.logger.DebugLogger;
import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import org.jetbrains.annotations.NotNull;

public interface RemoteEventSubscriber<E> extends EventSubscriber<E, Void> {

    @NotNull DebugLogger getDebugLogger();

    @Override
    default @NotNull Void onEvent(@NotNull E e) {
        this.getDebugLogger().debug(
                DebugSourceImpl.REMOTE_EVENTS,
                String.format("Received remote event: %s", e)
        );
        this.onEventInternal(e);
        return null;
    }

    void onEventInternal(@NotNull E event);
}
