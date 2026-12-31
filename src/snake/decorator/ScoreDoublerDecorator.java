package snake.decorator;

/**
 * Decorator pattern — Concrete Decorator for Score Doubler:
 * doubles positive apple points.
 */
public final class ScoreDoublerDecorator extends AbilityDecorator {
    public ScoreDoublerDecorator(SnakeAbilities wrapped) {
        super(wrapped);
    }

    @Override
    public int pointsForApple(int basePoints) {
        int points = super.pointsForApple(basePoints);
        return basePoints > 0 ? points * 2 : points;
    }
}
