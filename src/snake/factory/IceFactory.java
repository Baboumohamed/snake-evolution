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
 * Abstract Factory pattern — Concrete Factory for World 3: Ice.
 * Deep blue and white palette, 120 ms tick, 5 s golden apple lifetime,
 * four 2x2 rock pillars, split central wall, and 4 crates.
 */
public final class IceFactory implements WorldFactory {
    public static final int BASE_TICK_MS = 120;
    public static final long GOLDEN_LIFETIME_MS = 5_000L;
    public static final long ROTTEN_LIFETIME_MS = 8_000L;

    @Override
    public String worldName() {
        return "Ice";
    }

    @Override
    public int baseTickMs() {
        return BASE_TICK_MS;
    }

    @Override
    public LevelLayout createLayout() {
        List<Obstacle> obstacles = new ArrayList<>();
        addPillar(obstacles, 7, 4);
        addPillar(obstacles, 20, 4);
        addPillar(obstacles, 7, 14);
        addPillar(obstacles, 20, 14);
        for (int y = 2; y <= 7; y++) {
            obstacles.add(new Obstacle(ObstacleType.ROCK, new Cell(15, y)));
        }
        for (int y = 12; y <= 17; y++) {
            obstacles.add(new Obstacle(ObstacleType.ROCK, new Cell(15, y)));
        }
        obstacles.add(new Obstacle(ObstacleType.CRATE, new Cell(11, 9)));
        obstacles.add(new Obstacle(ObstacleType.CRATE, new Cell(19, 11)));
        obstacles.add(new Obstacle(ObstacleType.CRATE, new Cell(3, 16)));
        obstacles.add(new Obstacle(ObstacleType.CRATE, new Cell(26, 3)));
        return new LevelLayout(LevelLayout.DEFAULT_WIDTH, LevelLayout.DEFAULT_HEIGHT, GOLDEN_LIFETIME_MS, obstacles);
    }

    private void addPillar(List<Obstacle> obstacles, int topLeftX, int topLeftY) {
        obstacles.add(new Obstacle(ObstacleType.ROCK, new Cell(topLeftX, topLeftY)));
        obstacles.add(new Obstacle(ObstacleType.ROCK, new Cell(topLeftX + 1, topLeftY)));
        obstacles.add(new Obstacle(ObstacleType.ROCK, new Cell(topLeftX, topLeftY + 1)));
        obstacles.add(new Obstacle(ObstacleType.ROCK, new Cell(topLeftX + 1, topLeftY + 1)));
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
        return new MissionGroup("Ice")
                .add(Mission.counter("Eat 15 apples", 15,
                        e -> (e instanceof GameEvent.AppleEaten a && a.type().countsAsMissionApple()) ? 1 : 0))
                .add(Mission.counter("Collect 3 power-ups", 3,
                        e -> e instanceof GameEvent.PowerUpCollected ? 1 : 0))
                .add(Mission.counter("Smash 2 crates", 2,
                        e -> e instanceof GameEvent.CrateSmashed ? 1 : 0))
                .add(Mission.threshold("Reach Dragon stage", 1,
                        e -> (e instanceof GameEvent.StageChanged s && "Dragon".equals(s.stageName())) ? 1 : 0));
    }

    @Override
    public Theme createTheme() {
        return new Theme(
                0x0D1F3C, // deep ice blue background
                0x19335A, // crisp grid line
                0xB7D8F2, // ice rock
                0x7AA6C9, // frosted crate
                0x6CE5FF, // accent
                0xF2FAFF, // white text
                0x081529, // panel background
                0x49E3B5, // snake body A
                0x2CB692, // snake body B
                0x8EFCE0  // snake head
        );
    }
}
