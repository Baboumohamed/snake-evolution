package snake.decorator;

/**
 * Decorator pattern — Concrete Decorator for Slow Time: tick delay x 1.4.
 */
public final class SlowDecorator extends AbilityDecorator {
    public SlowDecorator(SnakeAbilities wrapped) {
        super(wrapped);
    }

    @Override
    public int tickDelayMs() {
        return (super.tickDelayMs() * 14) / 10;
    }
}
