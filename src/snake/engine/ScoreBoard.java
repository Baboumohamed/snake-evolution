package snake.engine;

/**
 * Tracks current score (never below 0), best score, cumulative growth points,
 * and world-start checkpoint values so restarting a world restores them cleanly.
 */
public final class ScoreBoard {
    private int score;
    private int bestScore;
    private int growthPoints;

    private int checkpointScore;
    private int checkpointGrowthPoints;

    public ScoreBoard(int initialBestScore) {
        this.bestScore = Math.max(0, initialBestScore);
        this.score = 0;
        this.growthPoints = 0;
        saveCheckpoint();
    }

    public int score() {
        return score;
    }

    public int bestScore() {
        return bestScore;
    }

    public int growthPoints() {
        return growthPoints;
    }

    /** Adds positive or negative points, clamping the score to at least 0. */
    public void addPoints(int delta) {
        score = Math.max(0, score + delta);
        if (score > bestScore) {
            bestScore = score;
        }
    }

    /** Adds growth points (cumulative over the whole run, never lost). */
    public void addGrowthPoints(int points) {
        if (points > 0) {
            growthPoints += points;
        }
    }

    /** Sets growth points directly (used only by --demo stage jumps). */
    public void setGrowthPoints(int points) {
        growthPoints = Math.max(0, points);
    }

    /** Saves score and growth points at the start of a world. */
    public void saveCheckpoint() {
        checkpointScore = score;
        checkpointGrowthPoints = growthPoints;
    }

    /** Restores score and growth points to the saved world-start checkpoint. */
    public void restoreCheckpoint() {
        score = checkpointScore;
        growthPoints = checkpointGrowthPoints;
    }

    /** Resets score and growth points for a brand-new run, keeping bestScore. */
    public void resetRun() {
        score = 0;
        growthPoints = 0;
        saveCheckpoint();
    }
}
