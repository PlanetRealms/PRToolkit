package com.planetrealms.toolkit.callback;

import org.jetbrains.annotations.NotNull;

public record CallbackData(@NotNull CallbackType type,
                           @NotNull AbstractCallback<?, ?> callback) {
}
