package snake.state.stage;

/**
 * State pattern — State interface for snake evolution forms.
 *
 * <p>Each stage defines its score multiplier, crate-smashing ability,
 * border-wrapping ability, visual style identifier, and evolution transition
 * rule. Checking thresholds from highest to lowest lets a single large meal
 * skip intermediate stages cleanly.</p>
 */
public interface SnakeStage {
    int VIPER_THRESHOLD = 6;
    int PYTHON_THRESHOLD = 18;
    int DRAGON_THRESHOLD = 35;

    String name();

    int pointPercent();

    boolean canSmash();

    boolean canWrap();

    String styleId();

    int threshold();

    /** Threshold of the next evolution stage, or -1 if already at max stage. */
    int nextThreshold();

    /**
     * Returns the stage the snake should be in for the given cumulative
     * {@code growthPoints} (returning {@code this} if no evolution occurs).
     */
    SnakeStage next(int growthPoints);
}
