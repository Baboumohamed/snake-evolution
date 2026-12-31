package snake.factory;

import snake.mission.Mission;
import snake.mission.MissionGroup;
import snake.model.Apple;
import snake.model.AppleType;
import snake.model.Cell;
import snake.model.GameEvent;
import snake.model.LevelLayout;
import snake.model.Obstacle;
import snake.model.ObstacleType;
import snake.model.PowerUp;
import snake.model.PowerUpType;
import snake.model.Theme;

import java.util.List;

/**
 * Abstract Factory pattern — Concrete Factory for World 1: Garden.
 * Retro navy-and-green palette, 160 ms tick, 8 s golden apple lifetime, 4 crates.
 */
public final class GardenFactory implements WorldFactory {
    public static final int BASE_TICK_MS = 160;
    public static final long GOLDEN_LIFETIME_MS = 8_000L;
    public static final long ROTTEN_LIFETIME_MS = 8_000L;

    @Override
    public String worldName() {
        return "Garden";
    }

    @Override
    public int baseTickMs() {
        return BASE_TICK_MS;
    }

    @Override
    public LevelLayout createLayout() {
        List<Obstacle> obstacles = List.of(
                new Obstacle(ObstacleType.CRATE, new Cell(12, 5)),
                new Obstacle(ObstacleType.CRATE, new Cell(18, 5)),
                new Obstacle(ObstacleType.CRATE, new Cell(12, 14)),
                new Obstacle(ObstacleType.CRATE, new Cell(18, 14))
        );
        return new LevelLayout(LevelLayout.DEFAULT_WIDTH, LevelLayout.DEFAULT_HEIGHT, GOLDEN_LIFETIME_MS, obstacles);
    }

    @Override
    public Apple createApple(AppleType type, Cell at) {
        return switch (type) {
            case RED -> new Apple(type, at);
            case GOLDEN -> new Apple(type, at, GOLDEN_LIFETIME_MS);
            case ROTTEN -> new Apple(type, at, ROTTEN_LIFETIME_MS);
        };
    }

    @Override
    public PowerUp createPowerUp(PowerUpType type, Cell at) {
        return new PowerUp(type, at);
    }

    @Override
    public MissionGroup createMissions() {
        return new MissionGroup("Garden")
                .add(Mission.counter("Eat 8 apples", 8,
                        e -> (e instanceof GameEvent.AppleEaten a && a.type().countsAsMissionApple()) ? 1 : 0))
                .add(Mission.threshold("Reach length 10", 10,
                        e -> e instanceof GameEvent.LengthChanged l ? l.newLength() : 0));
    }

    @Override
    public Theme createTheme() {
        return new Theme(
                0x111A2E, // dark navy background
                0x1C2944, // subtle grid line
                0x5A6577, // rock
                0xC88A3B, // crate
                0x4CE07A, // accent
                0xE8F1FF, // text
                0x0B1120, // panel background
                0x3AD664, // snake body A (bright green)
                0x24A84A, // snake body B (checkered green)
                0x6BFF8E  // snake head
        );
    }
}
