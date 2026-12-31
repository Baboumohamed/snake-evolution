package snake.mission;

import snake.model.GameEvent;

import java.util.List;

/**
 * Composite pattern — Component interface representing a single mission leaf,
 * a world's mission group, or the full campaign tree.
 *
 * <p>Client code and HUD renderers treat every node uniformly through this
 * interface, without using {@code instanceof} to distinguish leaves from groups.</p>
 */
public interface MissionComponent {
    String title();

    boolean isComplete();

    int completedCount();

    int totalCount();

    void onEvent(GameEvent event);

    /** Returns an unmodifiable list of child components (empty for a leaf). */
    List<MissionComponent> children();

    /** Returns a compact progress label suitable for HUD display (e.g. "3/8"). */
    String progressText();

    /**
     * Returns newly earned mission completion bonus points since the last call.
     * Each completed leaf pays its +50 reward exactly once.
     */
    int drainPendingRewardPoints();
}
