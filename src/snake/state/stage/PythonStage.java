package snake.state.stage;

/**
 * State pattern — Concrete State for the Python form (18..34 growth points).
 * Gains the ability to smash crates when length is 5 or more.
 */
public final class PythonStage implements SnakeStage {
    @Override
    public String name() {
        return "Python";
    }

    @Override
    public int pointPercent() {
        return 150;
    }

    @Override
    public boolean canSmash() {
        return true;
    }

    @Override
    public boolean canWrap() {
        return false;
    }

    @Override
    public String styleId() {
        return "python";
    }

    @Override
    public int threshold() {
        return PYTHON_THRESHOLD;
    }

    @Override
    public int nextThreshold() {
        return DRAGON_THRESHOLD;
    }

    @Override
    public SnakeStage next(int growthPoints) {
        if (growthPoints >= DRAGON_THRESHOLD) {
            return new DragonStage();
        }
        return this;
    }
}
