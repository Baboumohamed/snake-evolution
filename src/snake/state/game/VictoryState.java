package snake.state.game;

import snake.model.InputCommand;

/**
 * State pattern — Concrete State shown after completing all three worlds.
 */
public final class VictoryState implements GameState {
    @Override
    public void onEnter(GameContext ctx) {
        // Campaign summary is read directly from the engine.
    }

    @Override
    public void handle(GameContext ctx, InputCommand cmd) {
        if (cmd == InputCommand.MENU) {
            ctx.transitionTo(new MenuState());
        }
    }

    @Override
    public void update(GameContext ctx) {
        // Victory does not advance game time.
    }

    @Override
    public ScreenId screen() {
        return ScreenId.VICTORY;
    }
}
