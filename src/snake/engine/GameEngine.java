package snake.engine;

import snake.decorator.ActiveEffects;
import snake.decorator.SnakeAbilities;
import snake.engine.CollisionResolver.Resolution;
import snake.engine.CollisionResolver.Result;
import snake.factory.WorldFactory;
import snake.mission.MissionGroup;
import snake.model.*;
import snake.state.game.*;
import snake.state.stage.*;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/**
 * Core game engine owning the simulation rules, 14-step tick loop, and
 * {@link GameContext} implementation for the State machine.
 */
public final class GameEngine implements GameContext {
    public static final long GOLDEN_SPAWN_MS = 10_000L;
    public static final long POWERUP_SPAWN_MS = 12_000L;
    public static final long ROTTEN_SPAWN_MS = 15_000L;
    public static final long GRACE_DURATION_MS = 1_000L;

    private final List<WorldFactory> factories;
    private final Random random;
    private final CollisionResolver collisionResolver = new CollisionResolver();
    private final Spawner spawner;
    private final ScoreBoard scoreBoard;
    private final ActiveEffects effects = new ActiveEffects();
    private final boolean demoMode;
    private final IntConsumer bestScoreSaver;
    private final Consumer<String> eventLogger;
    private final List<Apple> apples = new ArrayList<>();

    private GameState state;
    private int worldIndex;
    private WorldFactory currentFactory;
    private LevelLayout layout;
    private MissionGroup currentMissions;
    private MissionGroup campaignMissions = new MissionGroup("Campaign");
    private Theme theme;
    private final Snake snake = new Snake();
    private SnakeStage stage = new HatchlingStage();
    private SnakeStage checkpointStage = new HatchlingStage();
    private SnakeAbilities abilities;
    private int currentTickDelayMs;
    private PowerUp powerUp;
    private boolean waitingForStart = true;
    private long gameClockMs, goldenTimerMs, rottenTimerMs, powerUpTimerMs, graceRemainingMs;
    private int lastWorldCompletedCount, lastWorldTotalCount;

    public GameEngine(List<WorldFactory> factories, Random random, int initialBestScore, boolean demoMode) {
        this(factories, random, initialBestScore, demoMode, ignored -> {}, ignored -> {});
    }

    public GameEngine(List<WorldFactory> factories, Random random, int initialBestScore, boolean demoMode,
            IntConsumer bestScoreSaver, Consumer<String> eventLogger) {
        if (factories == null || factories.isEmpty()) throw new IllegalArgumentException("Need >= 1 WorldFactory");
        this.factories = List.copyOf(factories);
        this.random = Objects.requireNonNull(random, "random");
        this.spawner = new Spawner(random);
        this.scoreBoard = new ScoreBoard(initialBestScore);
        this.demoMode = demoMode;
        this.bestScoreSaver = bestScoreSaver;
        this.eventLogger = eventLogger;
        loadWorld(0, false);
        transitionTo(new MenuState());
    }

    public void handleCommand(InputCommand cmd) { state.handle(this, cmd); }
    public void update() { state.update(this); }

    @Override public void transitionTo(GameState nextState) {
        this.state = Objects.requireNonNull(nextState, "nextState");
        eventLogger.accept("State -> " + nextState.screen());
        nextState.onEnter(this);
    }
    @Override public void startNewCampaign() {
        scoreBoard.resetRun();
        stage = new HatchlingStage();
        campaignMissions = new MissionGroup("Campaign");
        loadWorld(0, true);
    }
    @Override public void advanceToNextWorldOrVictory() {
        if (worldIndex + 1 < factories.size()) {
            loadWorld(worldIndex + 1, true);
            transitionTo(new PlayingState());
        } else {
            saveBestIfNeeded();
            transitionTo(new VictoryState());
        }
    }
    @Override public void restartCurrentWorld() {
        scoreBoard.restoreCheckpoint();
        stage = checkpointStage;
        loadWorld(worldIndex, false);
    }
    @Override public void queueDirection(Direction direction) {
        if (waitingForStart) {
            if (!direction.isOpposite(snake.facing())) {
                waitingForStart = false;
                if (direction != snake.facing()) snake.queueDirection(direction);
            }
            return;
        }
        snake.queueDirection(direction);
    }
    @Override public void handleDemoCommand(InputCommand cmd) {
        if (!demoMode) return;
        switch (cmd) {
            case DEMO_WORLD_1 -> loadWorld(0, true);
            case DEMO_WORLD_2 -> loadWorld(Math.min(1, factories.size() - 1), true);
            case DEMO_WORLD_3 -> loadWorld(Math.min(2, factories.size() - 1), true);
            case DEMO_STAGE_HATCHLING -> setDemoStage(new HatchlingStage());
            case DEMO_STAGE_VIPER -> setDemoStage(new ViperStage());
            case DEMO_STAGE_PYTHON -> setDemoStage(new PythonStage());
            case DEMO_STAGE_DRAGON -> setDemoStage(new DragonStage());
            default -> {}
        }
    }

