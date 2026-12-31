package snake.model;

import java.util.Objects;

/**
 * An apple placed on the board, optionally expiring after a game-time lifetime.
 */
public final class Apple {
    private final AppleType type;
    private final Cell cell;
    private final boolean expires;
    private long remainingMs;

    /** Creates an apple that does not expire (for example, the red apple). */
    public Apple(AppleType type, Cell cell) {
        this(type, cell, false, 0);
    }

    /** Creates an apple with a fixed lifetime in milliseconds of game time. */
    public Apple(AppleType type, Cell cell, long lifetimeMs) {
        this(type, cell, lifetimeMs > 0, Math.max(0, lifetimeMs));
    }

    private Apple(AppleType type, Cell cell, boolean expires, long remainingMs) {
        this.type = Objects.requireNonNull(type, "type");
        this.cell = Objects.requireNonNull(cell, "cell");
        this.expires = expires;
        this.remainingMs = remainingMs;
    }

    public AppleType type() {
        return type;
    }

    public Cell cell() {
        return cell;
    }

    public boolean expires() {
        return expires;
    }

    public long remainingMs() {
        return remainingMs;
    }

    /** Advances this apple's expiration timer by {@code deltaMs} of game time. */
    public void advance(long deltaMs) {
        if (expires && deltaMs > 0) {
            remainingMs = Math.max(0, remainingMs - deltaMs);
        }
    }

    public boolean isExpired() {
        return expires && remainingMs <= 0;
    }
}
