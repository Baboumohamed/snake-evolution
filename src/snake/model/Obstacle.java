package snake.model;

import java.util.Objects;

/**
 * An obstacle occupying a single cell on the board.
 */
public record Obstacle(ObstacleType type, Cell cell) {
    public Obstacle {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(cell, "cell");
    }
}
