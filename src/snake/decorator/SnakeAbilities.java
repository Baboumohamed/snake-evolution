package snake.decorator;

/**
 * Decorator pattern — Component interface describing the snake's active
 * movement speed, scoring, and collision abilities.
 */
public interface SnakeAbilities {
    int tickDelayMs();

    int pointsForApple(int basePoints);

    boolean canPassObstacles();

    boolean canPassSelf();

    boolean hasShield();
}
