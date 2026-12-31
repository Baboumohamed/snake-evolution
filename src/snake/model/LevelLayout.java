package snake.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Holds board dimensions, golden apple lifetime, and the mutable obstacle map
 * for a single world play-through (smashing a crate removes it until restart).
 */
public final class LevelLayout {
    public static final int DEFAULT_WIDTH = 30;
    public static final int DEFAULT_HEIGHT = 20;

    private final int width;
    private final int height;
    private final long goldenLifetimeMs;
    private final Map<Cell, Obstacle> obstacles = new LinkedHashMap<>();

    public LevelLayout(int width, int height, long goldenLifetimeMs, List<Obstacle> initialObstacles) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Board dimensions must be positive");
        }
        this.width = width;
        this.height = height;
        this.goldenLifetimeMs = Math.max(0, goldenLifetimeMs);
        Objects.requireNonNull(initialObstacles, "initialObstacles");
        for (Obstacle obstacle : initialObstacles) {
            obstacles.put(obstacle.cell(), obstacle);
        }
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public long goldenLifetimeMs() {
        return goldenLifetimeMs;
    }

    public boolean inBounds(Cell cell) {
        return cell.x() >= 0 && cell.x() < width && cell.y() >= 0 && cell.y() < height;
    }

    public Optional<Obstacle> obstacleAt(Cell cell) {
        return Optional.ofNullable(obstacles.get(cell));
    }

    public boolean hasObstacle(Cell cell) {
        return obstacles.containsKey(cell);
    }

    public List<Obstacle> obstacles() {
        return Collections.unmodifiableList(new ArrayList<>(obstacles.values()));
    }

    /** Removes a crate at {@code cell} if present. Returns true if a crate was removed. */
    public boolean removeCrate(Cell cell) {
        Obstacle existing = obstacles.get(cell);
        if (existing != null && existing.type() == ObstacleType.CRATE) {
            obstacles.remove(cell);
            return true;
        }
        return false;
    }
}
