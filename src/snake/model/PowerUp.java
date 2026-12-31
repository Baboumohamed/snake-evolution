package snake.model;

import java.util.Objects;

/**
 * A power-up item on the board that expires after a game-time lifetime.
 */
public final class PowerUp {
    public static final long DEFAULT_BOARD_LIFETIME_MS = 8_000L;

    private final PowerUpType type;
    private final Cell cell;
    private long remainingMs;

    public PowerUp(PowerUpType type, Cell cell) {
        this(type, cell, DEFAULT_BOARD_LIFETIME_MS);
    }

    public PowerUp(PowerUpType type, Cell cell, long lifetimeMs) {
        this.type = Objects.requireNonNull(type, "type");
        this.cell = Objects.requireNonNull(cell, "cell");
        this.remainingMs = Math.max(0, lifetimeMs);
    }

    public PowerUpType type() {
        return type;
    }

    public Cell cell() {
        return cell;
    }

    public long remainingMs() {
        return remainingMs;
    }

    /** Advances this power-up's board expiration timer by {@code deltaMs} of game time. */
    public void advance(long deltaMs) {
        if (deltaMs > 0) {
            remainingMs = Math.max(0, remainingMs - deltaMs);
        }
    }

    public boolean isExpired() {
        return remainingMs <= 0;
    }
}
