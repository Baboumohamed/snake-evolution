package snake;

import snake.engine.GameEngine;
import snake.factory.DesertFactory;
import snake.factory.GardenFactory;
import snake.factory.IceFactory;
import snake.factory.WorldFactory;
import snake.ui.GameFrame;

import java.util.List;
import java.util.Random;

/**
 * Application entry point. Wires the ordered world factories and delegates
 * Swing launch to {@link GameFrame#launch(GameEngine)} so no class outside
 * {@code snake.ui} imports Swing or AWT.
 */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        boolean demoMode = false;
        for (String arg : args) {
            if ("--demo".equals(arg)) {
                demoMode = true;
            }
        }

        List<WorldFactory> factories = List.of(
                new GardenFactory(),
                new DesertFactory(),
                new IceFactory()
        );
        GameEngine engine = new GameEngine(factories, new Random(), 0, demoMode);
        GameFrame.launch(engine);
    }
}
