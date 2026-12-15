package io.github.tpwalke2.plausiblyvanilla.gametest.fixture;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.Appender;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.Logger;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.apache.logging.log4j.core.config.Property;

/** Collects the error-level messages one named logger emits while open. Game-test-only. */
public final class LogCapture extends AbstractAppender implements AutoCloseable {
    private final List<String> errors = new CopyOnWriteArrayList<>();
    private final Logger logger;

    public LogCapture(String loggerName) {
        super("capture-" + loggerName, null, null, true, Property.EMPTY_ARRAY);
        this.logger = (Logger) LogManager.getLogger(loggerName);
        start();
        logger.addAppender(this);
    }

    @Override
    public void append(LogEvent event) {
        if (event.getLevel().isMoreSpecificThan(Level.ERROR)) {
            errors.add(event.getMessage().getFormattedMessage());
        }
    }

    public List<String> errors() {
        return errors;
    }

    @Override
    public void close() {
        logger.removeAppender(this);
        stop();
    }
}
