package snake.state.stage;

/**
 * State pattern — Concrete State for the starting Hatchling form (0..5 growth points).
 */
public final class HatchlingStage implements SnakeStage {
    @Override
    public String name() {
        return "Hatchling";
    }

    @Override
    public int pointPercent() {
        return 100;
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
        return "hatchling";
    }

    @Override
    public int threshold() {
        return 0;
    }

    @Override
    public int nextThreshold() {
        return VIPER_THRESHOLD;
    }

    @Override
    public SnakeStage next(int growthPoints) {
        if (growthPoints >= DRAGON_THRESHOLD) {
            return new DragonStage();
        }
        if (growthPoints >= PYTHON_THRESHOLD) {
            return new PythonStage();
        }
        if (growthPoints >= VIPER_THRESHOLD) {
            return new ViperStage();
        }
        return this;
    }
}