    private void setDemoStage(SnakeStage target) {
        this.stage = target;
        scoreBoard.setGrowthPoints(target.threshold());
        recomputeAbilities();
        publishEvents(List.of(new GameEvent.StageChanged(stage.name())));
        eventLogger.accept("Demo stage -> " + stage.name());
    }

    private void loadWorld(int index, boolean saveCheckpoint) {
        this.worldIndex = index;
        this.currentFactory = factories.get(index);
        this.layout = currentFactory.createLayout();
        this.theme = currentFactory.createTheme();
        this.currentMissions = currentFactory.createMissions();
        if (saveCheckpoint) { scoreBoard.saveCheckpoint(); checkpointStage = stage; }
        snake.reset();
        effects.clear();
        apples.clear();
        powerUp = null;
        waitingForStart = true;
        gameClockMs = goldenTimerMs = rottenTimerMs = powerUpTimerMs = graceRemainingMs = 0L;
        recomputeAbilities();
        spawnApple(AppleType.RED);
        publishEvents(List.of(new GameEvent.LengthChanged(snake.length()), new GameEvent.StageChanged(stage.name())));
        eventLogger.accept("Factory selected: " + currentFactory.worldName());
    }

    /** Exact 14-step tick order matching Section 5.5 of the specification. */
    @Override public void tickSimulation() {
        if (waitingForStart) return;
        List<GameEvent> events = new ArrayList<>();
        Direction moveDir = snake.consumeNextDirection();                                     // 1. Next queued direction
        Result hit = collisionResolver.resolve(snake, moveDir, layout,                        // 2-6. Next cell & checks
                stage.canWrap(), stage.canSmash(), abilities.canPassObstacles(), abilities.canPassSelf());
        Resolution res = hit.resolution();
        boolean cancelled = false;
        if (res.isFatal()) {                                                                  // 7. Shield/grace or Game Over
            if (abilities.hasShield()) {
                effects.consumeShield(); graceRemainingMs = GRACE_DURATION_MS; cancelled = true;
                eventLogger.accept("Shield absorbed " + res);
            } else if (graceRemainingMs > 0) {
                cancelled = true;
            } else {
                eventLogger.accept("Fatal collision: " + res);
                saveBestIfNeeded();
                transitionTo(new GameOverState());
                return;
            }
        }
        if (!cancelled) {                                                                     // 8. Move, smash, grow
            int beforeLen = snake.length();
            snake.moveTo(hit.nextHead(), moveDir);
            if (res == Resolution.SMASH_CRATE && layout.removeCrate(hit.nextHead())) {
                snake.shrink(2); events.add(new GameEvent.CrateSmashed());
                eventLogger.accept("Crate smashed at " + hit.nextHead());
            }
            snake.applyPendingGrowth();
            if (snake.length() != beforeLen) events.add(new GameEvent.LengthChanged(snake.length()));
            consumeItemsAt(snake.head(), events);                                             // 9. Consume items
        }
        long dt = currentTickDelayMs;                                                         // 10. Advance clock & expire
        gameClockMs += dt; goldenTimerMs += dt; rottenTimerMs += dt; powerUpTimerMs += dt;
        graceRemainingMs = Math.max(0, graceRemainingMs - dt);
        effects.advance(dt);
        apples.removeIf(a -> { a.advance(dt); return a.isExpired(); });
        if (powerUp != null) { powerUp.advance(dt); if (powerUp.isExpired()) powerUp = null; }
        events.add(new GameEvent.TimeElapsed(dt));
        publishEvents(events);                                                                // 11. Publish events
        SnakeStage nextStage = stage.next(scoreBoard.growthPoints());                         // 12. Check evolution
        if (nextStage != stage) {
            stage = nextStage; eventLogger.accept("Evolution -> " + stage.name());
            publishEvents(List.of(new GameEvent.StageChanged(stage.name())));
        }
        spawnDueItems();                                                                      // 13. Spawn due items
        if (currentMissions.isComplete()) {                                                   // 14. World Complete
            lastWorldCompletedCount = currentMissions.completedCount();
            lastWorldTotalCount = currentMissions.totalCount();
            campaignMissions.add(currentMissions);
            saveBestIfNeeded();
            transitionTo(new WorldCompleteState());
            return;
        }
        recomputeAbilities();
    }

