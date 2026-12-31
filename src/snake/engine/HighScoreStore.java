package snake.engine;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Loads and persists the best score as plain text. Missing, empty, negative,
 * or corrupt files safely return {@code 0} without crashing.
 */
public final class HighScoreStore {
    private final Path file;

    public HighScoreStore(Path file) {
        this.file = Objects.requireNonNull(file, "file");
    }

    public Path file() {
        return file;
    }

    public int load() {
        if (!Files.exists(file)) {
            return 0;
        }
        try {
            String raw = Files.readString(file, StandardCharsets.UTF_8).trim();
            if (raw.isEmpty()) {
                return 0;
            }
            int value = Integer.parseInt(raw);
            return Math.max(0, value);
        } catch (IOException | NumberFormatException ex) {
            return 0;
        }
    }

    public void save(int score) {
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(file, Integer.toString(Math.max(0, score)), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
            // Persistence failure must never crash the game.
        }
    }
}
