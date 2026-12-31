package snake.mission;

import snake.model.GameEvent;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.ToIntFunction;

/**
 * Composite pattern — Leaf representing a single measurable mission goal.
 *
 * <p>Each leaf tracks progress toward a target using a rule function that maps
 * a {@link GameEvent} to an increment (or threshold value) and pays its
 * {@link #COMPLETION_REWARD} exactly once when completed.</p>
 */
public final class Mission implements MissionComponent {
    public static final int COMPLETION_REWARD = 50;

    private final String title;
    private final int target;
    private final ToIntFunction<GameEvent> eventRule;
    private final boolean cumulative;
    private final boolean displaySeconds;

    private int progress;
    private boolean complete;
    private boolean rewardPending;

    private Mission(
            String title,
            int target,
            ToIntFunction<GameEvent> eventRule,
            boolean cumulative,
            boolean displaySeconds) {
        this.title = Objects.requireNonNull(title, "title");
        if (target <= 0) {
            throw new IllegalArgumentException("Mission target must be positive");
        }
        this.target = target;
        this.eventRule = Objects.requireNonNull(eventRule, "eventRule");
        this.cumulative = cumulative;
        this.displaySeconds = displaySeconds;
    }

    /** Creates a cumulative counting mission (progress sums event increments). */
    public static Mission counter(String title, int target, ToIntFunction<GameEvent> eventRule) {
        return new Mission(title, target, eventRule, true, false);
    }

    /** Creates a threshold mission (completes once an event reports value >= target). */
    public static Mission threshold(String title, int target, ToIntFunction<GameEvent> eventRule) {
        return new Mission(title, target, eventRule, false, false);
    }

    /** Creates a survival-time mission measured in game-time milliseconds. */
    public static Mission durationSeconds(String title, int targetSeconds) {
        int targetMs = targetSeconds * 1_000;
        return new Mission(
                title,
                targetMs,
                event -> event instanceof GameEvent.TimeElapsed te ? (int) te.deltaMs() : 0,
                true,
                true);
    }

    public int progress() {
        return progress;
    }

    public int target() {
        return target;
    }

    @Override
    public String title() {
        return title;
    }

    @Override
    public boolean isComplete() {
        return complete;
    }

    @Override
    public int completedCount() {
        return complete ? 1 : 0;
    }

    @Override
    public int totalCount() {
        return 1;
    }

    @Override
    public void onEvent(GameEvent event) {
        if (complete || event == null) {
            return;
        }
        int value = eventRule.applyAsInt(event);
        if (value <= 0) {
            return;
        }
        if (cumulative) {
            progress = Math.min(target, progress + value);
        } else {
            progress = Math.max(progress, Math.min(target, value));
        }
        if (progress >= target) {
            complete = true;
            rewardPending = true;
        }
    }

    @Override
    public List<MissionComponent> children() {
        return Collections.emptyList();
    }

    @Override
    public String progressText() {
        if (displaySeconds) {
            return (progress / 1_000) + "/" + (target / 1_000) + "s";
        }
        return progress + "/" + target;
    }

    @Override
    public int drainPendingRewardPoints() {
        if (rewardPending) {
            rewardPending = false;
            return COMPLETION_REWARD;
        }
        return 0;
    }
}
