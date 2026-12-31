package snake.state.game;

import snake.model.InputCommand;

/**
 * State pattern — Concrete State for a paused game.
 * Leaving {@link #update(GameContext)} empty guarantees every game timer freezes.
 */
public final class PausedState implements GameState {
    @Override
    public void onEnter(GameContext ctx) {
        // Nothing changes when pausing; timers simply stop advancing.
    }

    @Override
    public void handle(GameContext ctx, InputCommand cmd) {
        if (cmd == InputCommand.PAUSE_TOGGLE) {
            ctx.transitionTo(new PlayingState());
        }
    }

    @Override
    public void update(GameContext ctx) {
        // Intentionally empty: pausing freezes all game timers.
    }

    @Override
    public ScreenId screen() {
        return ScreenId.PAUSED;
    }
}
