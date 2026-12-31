package snake.model;

/**
 * Types of apples and their scoring, growth, and length effects.
 */
public enum AppleType {
    RED(10, 1, 1, true),
    GOLDEN(30, 1, 3, true),
    ROTTEN(-10, -2, 0, false);

    private final int basePoints;
    private final int lengthDelta;
    private final int growthPoints;
    private final boolean countsAsMissionApple;

    AppleType(int basePoints, int lengthDelta, int growthPoints, boolean countsAsMissionApple) {
        this.basePoints = basePoints;
        this.lengthDelta = lengthDelta;
        this.growthPoints = growthPoints;
        this.countsAsMissionApple = countsAsMissionApple;
    }

    public int basePoints() {
        return basePoints;
    }

    /** Positive means segments to queue for growth; negative means segments to shrink immediately. */
    public int lengthDelta() {
        return lengthDelta;
    }

    public int growthPoints() {
        return growthPoints;
    }

    /** In missions, "eating an apple" refers only to red or golden apples. */
    public boolean countsAsMissionApple() {
        return countsAsMissionApple;
    }
}
