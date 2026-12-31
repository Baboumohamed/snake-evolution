package snake.mission;

/**
 * Temporary placeholder for Phase 4 so WorldFactory.createMissions() compiles.
 * Replaced by the full Composite pattern implementation in Phase 5.
 */
public final class MissionGroup {
    private final String title;

    public MissionGroup(String title) {
        this.title = title;
    }

    public String title() {
        return title;
    }
}
