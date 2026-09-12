package com.planetrealms.toolkit.logger;

import com.planetrealms.commons.logger.DebugLevel;
import com.planetrealms.commons.logger.LogSink;
import com.planetrealms.protocol.logging.AudienceDebugLogger;
import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.logging.Level;
import java.util.logging.Logger;

@UtilityClass
public final class DebugLoggerFactory {

    public static @NotNull LogSink createSink(@NotNull Logger julLogger) {
        return (level, source, message, t) -> {
            final Level julLevel = switch (level) {
                case TRACE, DEBUG, INFO -> Level.INFO;
                case WARN -> Level.WARNING;
                case ERROR -> Level.SEVERE;
            };
            if (t != null)
                julLogger.log(julLevel, message, t);
             else
                julLogger.log(julLevel, message);
        };
    }
    
    public static @NotNull AudienceDebugLogger create(@NotNull Logger julLogger,
                                              @NotNull JavaPlugin javaPlugin,
                                              @NotNull DebugLevel minLevel) {
        final AudienceDebugLogger logger = new AudienceDebugLogger(createSink(julLogger), javaPlugin.getName(), Bukkit::getPlayer);
        logger.setMinLevel(minLevel);
        return logger;
    }
}
