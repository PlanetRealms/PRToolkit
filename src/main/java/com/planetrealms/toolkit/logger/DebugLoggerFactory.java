package com.planetrealms.toolkit.logger;

import com.planetrealms.commons.logger.DebugLevel;
import com.planetrealms.commons.logger.LogSink;
import com.planetrealms.protocol.logging.AudienceDebugLogger;
import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.logging.Level;
import java.util.logging.Logger;

@UtilityClass
public final class DebugLoggerFactory {
    public static @NotNull LogSink createSink(@NotNull Logger julLogger) {
        return (level, source, message, throwable) -> {
            final Level julLevel = switch (level) {
                case TRACE, DEBUG, INFO -> Level.INFO;
                case WARN -> Level.WARNING;
                case ERROR -> Level.SEVERE;
            };
            if (throwable != null)
                julLogger.log(julLevel, message, throwable);
            else
                julLogger.log(julLevel, message);
        };
    }

    /** Preserves old behavior when no Loki sink is configured. */
    public static @NotNull AudienceDebugLogger create(
        @NotNull Logger julLogger,
        @NotNull JavaPlugin javaPlugin,
        @NotNull DebugLevel minLevel
    ) {
        return create(julLogger, javaPlugin, minLevel, null);
    }

    /** Suppressed entries (below the current console level) are sent to Loki. */
    public static @NotNull AudienceDebugLogger create(
        @NotNull Logger julLogger,
        @NotNull JavaPlugin javaPlugin,
        @NotNull DebugLevel minLevel,
        @Nullable LogSink suppressedSink
    ) {
        final LogSink consoleSink = createSink(julLogger);
        final AudienceDebugLogger logger = suppressedSink == null
            ? new AudienceDebugLogger(consoleSink, javaPlugin.getName(), Bukkit::getPlayer)
            : new AudienceDebugLogger(consoleSink, suppressedSink, javaPlugin.getName(), Bukkit::getPlayer);
        logger.setMinLevel(minLevel);
        return logger;
    }
}
