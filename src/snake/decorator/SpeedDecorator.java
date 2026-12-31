package snake.decorator;

/**
 * Decorator pattern — Concrete Decorator for Speed Boost:
 * tick delay x 0.7 and +5 bonus points on positive apple scores.
 */
public final class SpeedDecorator extends AbilityDecorator {
    public static final int APPLE_BONUS_POINTS = 5;

    public SpeedDecorator(SnakeAbilities wrapped) {
        super(wrapped);
    }

    @Override
    public int tickDelayMs() {
        return Math.max(40, (super.tickDelayMs() * 7) / 10);
    }

    @Override
    public int pointsForApple(int basePoints) {
        int points = super.pointsForApple(basePoints);
        return basePoints > 0 ? points + APPLE_BONUS_POINTS : points;
    }
}
