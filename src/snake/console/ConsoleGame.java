package snake.console;

import snake.engine.GameEngine;
import snake.mission.MissionComponent;
import snake.model.Apple;
import snake.model.Cell;
import snake.model.InputCommand;
import snake.model.LevelLayout;
import snake.model.Obstacle;
import snake.model.ObstacleType;
import snake.model.PowerUp;
import snake.state.game.ScreenId;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * Turn-by-turn console frontend running the exact same {@link GameEngine}
 * as the Swing UI, with zero copied game rules and zero Swing/AWT imports.
 */
public final class ConsoleGame {
    private final GameEngine engine;
    private final BufferedReader in;
    private final PrintStream out;

    public ConsoleGame(GameEngine engine) {
        this(engine, new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)), System.out);
    }

    public ConsoleGame(GameEngine engine, BufferedReader in, PrintStream out) {
        this.engine = Objects.requireNonNull(engine, "engine");
        this.in = Objects.requireNonNull(in, "in");
        this.out = Objects.requireNonNull(out, "out");
    }

    public void run() throws IOException {
        out.println("=== Snake Evolution (Console Mode) ===");
        out.println("Commands: w/a/s/d move+tick, [empty]=continue, p=pause, enter/c=confirm, r=retry, m=menu, q=quit");
        if (engine.isDemoMode()) {
            out.println("Demo: 1/2/3 worlds, f1/f2/f3/f4 stages");
        }
        render();

        String line;
        boolean firstLine = true;
        while ((line = in.readLine()) != null) {
            if (firstLine && line.startsWith("\uFEFF")) {
                line = line.substring(1);
            }
            firstLine = false;
            String cmd = line.trim().toLowerCase();
            if ("q".equals(cmd)) {
                out.println("Goodbye.");
                break;
            }
            if (dispatch(cmd)) {
                render();
            }
        }
    }

    private boolean dispatch(String cmd) {
        switch (cmd) {
            case "w" -> { engine.handleCommand(InputCommand.UP); engine.update(); }
            case "s" -> { engine.handleCommand(InputCommand.DOWN); engine.update(); }
            case "a" -> { engine.handleCommand(InputCommand.LEFT); engine.update(); }
            case "d" -> { engine.handleCommand(InputCommand.RIGHT); engine.update(); }
            case "" -> {
                if (engine.screen() == ScreenId.MENU) {
                    engine.handleCommand(InputCommand.CONFIRM);
                } else {
                    engine.update();
                }
            }
            case "p" -> engine.handleCommand(InputCommand.PAUSE_TOGGLE);
            case "c", "enter" -> engine.handleCommand(InputCommand.CONFIRM);
            case "r" -> engine.handleCommand(InputCommand.RESTART);
            case "m" -> engine.handleCommand(InputCommand.MENU);
            case "1" -> engine.handleCommand(InputCommand.DEMO_WORLD_1);
            case "2" -> engine.handleCommand(InputCommand.DEMO_WORLD_2);
            case "3" -> engine.handleCommand(InputCommand.DEMO_WORLD_3);
            case "f1" -> engine.handleCommand(InputCommand.DEMO_STAGE_HATCHLING);
            case "f2" -> engine.handleCommand(InputCommand.DEMO_STAGE_VIPER);
            case "f3" -> engine.handleCommand(InputCommand.DEMO_STAGE_PYTHON);
            case "f4" -> engine.handleCommand(InputCommand.DEMO_STAGE_DRAGON);
            default -> {
                out.println("Unknown command: " + cmd);
                return false;
            }
        }
        return true;
    }

    private void render() {
        out.printf("%n[%s] World %d/%d: %s | Score: %d (Best: %d) | Stage: %s | Len: %d | Clock: %ds%n",
                engine.screen(), engine.worldIndex() + 1, engine.totalWorlds(), engine.worldName(),
                engine.scoreBoard().score(), engine.scoreBoard().bestScore(),
                engine.stage().name(), engine.snake().length(), engine.gameClockMs() / 1000L);

        if (engine.screen() == ScreenId.PLAYING || engine.screen() == ScreenId.PAUSED) {
            printBoard();
            printMissions(engine.currentMissions(), 0);
            if (engine.isWaitingForStart()) {
                out.println("Press w/a/s/d to start moving.");
            }
        } else if (engine.screen() == ScreenId.MENU) {
            out.println("Type 'c' or press Enter to start.");
        } else if (engine.screen() == ScreenId.WORLD_COMPLETE) {
            out.println("World Complete! Type 'c' for next world.");
        } else if (engine.screen() == ScreenId.GAME_OVER) {
            out.println("Game Over! Type 'r' to retry world or 'm' for menu.");
        } else if (engine.screen() == ScreenId.VICTORY) {
            out.printf("Victory! Campaign missions: %d/%d. Type 'm' for menu.%n",
                    engine.campaignMissions().completedCount(), engine.campaignMissions().totalCount());
        }
    }

    private void printBoard() {
        LevelLayout layout = engine.layout();
        char[][] grid = new char[layout.height()][layout.width()];
        for (int y = 0; y < layout.height(); y++) {
            for (int x = 0; x < layout.width(); x++) {
                grid[y][x] = '.';
            }
        }
        for (Obstacle obs : layout.obstacles()) {
            grid[obs.cell().y()][obs.cell().x()] = obs.type() == ObstacleType.ROCK ? '#' : 'X';
        }
        for (Apple a : engine.apples()) {
            char ch = switch (a.type()) {
                case RED -> 'R';
                case GOLDEN -> 'G';
                case ROTTEN -> 'x';
            };
            grid[a.cell().y()][a.cell().x()] = ch;
        }
        PowerUp p = engine.powerUp();
        if (p != null) {
            grid[p.cell().y()][p.cell().x()] = '*';
        }
        int idx = 0;
        for (Cell seg : engine.snake().body()) {
            grid[seg.y()][seg.x()] = (idx == 0) ? 'H' : 'o';
            idx++;
        }
        for (int y = 0; y < layout.height(); y++) {
            out.println(new String(grid[y]));
        }
    }

    private void printMissions(MissionComponent node, int depth) {
        String indent = "  ".repeat(depth);
        String mark = node.isComplete() ? "[x]" : "[ ]";
        out.printf("%s%s %s (%s)%n", indent, mark, node.title(), node.progressText());
        for (MissionComponent child : node.children()) {
            printMissions(child, depth + 1);
        }
    }
}
