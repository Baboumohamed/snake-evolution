package snake.decorator;

import snake.state.stage.SnakeStage;

import java.util.Objects;

/**
 * Decorator pattern — Concrete Component providing baseline abilities from the
 * current world's tick delay and the snake's evolution stage.
 */
public final class BaseAbilities implements SnakeAbilities {
    private final int baseTickMs;
    private final SnakeStage stage;

    public BaseAbilities(int baseTickMs, SnakeStage stage) {
        this.baseTickMs = Math.max(1, baseTickMs);
        this.stage = Objects.requireNonNull(stage, "stage");
    }

    @Override
    public int tickDelayMs() {
        return baseTickMs;
    }

    @Override
    public int pointsForApple(int basePoints) {
        if (basePoints <= 0) {
            return basePoints;
        }
        return (basePoints * stage.pointPercent()) / 100;
    }

    @Override
    public boolean canPassObstacles() {
        return false;
    }

    @Override
    public boolean canPassSelf() {
        return false;
    }

    @Override
    public boolean hasShield() {
        return false;
    }
}
