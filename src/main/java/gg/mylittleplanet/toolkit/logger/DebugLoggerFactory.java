package gg.mylittleplanet.toolkit.logger;

import gg.mylittleplanet.commons.logger.DebugLevel;
import gg.mylittleplanet.commons.logger.DebugLogger;
import gg.mylittleplanet.commons.logger.LogSink;
import lombok.experimental.UtilityClass;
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
    
    public static @NotNull DebugLogger create(@NotNull Logger julLogger,
                                              @NotNull String pluginName,
                                              @NotNull DebugLevel minLevel) {
        final DebugLogger logger = new DebugLogger(createSink(julLogger), pluginName);
        logger.setMinLevel(minLevel);
        return logger;
    }
}
