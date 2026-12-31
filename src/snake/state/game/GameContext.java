package snake.state.game;

import snake.model.Direction;
import snake.model.InputCommand;

/**
 * State pattern — Context interface exposed to concrete {@link GameState} objects.
 *
 * <p>The engine implements this interface so states decide when the simulation
 * runs and which transitions happen without depending on engine internals.</p>
 */
public interface GameContext {
    void transitionTo(GameState nextState);

    void startNewCampaign();

    void advanceToNextWorldOrVictory();

    void restartCurrentWorld();

    void queueDirection(Direction direction);

    void tickSimulation();

    void handleDemoCommand(InputCommand cmd);
}
