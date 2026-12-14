package com.nuclea.catalog.support;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import java.util.List;
import org.slf4j.LoggerFactory;

public final class LogCapture implements AutoCloseable {
    private final Logger logger;
    private final Level previousLevel;
    private final ListAppender<ILoggingEvent> appender = new ListAppender<>();

    private LogCapture(Logger logger) {
        this.logger = logger;
        this.previousLevel = logger.getLevel();
    }

    public static LogCapture of(Class<?> type) {
        return start((Logger) LoggerFactory.getLogger(type));
    }

    public static LogCapture ofRoot() {
        return start((Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME));
    }

    private static LogCapture start(Logger logger) {
        LogCapture capture = new LogCapture(logger);
        capture.appender.start();
        logger.addAppender(capture.appender);
        return capture;
    }

    public List<ILoggingEvent> events() {
        return List.copyOf(appender.list);
    }

    public List<String> messages() {
        return events().stream().map(ILoggingEvent::getFormattedMessage).toList();
    }

    @Override
    public void close() {
        logger.detachAppender(appender);
        logger.setLevel(previousLevel);
        appender.stop();
    }
}
