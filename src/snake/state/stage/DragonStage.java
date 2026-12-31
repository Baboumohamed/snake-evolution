package snake.state.stage;

/**
 * State pattern — Concrete State for the final Dragon form (35+ growth points).
 * Can smash crates (length 5+) and wrap through the board borders.
 */
public final class DragonStage implements SnakeStage {
    @Override
    public String name() {
        return "Dragon";
    }

    @Override
    public int pointPercent() {
        return 200;
    }

    @Override
    public boolean canSmash() {
        return true;
    }

    @Override
    public boolean canWrap() {
        return true;
    }

    @Override
    public String styleId() {
        return "dragon";
    }

    @Override
    public int threshold() {
        return DRAGON_THRESHOLD;
    }

    @Override
    public int nextThreshold() {
        return -1;
    }

    @Override
    public SnakeStage next(int growthPoints) {
        return this;
    }
}
