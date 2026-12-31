package snake.decorator;

/**
 * Decorator pattern — Concrete Decorator for Ghost:
 * passes through own body, rocks, and crates (never the board border).
 */
public final class GhostDecorator extends AbilityDecorator {
    public GhostDecorator(SnakeAbilities wrapped) {
        super(wrapped);
    }

    @Override
    public boolean canPassObstacles() {
        return true;
    }

    @Override
    public boolean canPassSelf() {
        return true;
    }
}
