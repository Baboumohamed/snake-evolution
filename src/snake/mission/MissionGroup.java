package snake.mission;

import snake.model.GameEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Composite pattern — Composite node holding a list of {@link MissionComponent}
 * children (used for both individual worlds and the whole campaign).
 *
 * <p>Forwards events to every child, aggregates completion counts recursively,
 * and is never considered complete while empty.</p>
 */
public final class MissionGroup implements MissionComponent {
    private final String title;
    private final List<MissionComponent> children = new ArrayList<>();

    public MissionGroup(String title) {
        this.title = Objects.requireNonNull(title, "title");
    }

    public MissionGroup add(MissionComponent child) {
        children.add(Objects.requireNonNull(child, "child"));
        return this;
    }

    @Override
    public String title() {
        return title;
    }

    @Override
    public boolean isComplete() {
        if (children.isEmpty()) {
            return false;
        }
        for (MissionComponent child : children) {
            if (!child.isComplete()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int completedCount() {
        int sum = 0;
        for (MissionComponent child : children) {
            sum += child.completedCount();
        }
        return sum;
    }

    @Override
    public int totalCount() {
        int sum = 0;
        for (MissionComponent child : children) {
            sum += child.totalCount();
        }
        return sum;
    }

    @Override
    public void onEvent(GameEvent event) {
        for (MissionComponent child : children) {
            child.onEvent(event);
        }
    }

    @Override
    public List<MissionComponent> children() {
        return Collections.unmodifiableList(children);
    }

    @Override
    public String progressText() {
        return completedCount() + "/" + totalCount();
    }

    @Override
    public int drainPendingRewardPoints() {
        int reward = 0;
        for (MissionComponent child : children) {
            reward += child.drainPendingRewardPoints();
        }
        return reward;
    }
}
