package com.planetrealms.toolkit.logger;

import com.planetrealms.commons.logger.DebugLevel;
import com.planetrealms.commons.logger.LogSink;
import lombok.experimental.UtilityClass;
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
    
    public static @NotNull BukkitDebugLogger create(@NotNull Logger julLogger,
                                              @NotNull JavaPlugin javaPlugin,
                                              @NotNull DebugLevel minLevel) {
        final BukkitDebugLogger logger = new BukkitDebugLogger(createSink(julLogger), javaPlugin);
        logger.setMinLevel(minLevel);
        return logger;
    }
}
