package snake.state.game;

import snake.model.InputCommand;

/**
 * State pattern — Concrete State shown after a fatal collision.
 */
public final class GameOverState implements GameState {
    @Override
    public void onEnter(GameContext ctx) {
        // Game-over details are read directly from the engine.
    }

    @Override
    public void handle(GameContext ctx, InputCommand cmd) {
        if (cmd == InputCommand.RESTART) {
            ctx.restartCurrentWorld();
            ctx.transitionTo(new PlayingState());
        } else if (cmd == InputCommand.MENU) {
            ctx.transitionTo(new MenuState());
        }
    }

    @Override
    public void update(GameContext ctx) {
        // Game Over does not advance game time.
    }

    @Override
    public ScreenId screen() {
        return ScreenId.GAME_OVER;
    }
}
