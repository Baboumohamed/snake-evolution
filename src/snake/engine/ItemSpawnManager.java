package snake.engine;

import snake.factory.WorldFactory;
import snake.model.Apple;
import snake.model.AppleType;
import snake.model.LevelLayout;
import snake.model.PowerUp;
import snake.model.PowerUpType;
import snake.model.Snake;

import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Owns periodic spawn timers and item-expiration logic for a world,
 * keeping {@link GameEngine} concise and focused on the 14-step tick flow.
 */
final class ItemSpawnManager {
    static final long GOLDEN_SPAWN_MS = 10_000L;
    static final long POWERUP_SPAWN_MS = 12_000L;
    static final long ROTTEN_SPAWN_MS = 15_000L;

    private final Spawner spawner;
    private final Random random;
    private long goldenTimerMs;
    private long rottenTimerMs;
    private long powerUpTimerMs;

    ItemSpawnManager(Random random) {
        this.random = Objects.requireNonNull(random, "random");
        this.spawner = new Spawner(random);
    }

    void resetTimers() {
        goldenTimerMs = 0L;
        rottenTimerMs = 0L;
        powerUpTimerMs = 0L;
    }

    /** Advances spawn timers and expires any timed apples or power-up on the board. */
    PowerUp advanceAndExpire(long dt, List<Apple> apples, PowerUp powerUp) {
        goldenTimerMs += dt;
        rottenTimerMs += dt;
        powerUpTimerMs += dt;
        apples.removeIf(a -> {
            a.advance(dt);
            return a.isExpired();
        });
        if (powerUp != null) {
            powerUp.advance(dt);
            if (powerUp.isExpired()) {
                return null;
            }
        }
        return powerUp;
    }

    /** Spawns any red, golden, rotten apple, or power-up that is currently due. */
    PowerUp spawnDueItems(
            WorldFactory factory,
            LevelLayout layout,
            Snake snake,
            List<Apple> apples,
            PowerUp powerUp) {

        if (apples.stream().noneMatch(a -> a.type() == AppleType.RED)) {
            spawnApple(AppleType.RED, factory, layout, snake, apples, powerUp);
        }
        if (goldenTimerMs >= GOLDEN_SPAWN_MS) {
            goldenTimerMs -= GOLDEN_SPAWN_MS;
            if (apples.stream().noneMatch(a -> a.type() == AppleType.GOLDEN)) {
                spawnApple(AppleType.GOLDEN, factory, layout, snake, apples, powerUp);
            }
        }
        if (rottenTimerMs >= ROTTEN_SPAWN_MS) {
            rottenTimerMs -= ROTTEN_SPAWN_MS;
            if (apples.stream().noneMatch(a -> a.type() == AppleType.ROTTEN)) {
                spawnApple(AppleType.ROTTEN, factory, layout, snake, apples, powerUp);
            }
        }
        if (powerUpTimerMs >= POWERUP_SPAWN_MS) {
            powerUpTimerMs -= POWERUP_SPAWN_MS;
            if (powerUp == null) {
                PowerUpType[] types = PowerUpType.values();
                PowerUpType chosen = types[random.nextInt(types.length)];
                powerUp = spawner.findFreeCell(layout, snake, apples, null)
                        .map(cell -> factory.createPowerUp(chosen, cell))
                        .orElse(null);
            }
        }
        return powerUp;
    }

    void spawnApple(
            AppleType type,
            WorldFactory factory,
            LevelLayout layout,
            Snake snake,
            List<Apple> apples,
            PowerUp powerUp) {
        spawner.findFreeCell(layout, snake, apples, powerUp)
                .ifPresent(cell -> apples.add(factory.createApple(type, cell)));
    }
}