    private void consumeItemsAt(Cell head, List<GameEvent> events) {
        Iterator<Apple> it = apples.iterator();
        while (it.hasNext()) {
            Apple a = it.next();
            if (!a.cell().equals(head)) continue;
            it.remove();
            AppleType t = a.type();
            scoreBoard.addPoints(abilities.pointsForApple(t.basePoints()));
            scoreBoard.addGrowthPoints(t.growthPoints());
            if (t.lengthDelta() > 0) snake.addPendingGrowth(t.lengthDelta());
            else { snake.shrink(-t.lengthDelta()); events.add(new GameEvent.LengthChanged(snake.length())); }
            events.add(new GameEvent.AppleEaten(t));
            saveBestIfNeeded();
            break;
        }
        if (powerUp != null && powerUp.cell().equals(head)) {
            PowerUpType t = powerUp.type(); powerUp = null; effects.activate(t);
            events.add(new GameEvent.PowerUpCollected(t));
            eventLogger.accept("Power-up collected: " + t.displayName());
        }
    }

    private void publishEvents(List<GameEvent> events) {
        for (GameEvent e : events) currentMissions.onEvent(e);
        int reward = currentMissions.drainPendingRewardPoints();
        if (reward > 0) { scoreBoard.addPoints(reward); saveBestIfNeeded(); eventLogger.accept("Mission reward +" + reward); }
    }

    private void spawnDueItems() {
        if (apples.stream().noneMatch(a -> a.type() == AppleType.RED)) spawnApple(AppleType.RED);
        if (goldenTimerMs >= GOLDEN_SPAWN_MS) { goldenTimerMs -= GOLDEN_SPAWN_MS;
            if (apples.stream().noneMatch(a -> a.type() == AppleType.GOLDEN)) spawnApple(AppleType.GOLDEN); }
        if (rottenTimerMs >= ROTTEN_SPAWN_MS) { rottenTimerMs -= ROTTEN_SPAWN_MS;
            if (apples.stream().noneMatch(a -> a.type() == AppleType.ROTTEN)) spawnApple(AppleType.ROTTEN); }
        if (powerUpTimerMs >= POWERUP_SPAWN_MS) { powerUpTimerMs -= POWERUP_SPAWN_MS;
            if (powerUp == null) spawner.findFreeCell(layout, snake, apples, null).ifPresent(c -> {
                PowerUpType[] types = PowerUpType.values();
                powerUp = currentFactory.createPowerUp(types[random.nextInt(types.length)], c); }); }
    }

    private void spawnApple(AppleType type) {
        spawner.findFreeCell(layout, snake, apples, powerUp)
                .ifPresent(c -> apples.add(currentFactory.createApple(type, c)));
    }
    private void recomputeAbilities() {
        abilities = effects.buildChain(currentFactory.baseTickMs(), stage);
        currentTickDelayMs = abilities.tickDelayMs();
    }
    private void saveBestIfNeeded() { if (!demoMode) bestScoreSaver.accept(scoreBoard.bestScore()); }

    public ScreenId screen() { return state.screen(); }
    public String worldName() { return currentFactory.worldName(); }
    public int worldIndex() { return worldIndex; }
    public int totalWorlds() { return factories.size(); }
    public LevelLayout layout() { return layout; }
    public Theme theme() { return theme; }
    public Snake snake() { return snake; }
    public SnakeStage stage() { return stage; }
    public SnakeAbilities abilities() { return abilities; }
    public ActiveEffects activeEffects() { return effects; }
    public ScoreBoard scoreBoard() { return scoreBoard; }
    public MissionGroup currentMissions() { return currentMissions; }
    public MissionGroup campaignMissions() { return campaignMissions; }
    public List<Apple> apples() { return Collections.unmodifiableList(apples); }
    public PowerUp powerUp() { return powerUp; }
    public int tickDelayMs() { return currentTickDelayMs; }
    public long gameClockMs() { return gameClockMs; }
    public long graceRemainingMs() { return graceRemainingMs; }
    public boolean isWaitingForStart() { return waitingForStart; }
    public boolean isDemoMode() { return demoMode; }
    public int lastWorldCompletedCount() { return lastWorldCompletedCount; }
    public int lastWorldTotalCount() { return lastWorldTotalCount; }
    public void placeAppleForTest(Apple apple) { apples.add(apple); }
    public void placePowerUpForTest(PowerUp p) { powerUp = p; }
    public void clearApplesForTest() { apples.clear(); }
}
