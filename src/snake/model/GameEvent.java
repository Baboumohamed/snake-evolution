package snake.model;

/**
 * Domain events published once per tick to the active mission group.
 */
public sealed interface GameEvent permits
        GameEvent.AppleEaten,
        GameEvent.PowerUpCollected,
        GameEvent.CrateSmashed,
        GameEvent.TimeElapsed,
        GameEvent.LengthChanged,
        GameEvent.StageChanged {

    record AppleEaten(AppleType type) implements GameEvent {
    }

    record PowerUpCollected(PowerUpType type) implements GameEvent {
    }

    record CrateSmashed() implements GameEvent {
    }

    record TimeElapsed(long deltaMs) implements GameEvent {
    }

    record LengthChanged(int newLength) implements GameEvent {
    }

    record StageChanged(String stageName) implements GameEvent {
    }
}
