package snake.model;

/**
 * Types of power-ups. The declaration order is also the fixed order used to
 * rebuild the Decorator chain so effects never depend on pickup order.
 */
public enum PowerUpType {
    SPEED("Speed Boost", 6_000L),
    SLOW("Slow Time", 6_000L),
    SHIELD("Shield", -1L),
    GHOST("Ghost", 5_000L),
    DOUBLER("Score Doubler", 8_000L);

    private final String displayName;
    private final long durationMs;

    PowerUpType(String displayName, long durationMs) {
        this.displayName = displayName;
        this.durationMs = durationMs;
    }

    public String displayName() {
        return displayName;
    }

    /** Duration in milliseconds of game time, or -1 if active until consumed. */
    public long durationMs() {
        return durationMs;
    }

    public boolean isTimed() {
        return durationMs > 0;
    }
}
