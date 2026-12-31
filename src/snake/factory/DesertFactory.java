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

import java.util.ArrayList;
import java.util.List;

/**
 * Abstract Factory pattern — Concrete Factory for World 2: Desert.
 * Sand-and-terracotta palette, 140 ms tick, 6 s golden apple lifetime,
 * horizontal rock walls and 4 crates.
 */
public final class DesertFactory implements WorldFactory {
    public static final int BASE_TICK_MS = 140;
    public static final long GOLDEN_LIFETIME_MS = 6_000L;
    public static final long ROTTEN_LIFETIME_MS = 8_000L;

    @Override
    public String worldName() {
        return "Desert";
    }

    @Override
    public int baseTickMs() {
        return BASE_TICK_MS;
    }

    @Override
    public LevelLayout createLayout() {
        List<Obstacle> obstacles = new ArrayList<>();
        for (int x = 6; x <= 23; x++) {
            obstacles.add(new Obstacle(ObstacleType.ROCK, new Cell(x, 6)));
            obstacles.add(new Obstacle(ObstacleType.ROCK, new Cell(x, 13)));
        }
        obstacles.add(new Obstacle(ObstacleType.CRATE, new Cell(12, 9)));
        obstacles.add(new Obstacle(ObstacleType.CRATE, new Cell(20, 11)));
        obstacles.add(new Obstacle(ObstacleType.CRATE, new Cell(3, 3)));
        obstacles.add(new Obstacle(ObstacleType.CRATE, new Cell(26, 16)));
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
        return new MissionGroup("Desert")
                .add(Mission.counter("Eat 12 apples", 12,
                        e -> (e instanceof GameEvent.AppleEaten a && a.type().countsAsMissionApple()) ? 1 : 0))
                .add(Mission.counter("Eat 3 golden apples", 3,
                        e -> (e instanceof GameEvent.AppleEaten a && a.type() == AppleType.GOLDEN) ? 1 : 0))
                .add(Mission.durationSeconds("Survive 60 s", 60));
    }

    @Override
    public Theme createTheme() {
        return new Theme(
                0x3B2A1A, // warm dark sand background
                0x4E3824, // grid line
                0xA45A3D, // terracotta rock
                0xD49A4A, // desert crate
                0xF2A65A, // accent
                0xFFF1E0, // text
                0x281B10, // panel background
                0x63C172, // snake body A
                0x3F9B4E, // snake body B
                0x8FE39A  // snake head
        );
    }
}
