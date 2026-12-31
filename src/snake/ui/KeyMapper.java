package snake.ui;

import snake.model.InputCommand;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import java.awt.event.ActionEvent;
import java.util.function.Consumer;

/**
 * Installs Swing key bindings ({@link InputMap}/{@link ActionMap}) so keyboard
 * input never depends on fragile {@code KeyListener} focus behavior.
 * Supports Arrows, WASD, ZQSD (AZERTY), and optional {@code --demo} shortcuts.
 */
public final class KeyMapper {
    private KeyMapper() {
    }

    public static void install(JComponent target, boolean demoMode, Consumer<InputCommand> handler) {
        InputMap im = target.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = target.getActionMap();

        bind(im, am, "UP", InputCommand.UP, handler);
        bind(im, am, "DOWN", InputCommand.DOWN, handler);
        bind(im, am, "LEFT", InputCommand.LEFT, handler);
        bind(im, am, "RIGHT", InputCommand.RIGHT, handler);

        // WASD and AZERTY ZQSD
        bind(im, am, "W", InputCommand.UP, handler);
        bind(im, am, "Z", InputCommand.UP, handler);
        bind(im, am, "S", InputCommand.DOWN, handler);
        bind(im, am, "A", InputCommand.LEFT, handler);
        bind(im, am, "Q", InputCommand.LEFT, handler);
        bind(im, am, "D", InputCommand.RIGHT, handler);

        bind(im, am, "ENTER", InputCommand.CONFIRM, handler);
        bind(im, am, "P", InputCommand.PAUSE_TOGGLE, handler);
        bind(im, am, "ESCAPE", InputCommand.PAUSE_TOGGLE, handler);
        bind(im, am, "R", InputCommand.RESTART, handler);
        bind(im, am, "M", InputCommand.MENU, handler);

        if (demoMode) {
            bind(im, am, "1", InputCommand.DEMO_WORLD_1, handler);
            bind(im, am, "2", InputCommand.DEMO_WORLD_2, handler);
            bind(im, am, "3", InputCommand.DEMO_WORLD_3, handler);
            bind(im, am, "F1", InputCommand.DEMO_STAGE_HATCHLING, handler);
            bind(im, am, "F2", InputCommand.DEMO_STAGE_VIPER, handler);
            bind(im, am, "F3", InputCommand.DEMO_STAGE_PYTHON, handler);
            bind(im, am, "F4", InputCommand.DEMO_STAGE_DRAGON, handler);
        }
    }

    private static void bind(InputMap im, ActionMap am, String key, InputCommand cmd, Consumer<InputCommand> handler) {
        String actionName = "cmd_" + key + "_" + cmd.name();
        im.put(KeyStroke.getKeyStroke(key), actionName);
        am.put(actionName, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handler.accept(cmd);
            }
        });
    }
}
