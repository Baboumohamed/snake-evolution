package snake.decorator;

/**
 * Decorator pattern — Concrete Decorator for Shield: absorbs one fatal collision.
 */
public final class ShieldDecorator extends AbilityDecorator {
    public ShieldDecorator(SnakeAbilities wrapped) {
        super(wrapped);
    }

    @Override
    public boolean hasShield() {
        return true;
    }
}
