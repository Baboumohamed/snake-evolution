package snake.state.game;

import snake.model.InputCommand;

/**
 * State pattern — State interface for game flow screens.
 *
 * <p>Problem: Menu, Playing, Paused, World Complete, Game Over, and Victory
 * react differently to input and ticks. Centralizing them behind this interface
 * avoids scattered switch statements on boolean flags.</p>
 */
public interface GameState {
    void onEnter(GameContext ctx);

    void handle(GameContext ctx, InputCommand cmd);

    void update(GameContext ctx);

    ScreenId screen();
}
