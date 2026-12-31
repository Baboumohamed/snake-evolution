package snake.decorator;

import java.util.Objects;

/**
 * Decorator pattern — Abstract Decorator wrapping another {@link SnakeAbilities}
 * and forwarding all calls by default.
 */
public abstract class AbilityDecorator implements SnakeAbilities {
    private final SnakeAbilities wrapped;

    protected AbilityDecorator(SnakeAbilities wrapped) {
        this.wrapped = Objects.requireNonNull(wrapped, "wrapped");
    }

    @Override
    public int tickDelayMs() {
        return wrapped.tickDelayMs();
    }

    @Override
    public int pointsForApple(int basePoints) {
        return wrapped.pointsForApple(basePoints);
    }

    @Override
    public boolean canPassObstacles() {
        return wrapped.canPassObstacles();
    }

    @Override
    public boolean canPassSelf() {
        return wrapped.canPassSelf();
    }

    @Override
    public boolean hasShield() {
        return wrapped.hasShield();
    }
}
