package snake;

import snake.console.ConsoleGame;
import snake.engine.GameEngine;
import snake.engine.HighScoreStore;
import snake.factory.DesertFactory;
import snake.factory.GardenFactory;
import snake.factory.IceFactory;
import snake.factory.WorldFactory;
import snake.logging.GameLog;
import snake.ui.GameFrame;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;

/**
 * Application entry point. Wires world factories, logging, high-score store,
 * and launches either Swing UI or turn-by-turn console mode ({@code --console}).
 *
 * <p>Supported flags: {@code --console}, {@code --demo}.</p>
 */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) throws IOException {
        boolean demoMode = false;
        boolean consoleMode = false;
        for (String arg : args) {
            if ("--demo".equals(arg)) demoMode = true;
            if ("--console".equals(arg)) consoleMode = true;
        }

        List<WorldFactory> factories = List.of(
                new GardenFactory(),
                new DesertFactory(),
                new IceFactory()
        );
        HighScoreStore highScoreStore = new HighScoreStore(Path.of("highscore.txt"));
        GameLog log = new GameLog(Path.of("logs", "game.log"));
        GameEngine engine = new GameEngine(
                factories,
                new Random(),
                highScoreStore.load(),
                demoMode,
                highScoreStore::save,
                log::info
        );

        if (consoleMode) {
            try (log) {
                new ConsoleGame(engine).run();
            }
        } else {
            Runtime.getRuntime().addShutdownHook(new Thread(log::close));
            GameFrame.launch(engine);
        }
    }
}
