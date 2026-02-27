package com.sb.cm.ufs.cash.util;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import ru.sbrf.ufs.platform.logger.LoggerFactory;

public class LogLevelUtils {
    private static final LoggerContext loggerContext = (LoggerContext) LoggerFactory.getILoggerFactory();


    public static void setLogLevel(String name, String level) {
        try {
            Logger logger = name.equalsIgnoreCase("root")
                    ? loggerContext.getLogger(name)
                    : loggerContext.exists(name);

            if (logger == null) return;

            logger.setLevel(Level.toLevel(level));
        } catch (Exception ignored) {
        }
    }
}
