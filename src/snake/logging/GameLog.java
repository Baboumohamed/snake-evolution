package snake.logging;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.FileHandler;
import java.util.logging.Formatter;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/**
 * Writes significant game events (state transitions, factory selection,
 * evolutions, effects, missions, collisions) to a log file using
 * {@code java.util.logging}. Avoids any static mutable state or Singleton.
 */
public final class GameLog implements AutoCloseable {
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Logger logger;
    private final FileHandler handler;

    public GameLog(Path logFile) {
        Logger anonymous = Logger.getAnonymousLogger();
        anonymous.setUseParentHandlers(false);
        FileHandler opened = null;
        try {
            Path parent = logFile.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            opened = new FileHandler(logFile.toString(), true);
            opened.setFormatter(new Formatter() {
                @Override
                public String format(LogRecord record) {
                    return "[" + LocalDateTime.now().format(TS) + "] "
                            + record.getLevel() + ": " + record.getMessage() + System.lineSeparator();
                }
            });
            anonymous.addHandler(opened);
        } catch (IOException ignored) {
            // Logging failures must never crash the game.
        }
        this.logger = anonymous;
        this.handler = opened;
    }

    public void info(String message) {
        logger.info(message);
    }

    @Override
    public void close() {
        if (handler != null) {
            handler.flush();
            handler.close();
        }
    }
}
