package snake.state.stage;

/**
 * State pattern — Concrete State for the Viper form (6..17 growth points).
 */
public final class ViperStage implements SnakeStage {
    @Override
    public String name() {
        return "Viper";
    }

    @Override
    public int pointPercent() {
        return 150;
    }

    @Override
    public boolean canSmash() {
        return false;
    }

    @Override
    public boolean canWrap() {
        return false;
    }

    @Override
    public String styleId() {
        return "viper";
    }

    @Override
    public int threshold() {
        return VIPER_THRESHOLD;
    }

    @Override
    public int nextThreshold() {
        return PYTHON_THRESHOLD;
    }

    @Override
    public SnakeStage next(int growthPoints) {
        if (growthPoints >= DRAGON_THRESHOLD) {
            return new DragonStage();
        }
        if (growthPoints >= PYTHON_THRESHOLD) {
            return new PythonStage();
        }
        return this;
    }
}
