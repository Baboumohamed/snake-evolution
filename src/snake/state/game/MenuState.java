package snake.state.game;

import snake.model.InputCommand;

/**
 * State pattern — Concrete State for the title menu screen.
 */
public final class MenuState implements GameState {
    @Override
    public void onEnter(GameContext ctx) {
        // Nothing to initialize on entering the menu.
    }

    @Override
    public void handle(GameContext ctx, InputCommand cmd) {
        if (cmd == InputCommand.CONFIRM) {
            ctx.startNewCampaign();
            ctx.transitionTo(new PlayingState());
        }
    }

    @Override
    public void update(GameContext ctx) {
        // Menu does not advance game time.
    }

    @Override
    public ScreenId screen() {
        return ScreenId.MENU;
    }
}
