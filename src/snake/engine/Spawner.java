package snake.engine;

import snake.model.Apple;
import snake.model.Cell;
import snake.model.LevelLayout;
import snake.model.PowerUp;
import snake.model.Snake;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;

/**
 * Picks valid free cells for newly spawned apples and power-ups using a single
 * injected {@link Random} instance.
 */
public final class Spawner {
    public static final int MIN_HEAD_DISTANCE = 3;

    private final Random random;

    public Spawner(Random random) {
        this.random = Objects.requireNonNull(random, "random");
    }

    /**
     * Returns a random free cell with no snake, obstacle, or item, strictly
     * more than {@link #MIN_HEAD_DISTANCE} Manhattan cells away from the snake head.
     */
    public Optional<Cell> findFreeCell(
            LevelLayout layout,
            Snake snake,
            List<Apple> apples,
            PowerUp powerUp) {

        Cell head = snake.head();
        List<Cell> candidates = new ArrayList<>();

        for (int y = 0; y < layout.height(); y++) {
            for (int x = 0; x < layout.width(); x++) {
                Cell cell = new Cell(x, y);
                if (cell.manhattanDistance(head) <= MIN_HEAD_DISTANCE) {
                    continue;
                }
                if (layout.hasObstacle(cell) || snake.occupies(cell)) {
                    continue;
                }
                if (isOccupiedByApple(cell, apples)) {
                    continue;
                }
                if (powerUp != null && powerUp.cell().equals(cell)) {
                    continue;
                }
                candidates.add(cell);
            }
        }

        if (candidates.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(candidates.get(random.nextInt(candidates.size())));
    }

    private boolean isOccupiedByApple(Cell cell, List<Apple> apples) {
        for (Apple apple : apples) {
            if (apple.cell().equals(cell)) {
                return true;
            }
        }
        return false;
    }
}
