package snake.state.game;

import snake.model.Direction;
import snake.model.InputCommand;

/**
 * State pattern — Concrete State for active gameplay.
 */
public final class PlayingState implements GameState {
    @Override
    public void onEnter(GameContext ctx) {
        // World state is already initialized before entering PlayingState.
    }

    @Override
    public void handle(GameContext ctx, InputCommand cmd) {
        switch (cmd) {
            case UP -> ctx.queueDirection(Direction.UP);
            case DOWN -> ctx.queueDirection(Direction.DOWN);
            case LEFT -> ctx.queueDirection(Direction.LEFT);
            case RIGHT -> ctx.queueDirection(Direction.RIGHT);
            case PAUSE_TOGGLE -> ctx.transitionTo(new PausedState());
            case DEMO_WORLD_1, DEMO_WORLD_2, DEMO_WORLD_3,
                    DEMO_STAGE_HATCHLING, DEMO_STAGE_VIPER,
                    DEMO_STAGE_PYTHON, DEMO_STAGE_DRAGON -> ctx.handleDemoCommand(cmd);
            default -> {
                // Commands not used in PlayingState are ignored.
            }
        }
    }

    @Override
    public void update(GameContext ctx) {
        ctx.tickSimulation();
    }

    @Override
    public ScreenId screen() {
        return ScreenId.PLAYING;
    }
}
