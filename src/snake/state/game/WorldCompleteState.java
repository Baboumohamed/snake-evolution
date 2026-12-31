package snake.state.game;

import snake.model.InputCommand;

/**
 * State pattern — Concrete State shown when all missions of a world are complete.
 */
public final class WorldCompleteState implements GameState {
    @Override
    public void onEnter(GameContext ctx) {
        // Summary is read directly from the engine.
    }

    @Override
    public void handle(GameContext ctx, InputCommand cmd) {
        if (cmd == InputCommand.CONFIRM) {
            ctx.advanceToNextWorldOrVictory();
        }
    }

    @Override
    public void update(GameContext ctx) {
        // World Complete does not advance game time.
    }

    @Override
    public ScreenId screen() {
        return ScreenId.WORLD_COMPLETE;
    }
}
