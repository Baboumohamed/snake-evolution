package snake.factory;

import snake.mission.MissionGroup;
import snake.model.Apple;
import snake.model.AppleType;
import snake.model.Cell;
import snake.model.LevelLayout;
import snake.model.PowerUp;
import snake.model.PowerUpType;
import snake.model.Theme;

/**
 * Abstract Factory pattern — Abstract Factory interface for creating a world's
 * consistent family of objects (layout, items, missions, and theme).
 *
 * <p>Problem: each world needs a matching layout, tick delay, golden apple
 * lifetime, missions, and color palette. Using an Abstract Factory lets the
 * engine remain completely agnostic of concrete worlds.</p>
 */
public interface WorldFactory {
    String worldName();

    int baseTickMs();

    LevelLayout createLayout();

    Apple createApple(AppleType type, Cell at);

    PowerUp createPowerUp(PowerUpType type, Cell at);

    MissionGroup createMissions();

    Theme createTheme();
}
