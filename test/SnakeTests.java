import snake.decorator.ActiveEffects;
import snake.decorator.BaseAbilities;
import snake.decorator.GhostDecorator;
import snake.decorator.ScoreDoublerDecorator;
import snake.decorator.ShieldDecorator;
import snake.decorator.SlowDecorator;
import snake.decorator.SnakeAbilities;
import snake.decorator.SpeedDecorator;
import snake.engine.CollisionResolver;
import snake.engine.CollisionResolver.Resolution;
import snake.engine.CollisionResolver.Result;
import snake.engine.GameEngine;
import snake.engine.HighScoreStore;
import snake.engine.ScoreBoard;
import snake.engine.Spawner;
import snake.factory.DesertFactory;
import snake.factory.GardenFactory;
import snake.factory.IceFactory;
import snake.factory.WorldFactory;
import snake.mission.MissionComponent;
import snake.mission.MissionGroup;
import snake.model.Apple;
import snake.model.AppleType;
import snake.model.Cell;
import snake.model.Direction;
import snake.model.GameEvent;
import snake.model.InputCommand;
import snake.model.LevelLayout;
import snake.model.Obstacle;
import snake.model.ObstacleType;
import snake.model.PowerUp;
import snake.model.PowerUpType;
import snake.model.Snake;
import snake.logging.GameLog;
import snake.state.game.GameContext;
import snake.state.game.GameOverState;
import snake.state.game.GameState;
import snake.state.game.MenuState;
import snake.state.game.PausedState;
import snake.state.game.PlayingState;
import snake.state.game.ScreenId;
import snake.state.game.VictoryState;
import snake.state.game.WorldCompleteState;
import snake.state.stage.DragonStage;
import snake.state.stage.HatchlingStage;
import snake.state.stage.PythonStage;
import snake.state.stage.SnakeStage;
import snake.state.stage.ViperStage;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

/**
 * Dependency-free test runner for Snake Evolution.
 * Exits with code 0 when all tests pass, or 1 on any failure.
 */
public final class SnakeTests {
    private int passed;
    private int failed;

    public static void main(String[] args) {
        SnakeTests runner = new SnakeTests();
        runner.runAll();
        System.out.println();
        System.out.printf("Results: %d passed, %d failed%n", runner.passed, runner.failed);
        if (runner.failed > 0) {
            System.exit(1);
        }
    }

    private void runAll() {
        test("reversalRejectedDirectly", this::reversalRejectedDirectly);
        test("twoTurnQueuePreventsSelfReversal", this::twoTurnQueuePreventsSelfReversal);
        test("duplicateDirectionIgnored", this::duplicateDirectionIgnored);
        test("growthOneSegmentPerTick", this::growthOneSegmentPerTick);
        test("tailCellRuleWhenNotGrowing", this::tailCellRuleWhenNotGrowing);
        test("tailCellRuleWhenGrowing", this::tailCellRuleWhenGrowing);
        test("selfCollisionHitsBody", this::selfCollisionHitsBody);
        test("rottenAppleLimits", this::rottenAppleLimits);
        test("crateSmashAtLength4IsFatal", this::crateSmashAtLength4IsFatal);
        test("crateSmashAtLength5Succeeds", this::crateSmashAtLength5Succeeds);
        test("borderWrapOnlyWhenAllowed", this::borderWrapOnlyWhenAllowed);
        test("ghostPassesRockCrateAndBodyButNotBorder", this::ghostPassesRockCrateAndBodyButNotBorder);
        test("spawnerRespectsOccupiedAndHeadRadius", this::spawnerRespectsOccupiedAndHeadRadius);
        test("cancelledMoveDiscardsTurnAndPreservesFacing", this::cancelledMoveDiscardsTurnAndPreservesFacing);
        test("gameStateTransitions", this::gameStateTransitions);
        test("gameStateIgnoredCommands", this::gameStateIgnoredCommands);
        test("pausedFreezesTimers", this::pausedFreezesTimers);
        test("stageThresholdsAndProperties", this::stageThresholdsAndProperties);
        test("stageSkipHatchlingToPythonAndDragon", this::stageSkipHatchlingToPythonAndDragon);
        test("gardenFactoryMatchesSpec", this::gardenFactoryMatchesSpec);
        test("desertFactoryMatchesSpec", this::desertFactoryMatchesSpec);
        test("iceFactoryMatchesSpec", this::iceFactoryMatchesSpec);
        test("missionListsAndTargetsPerWorld", this::missionListsAndTargetsPerWorld);
        test("goldenCountsForEatApplesRottenDoesNot", this::goldenCountsForEatApplesRottenDoesNot);
        test("survive60sUsesGameTimeOnly", this::survive60sUsesGameTimeOnly);
        test("missionRewardPaidExactlyOnce", this::missionRewardPaidExactlyOnce);
        test("alreadySatisfiedDragonMissionCompletesOnStart", this::alreadySatisfiedDragonMissionCompletesOnStart);
        test("emptyMissionGroupNeverComplete", this::emptyMissionGroupNeverComplete);
        test("worldRestartResetsMissionsAndScorePreventsFarming", this::worldRestartResetsMissionsAndScorePreventsFarming);
        test("eachDecoratorMatchesSpec", this::eachDecoratorMatchesSpec);
        test("effectsRefreshWithoutStackingAndExpire", this::effectsRefreshWithoutStackingAndExpire);
        test("decoratorPickupOrderIndependent", this::decoratorPickupOrderIndependent);
        test("enginePauseFreezesClockEffectsAndItems", this::enginePauseFreezesClockEffectsAndItems);
        test("engineStateTransitionsAndWorldComplete", this::engineStateTransitionsAndWorldComplete);
        test("engineRestartResetsMissionsAndRestoresScore", this::engineRestartResetsMissionsAndRestoresScore);
        test("engineShieldGracePeriodAndReversal", this::engineShieldGracePeriodAndReversal);
        test("highScoreStoreHandlesMissingCorruptAndValid", this::highScoreStoreHandlesMissingCorruptAndValid);
        test("demoModeNeverSavesBestScore", this::demoModeNeverSavesBestScore);
        test("fullNormalRulesCampaignReachesVictory", this::fullNormalRulesCampaignReachesVictory);
        test("hundredSeededGamesSimulation", this::hundredSeededGamesSimulation);
        test("seededRunsPerWorldAndDragonInvariants", this::seededRunsPerWorldAndDragonInvariants);
        test("gameLogRecordsEvolutionEffectMissionAndCollision", this::gameLogRecordsEvolutionEffectMissionAndCollision);
    }

    private void test(String name, Runnable body) {
        try {
            body.run();
            passed++;
            System.out.println("[PASS] " + name);
        } catch (Throwable t) {
            failed++;
            System.out.println("[FAIL] " + name + " -> " + t.getMessage());
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertFalse(boolean condition, String message) {
        if (condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (!java.util.Objects.equals(expected, actual)) {
            throw new AssertionError(message + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

    private void reversalRejectedDirectly() {
        Snake snake = new Snake();
        assertFalse(snake.queueDirection(Direction.LEFT), "LEFT should be rejected while facing RIGHT");
        assertEquals(0, snake.queuedTurnCount(), "Queue should stay empty");
    }

    private void twoTurnQueuePreventsSelfReversal() {
        Snake snake = new Snake();
        assertTrue(snake.queueDirection(Direction.UP), "First turn UP should be accepted");
        assertTrue(snake.queueDirection(Direction.LEFT), "Second turn LEFT (perpendicular to UP) should be accepted");
        assertFalse(snake.queueDirection(Direction.DOWN), "Third turn should exceed max queue size 2");
        assertEquals(Direction.UP, snake.consumeNextDirection(), "First consumed turn should be UP");
        assertEquals(Direction.LEFT, snake.consumeNextDirection(), "Second consumed turn should be LEFT");
        assertEquals(Direction.RIGHT, snake.consumeNextDirection(), "Empty queue falls back to facing RIGHT");
    }

    private void duplicateDirectionIgnored() {
        Snake snake = new Snake();
        assertFalse(snake.queueDirection(Direction.RIGHT), "Duplicate facing direction should be ignored");
        assertTrue(snake.queueDirection(Direction.UP), "UP should be accepted");
        assertFalse(snake.queueDirection(Direction.UP), "Duplicate queued direction should be ignored");
    }

    private void growthOneSegmentPerTick() {
        Snake snake = new Snake();
        snake.addPendingGrowth(2);
        assertEquals(3, snake.length(), "Length starts at 3");

        snake.moveTo(snake.head().offset(Direction.RIGHT), Direction.RIGHT);
        snake.applyPendingGrowth();
        assertEquals(4, snake.length(), "Length grows to 4 after first tick");
        assertEquals(1, snake.pendingGrowth(), "1 pending growth should remain");

        snake.moveTo(snake.head().offset(Direction.RIGHT), Direction.RIGHT);
        snake.applyPendingGrowth();
        assertEquals(5, snake.length(), "Length grows to 5 after second tick");
        assertEquals(0, snake.pendingGrowth(), "No pending growth should remain");
    }

    private void tailCellRuleWhenNotGrowing() {
        Snake snake = makeLoopSnake();
        Cell tail = snake.tail();
        assertEquals(tail, snake.head().offset(Direction.UP), "Head faces the tail cell (UP)");
        assertFalse(snake.wouldHitBody(tail), "Entering vacated tail without growth should be legal");
    }

    private void tailCellRuleWhenGrowing() {
        Snake snake = makeLoopSnake();
        snake.addPendingGrowth(1);
        Cell tail = snake.tail();
        assertTrue(snake.wouldHitBody(tail), "Entering tail while growing should collide");
    }

    private void selfCollisionHitsBody() {
        Snake snake = makeLoopSnake();
        CollisionResolver resolver = new CollisionResolver();
        LevelLayout layout = new LevelLayout(30, 20, 8000, List.of());
        // Moving RIGHT from (5,11) enters (6,11), which is occupied by the body (not the tail).
        Result result = resolver.resolve(snake, Direction.RIGHT, layout, false, false, false, false);
        assertEquals(Resolution.FATAL_SELF, result.resolution(), "Hitting body segment must be FATAL_SELF");
    }

    private void rottenAppleLimits() {
        ScoreBoard board = new ScoreBoard(0);
        board.addPoints(5);
        board.addPoints(AppleType.ROTTEN.basePoints());
        assertEquals(0, board.score(), "Score must never drop below 0");

        Snake snake = new Snake();
        assertEquals(0, snake.shrink(2), "Snake at length 3 cannot shrink");
        assertEquals(3, snake.length(), "Length must never drop below 3");

        snake.addPendingGrowth(1);
        snake.moveTo(snake.head().offset(Direction.RIGHT), Direction.RIGHT);
        snake.applyPendingGrowth();
        assertEquals(4, snake.length(), "Snake grew to 4");
        assertEquals(1, snake.shrink(2), "Snake at length 4 shrinks by only 1");
        assertEquals(3, snake.length(), "Length clamps at 3");
    }

    private void crateSmashAtLength4IsFatal() {
        Snake snake = growSnakeRight(1); // length 4, head at (6,10)
        Cell crateCell = snake.head().offset(Direction.RIGHT);
        LevelLayout layout = new LevelLayout(30, 20, 8000, List.of(new Obstacle(ObstacleType.CRATE, crateCell)));
        CollisionResolver resolver = new CollisionResolver();

        Result result = resolver.resolve(snake, Direction.RIGHT, layout, false, true, false, false);
        assertEquals(Resolution.FATAL_CRATE, result.resolution(), "Crate at length 4 must be fatal even with canSmash");
    }

    private void crateSmashAtLength5Succeeds() {
        Snake snake = growSnakeRight(2); // length 5, head at (7,10)
        Cell crateCell = snake.head().offset(Direction.RIGHT);
        LevelLayout layout = new LevelLayout(30, 20, 8000, List.of(new Obstacle(ObstacleType.CRATE, crateCell)));
        CollisionResolver resolver = new CollisionResolver();

        Result result = resolver.resolve(snake, Direction.RIGHT, layout, false, true, false, false);
        assertEquals(Resolution.SMASH_CRATE, result.resolution(), "Crate at length 5 with canSmash should smash");
    }

    private void borderWrapOnlyWhenAllowed() {
        Snake snake = new Snake();
        // Move to x = 29 (right edge)
        while (snake.head().x() < 29) {
            snake.moveTo(snake.head().offset(Direction.RIGHT), Direction.RIGHT);
        }
        LevelLayout layout = new LevelLayout(30, 20, 8000, List.of());
        CollisionResolver resolver = new CollisionResolver();

        Result fatal = resolver.resolve(snake, Direction.RIGHT, layout, false, false, false, false);
        assertEquals(Resolution.FATAL_BORDER, fatal.resolution(), "Border should be fatal when wrap is disabled");

        Result wrapped = resolver.resolve(snake, Direction.RIGHT, layout, true, false, false, false);
        assertEquals(Resolution.CLEAR, wrapped.resolution(), "Border should wrap when enabled");
        assertEquals(new Cell(0, 10), wrapped.nextHead(), "Wrapped head should land at x=0");
    }

    private void ghostPassesRockCrateAndBodyButNotBorder() {
        Snake snake = new Snake();
        Cell ahead = snake.head().offset(Direction.RIGHT);
        CollisionResolver resolver = new CollisionResolver();

        LevelLayout rockLayout = new LevelLayout(30, 20, 8000, List.of(new Obstacle(ObstacleType.ROCK, ahead)));
        assertEquals(Resolution.CLEAR,
                resolver.resolve(snake, Direction.RIGHT, rockLayout, false, false, true, true).resolution(),
                "Ghost passes rocks");

        LevelLayout crateLayout = new LevelLayout(30, 20, 8000, List.of(new Obstacle(ObstacleType.CRATE, ahead)));
        assertEquals(Resolution.CLEAR,
                resolver.resolve(snake, Direction.RIGHT, crateLayout, false, false, true, true).resolution(),
                "Ghost passes crates without smashing");

        Snake loop = makeLoopSnake();
        LevelLayout empty = new LevelLayout(30, 20, 8000, List.of());
        assertEquals(Resolution.CLEAR,
                resolver.resolve(loop, Direction.RIGHT, empty, false, false, true, true).resolution(),
                "Ghost passes own body");

        while (snake.head().x() < 29) {
            snake.moveTo(snake.head().offset(Direction.RIGHT), Direction.RIGHT);
        }
        assertEquals(Resolution.FATAL_BORDER,
                resolver.resolve(snake, Direction.RIGHT, empty, false, false, true, true).resolution(),
                "Ghost does NOT pass the board border");
    }

    private void spawnerRespectsOccupiedAndHeadRadius() {
        Spawner spawner = new Spawner(new Random(42L));
        Snake snake = new Snake();
        List<Obstacle> obstacles = List.of(new Obstacle(ObstacleType.ROCK, new Cell(10, 10)));
        LevelLayout layout = new LevelLayout(10, 10, 8000, obstacles);
        List<Apple> apples = List.of(new Apple(AppleType.RED, new Cell(0, 0)));
        PowerUp powerUp = new PowerUp(PowerUpType.SPEED, new Cell(9, 9));

        Optional<Cell> chosen = spawner.findFreeCell(layout, snake, apples, powerUp);
        assertTrue(chosen.isPresent(), "A free cell should be found");
        Cell cell = chosen.get();
        assertTrue(cell.manhattanDistance(snake.head()) > Spawner.MIN_HEAD_DISTANCE,
                "Spawned cell must be > 3 Manhattan cells from head");
        assertFalse(snake.occupies(cell), "Spawned cell cannot overlap snake");
        assertFalse(layout.hasObstacle(cell), "Spawned cell cannot overlap obstacle");
        assertFalse(cell.equals(apples.get(0).cell()), "Spawned cell cannot overlap apple");
        assertFalse(cell.equals(powerUp.cell()), "Spawned cell cannot overlap power-up");

        // Tiny 3x3 board fully within head distance 3 -> must skip spawn
        LevelLayout tiny = new LevelLayout(3, 3, 8000, List.of());
        Snake centerSnake = new Snake();
        centerSnake.moveTo(new Cell(1, 1), Direction.RIGHT);
        Optional<Cell> none = spawner.findFreeCell(tiny, centerSnake, List.of(), null);
        assertFalse(none.isPresent(), "Spawner must return empty when no cell qualifies");
    }

    private void cancelledMoveDiscardsTurnAndPreservesFacing() {
        Snake snake = new Snake(); // head (5,10), neck (4,10), tail (3,10), facing RIGHT
        // Player queues UP toward a fatal obstacle/border
        assertTrue(snake.queueDirection(Direction.UP), "UP turn accepted");
        Direction proposed = snake.consumeNextDirection();
        assertEquals(Direction.UP, proposed, "Proposed move is UP");

        // Move is cancelled by Shield/grace -> do NOT call snake.moveTo(...)
        assertEquals(Direction.RIGHT, snake.facing(), "Cancelled turn must NOT change facing direction");
        assertEquals(new Cell(5, 10), snake.head(), "Head must stay in place on cancelled move");
        assertEquals(0, snake.queuedTurnCount(), "Cancelled turn must be discarded from queue");

        // Player now tries to reverse directly into the neck (LEFT)
        assertFalse(snake.queueDirection(Direction.LEFT),
                "After cancelled turn, reversing into the neck (LEFT) must still be rejected");
    }

    private void gameStateTransitions() {
        StubContext ctx = new StubContext(new MenuState(), 3);
        assertEquals(ScreenId.MENU, ctx.state.screen(), "Starts in MENU");

        ctx.handle(InputCommand.CONFIRM);
        assertEquals(ScreenId.PLAYING, ctx.state.screen(), "Menu -> Playing on CONFIRM");
        assertEquals(1, ctx.campaignStarts, "Campaign started once");

        ctx.handle(InputCommand.PAUSE_TOGGLE);
        assertEquals(ScreenId.PAUSED, ctx.state.screen(), "Playing -> Paused on PAUSE_TOGGLE");

        ctx.handle(InputCommand.PAUSE_TOGGLE);
        assertEquals(ScreenId.PLAYING, ctx.state.screen(), "Paused -> Playing on PAUSE_TOGGLE");

        ctx.transitionTo(new WorldCompleteState());
        ctx.handle(InputCommand.CONFIRM);
        assertEquals(ScreenId.PLAYING, ctx.state.screen(), "WorldComplete -> Playing for world 2");
        assertEquals(1, ctx.worldIndex, "Advanced to world index 1");

        ctx.transitionTo(new WorldCompleteState());
        ctx.handle(InputCommand.CONFIRM);
        assertEquals(ScreenId.PLAYING, ctx.state.screen(), "WorldComplete -> Playing for world 3");
        assertEquals(2, ctx.worldIndex, "Advanced to world index 2");

        ctx.transitionTo(new WorldCompleteState());
        ctx.handle(InputCommand.CONFIRM);
        assertEquals(ScreenId.VICTORY, ctx.state.screen(), "WorldComplete -> Victory after world 3");

        ctx.handle(InputCommand.MENU);
        assertEquals(ScreenId.MENU, ctx.state.screen(), "Victory -> Menu on MENU");

        ctx.transitionTo(new GameOverState());
        ctx.handle(InputCommand.RESTART);
        assertEquals(ScreenId.PLAYING, ctx.state.screen(), "GameOver -> Playing on RESTART");
        assertEquals(1, ctx.worldRestarts, "Restarted current world");

        ctx.transitionTo(new GameOverState());
        ctx.handle(InputCommand.MENU);
        assertEquals(ScreenId.MENU, ctx.state.screen(), "GameOver -> Menu on MENU");
    }

    private void gameStateIgnoredCommands() {
        StubContext menu = new StubContext(new MenuState(), 3);
        for (InputCommand cmd : List.of(InputCommand.UP, InputCommand.PAUSE_TOGGLE, InputCommand.RESTART, InputCommand.MENU)) {
            menu.handle(cmd);
            assertEquals(ScreenId.MENU, menu.state.screen(), "Menu ignores " + cmd);
        }

        StubContext playing = new StubContext(new PlayingState(), 3);
        for (InputCommand cmd : List.of(InputCommand.CONFIRM, InputCommand.RESTART, InputCommand.MENU)) {
            playing.handle(cmd);
            assertEquals(ScreenId.PLAYING, playing.state.screen(), "Playing ignores " + cmd);
        }

        StubContext paused = new StubContext(new PausedState(), 3);
        for (InputCommand cmd : List.of(InputCommand.UP, InputCommand.CONFIRM, InputCommand.RESTART, InputCommand.MENU)) {
            paused.handle(cmd);
            assertEquals(ScreenId.PAUSED, paused.state.screen(), "Paused ignores " + cmd);
        }

        StubContext wc = new StubContext(new WorldCompleteState(), 3);
        for (InputCommand cmd : List.of(InputCommand.UP, InputCommand.PAUSE_TOGGLE, InputCommand.RESTART, InputCommand.MENU)) {
            wc.handle(cmd);
            assertEquals(ScreenId.WORLD_COMPLETE, wc.state.screen(), "WorldComplete ignores " + cmd);
        }

        StubContext over = new StubContext(new GameOverState(), 3);
        for (InputCommand cmd : List.of(InputCommand.UP, InputCommand.CONFIRM, InputCommand.PAUSE_TOGGLE)) {
            over.handle(cmd);
            assertEquals(ScreenId.GAME_OVER, over.state.screen(), "GameOver ignores " + cmd);
        }

        StubContext victory = new StubContext(new VictoryState(), 3);
        for (InputCommand cmd : List.of(InputCommand.UP, InputCommand.CONFIRM, InputCommand.PAUSE_TOGGLE, InputCommand.RESTART)) {
            victory.handle(cmd);
            assertEquals(ScreenId.VICTORY, victory.state.screen(), "Victory ignores " + cmd);
        }
    }

    private void pausedFreezesTimers() {
        StubContext ctx = new StubContext(new PlayingState(), 3);
        ctx.update();
        assertEquals(1, ctx.ticks, "Playing advances timer by 1 tick");

        ctx.handle(InputCommand.PAUSE_TOGGLE);
        assertEquals(ScreenId.PAUSED, ctx.state.screen(), "Game is paused");
        ctx.update();
        ctx.update();
        ctx.update();
        assertEquals(1, ctx.ticks, "Paused updates must NOT advance simulation or timers");

        ctx.handle(InputCommand.PAUSE_TOGGLE);
        ctx.update();
        assertEquals(2, ctx.ticks, "Resuming allows timers to advance again");
    }

    private void stageThresholdsAndProperties() {
        SnakeStage h = new HatchlingStage();
        assertEquals("Hatchling", h.next(0).name(), "0 -> Hatchling");
        assertEquals("Hatchling", h.next(5).name(), "5 -> Hatchling");
        assertEquals(100, h.pointPercent(), "Hatchling multiplier 100%");
        assertFalse(h.canSmash(), "Hatchling cannot smash");
        assertFalse(h.canWrap(), "Hatchling cannot wrap");

        SnakeStage v = h.next(6);
        assertEquals("Viper", v.name(), "6 -> Viper");
        assertEquals("Viper", v.next(17).name(), "17 -> Viper");
        assertEquals(150, v.pointPercent(), "Viper multiplier 150%");
        assertFalse(v.canSmash(), "Viper cannot smash");
        assertFalse(v.canWrap(), "Viper cannot wrap");

        SnakeStage p = v.next(18);
        assertEquals("Python", p.name(), "18 -> Python");
        assertEquals("Python", p.next(34).name(), "34 -> Python");
        assertEquals(150, p.pointPercent(), "Python multiplier 150%");
        assertTrue(p.canSmash(), "Python can smash");
        assertFalse(p.canWrap(), "Python cannot wrap");

        SnakeStage d = p.next(35);
        assertEquals("Dragon", d.name(), "35 -> Dragon");
        assertEquals("Dragon", d.next(100).name(), "100 -> Dragon");
        assertEquals(200, d.pointPercent(), "Dragon multiplier 200%");
        assertTrue(d.canSmash(), "Dragon can smash");
        assertTrue(d.canWrap(), "Dragon can wrap");
    }

    private void stageSkipHatchlingToPythonAndDragon() {
        SnakeStage fromHatchlingToPython = new HatchlingStage().next(18);
        assertTrue(fromHatchlingToPython instanceof PythonStage, "Hatchling must skip directly to Python at 18");

        SnakeStage fromHatchlingToDragon = new HatchlingStage().next(35);
        assertTrue(fromHatchlingToDragon instanceof DragonStage, "Hatchling must skip directly to Dragon at 35");

        SnakeStage fromViperToDragon = new ViperStage().next(40);
        assertTrue(fromViperToDragon instanceof DragonStage, "Viper must skip directly to Dragon at 40");
    }

    private void gardenFactoryMatchesSpec() {
        Set<Obstacle> expected = Set.of(
                new Obstacle(ObstacleType.CRATE, new Cell(12, 5)),
                new Obstacle(ObstacleType.CRATE, new Cell(18, 5)),
                new Obstacle(ObstacleType.CRATE, new Cell(12, 14)),
                new Obstacle(ObstacleType.CRATE, new Cell(18, 14))
        );
        assertFactoryMatches(new GardenFactory(), "Garden", 160, 8_000L, expected);
    }

    private void desertFactoryMatchesSpec() {
        Set<Obstacle> expected = new HashSet<>();
        for (int x = 6; x <= 23; x++) {
            expected.add(new Obstacle(ObstacleType.ROCK, new Cell(x, 6)));
            expected.add(new Obstacle(ObstacleType.ROCK, new Cell(x, 13)));
        }
        expected.add(new Obstacle(ObstacleType.CRATE, new Cell(12, 9)));
        expected.add(new Obstacle(ObstacleType.CRATE, new Cell(20, 11)));
        expected.add(new Obstacle(ObstacleType.CRATE, new Cell(3, 3)));
        expected.add(new Obstacle(ObstacleType.CRATE, new Cell(26, 16)));
        assertFactoryMatches(new DesertFactory(), "Desert", 140, 6_000L, expected);
    }

    private void iceFactoryMatchesSpec() {
        Set<Obstacle> expected = new HashSet<>();
        for (int[] corner : new int[][]{{7, 4}, {20, 4}, {7, 14}, {20, 14}}) {
            expected.add(new Obstacle(ObstacleType.ROCK, new Cell(corner[0], corner[1])));
            expected.add(new Obstacle(ObstacleType.ROCK, new Cell(corner[0] + 1, corner[1])));
            expected.add(new Obstacle(ObstacleType.ROCK, new Cell(corner[0], corner[1] + 1)));
            expected.add(new Obstacle(ObstacleType.ROCK, new Cell(corner[0] + 1, corner[1] + 1)));
        }
        for (int y = 2; y <= 7; y++) {
            expected.add(new Obstacle(ObstacleType.ROCK, new Cell(15, y)));
        }
        for (int y = 12; y <= 17; y++) {
            expected.add(new Obstacle(ObstacleType.ROCK, new Cell(15, y)));
        }
        expected.add(new Obstacle(ObstacleType.CRATE, new Cell(11, 9)));
        expected.add(new Obstacle(ObstacleType.CRATE, new Cell(19, 11)));
        expected.add(new Obstacle(ObstacleType.CRATE, new Cell(3, 16)));
        expected.add(new Obstacle(ObstacleType.CRATE, new Cell(26, 3)));
        assertFactoryMatches(new IceFactory(), "Ice", 120, 5_000L, expected);
    }

    private void assertFactoryMatches(
            WorldFactory factory,
            String expectedName,
            int expectedTickMs,
            long expectedGoldenLifetimeMs,
            Set<Obstacle> expectedObstacles) {

        assertEquals(expectedName, factory.worldName(), "World name mismatch");
        assertEquals(expectedTickMs, factory.baseTickMs(), expectedName + " baseTickMs mismatch");

        LevelLayout layout = factory.createLayout();
        assertEquals(30, layout.width(), expectedName + " width");
        assertEquals(20, layout.height(), expectedName + " height");
        assertEquals(expectedGoldenLifetimeMs, layout.goldenLifetimeMs(), expectedName + " golden lifetime on layout");

        Apple golden = factory.createApple(AppleType.GOLDEN, new Cell(0, 0));
        assertEquals(expectedGoldenLifetimeMs, golden.remainingMs(), expectedName + " golden apple lifetime");

        Apple red = factory.createApple(AppleType.RED, new Cell(0, 0));
        assertFalse(red.expires(), expectedName + " red apple must not expire");

        Snake startSnake = new Snake();
        List<Obstacle> actualList = layout.obstacles();
        Set<Obstacle> actualSet = new HashSet<>(actualList);
        assertEquals(expectedObstacles.size(), actualList.size(), expectedName + " obstacle count");
        assertEquals(expectedObstacles, actualSet, expectedName + " obstacle coordinates and types");

        for (Obstacle obstacle : actualList) {
            assertTrue(layout.inBounds(obstacle.cell()),
                    expectedName + " obstacle out of bounds: " + obstacle.cell());
            assertFalse(startSnake.occupies(obstacle.cell()),
                    expectedName + " obstacle overlaps start snake: " + obstacle.cell());
        }
    }

    private void missionListsAndTargetsPerWorld() {
        MissionGroup garden = new GardenFactory().createMissions();
        assertEquals(2, garden.totalCount(), "Garden has 2 missions");
        assertEquals(List.of("Eat 8 apples", "Reach length 10"), childTitles(garden), "Garden mission titles");
        assertEquals(List.of("0/8", "0/10"), childProgress(garden), "Garden mission targets");

        MissionGroup desert = new DesertFactory().createMissions();
        assertEquals(3, desert.totalCount(), "Desert has 3 missions");
        assertEquals(List.of("Eat 12 apples", "Eat 3 golden apples", "Survive 60 s"),
                childTitles(desert), "Desert mission titles");
        assertEquals(List.of("0/12", "0/3", "0/60s"), childProgress(desert), "Desert mission targets");

        MissionGroup ice = new IceFactory().createMissions();
        assertEquals(4, ice.totalCount(), "Ice has 4 missions");
        assertEquals(List.of("Eat 15 apples", "Collect 3 power-ups", "Smash 2 crates", "Reach Dragon stage"),
                childTitles(ice), "Ice mission titles");
        assertEquals(List.of("0/15", "0/3", "0/2", "0/1"), childProgress(ice), "Ice mission targets");

        MissionGroup campaign = new MissionGroup("Campaign").add(garden).add(desert).add(ice);
        assertEquals(9, campaign.totalCount(), "Campaign aggregates 9 total leaf missions");
        assertEquals(0, campaign.completedCount(), "No mission completed initially");
        assertFalse(campaign.isComplete(), "Campaign is not complete initially");
    }

    private void goldenCountsForEatApplesRottenDoesNot() {
        MissionGroup garden = new GardenFactory().createMissions();
        garden.onEvent(new GameEvent.AppleEaten(AppleType.RED));
        garden.onEvent(new GameEvent.AppleEaten(AppleType.GOLDEN));
        garden.onEvent(new GameEvent.AppleEaten(AppleType.ROTTEN));
        garden.onEvent(new GameEvent.AppleEaten(AppleType.ROTTEN));

        MissionComponent eatApples = garden.children().get(0);
        assertEquals("2/8", eatApples.progressText(), "Red and golden count; rotten apples do not");
        assertFalse(eatApples.isComplete(), "2/8 is not complete");
    }

    private void survive60sUsesGameTimeOnly() {
        MissionGroup desert = new DesertFactory().createMissions();
        MissionComponent survive = desert.children().get(2);

        desert.onEvent(new GameEvent.TimeElapsed(30_000L));
        assertEquals("30/60s", survive.progressText(), "Halfway after 30 s of game time");
        assertFalse(survive.isComplete(), "Not complete at 30 s");

        // Zero elapsed time (like paused ticks) must not advance survival mission
        desert.onEvent(new GameEvent.TimeElapsed(0L));
        assertEquals("30/60s", survive.progressText(), "Zero elapsed time leaves progress unchanged");

        desert.onEvent(new GameEvent.TimeElapsed(30_000L));
        assertEquals("60/60s", survive.progressText(), "Reaches 60 s after another 30 s of game time");
        assertTrue(survive.isComplete(), "Survive 60 s completes at 60 s of game time");
    }

    private void missionRewardPaidExactlyOnce() {
        MissionGroup garden = new GardenFactory().createMissions();
        for (int i = 0; i < 8; i++) {
            garden.onEvent(new GameEvent.AppleEaten(AppleType.RED));
        }
        assertEquals(50, garden.drainPendingRewardPoints(), "First drain pays +50 reward");
        assertEquals(0, garden.drainPendingRewardPoints(), "Second drain must pay 0");

        // Further matching events must not trigger a second reward
        garden.onEvent(new GameEvent.AppleEaten(AppleType.GOLDEN));
        assertEquals(0, garden.drainPendingRewardPoints(), "Completed mission never pays twice");
    }

    private void alreadySatisfiedDragonMissionCompletesOnStart() {
        MissionGroup ice = new IceFactory().createMissions();
        ice.onEvent(new GameEvent.StageChanged("Dragon"));

        MissionComponent dragonMission = ice.children().get(3);
        assertTrue(dragonMission.isComplete(), "Dragon mission completes immediately on start if already Dragon");
        assertEquals(1, ice.completedCount(), "1 of 4 Ice missions already complete");
        assertEquals(50, ice.drainPendingRewardPoints(), "Already-satisfied mission pays +50 once");
        assertEquals(0, ice.drainPendingRewardPoints(), "Does not pay again");
    }

    private void emptyMissionGroupNeverComplete() {
        MissionGroup empty = new MissionGroup("Empty");
        assertFalse(empty.isComplete(), "Empty group must never be complete");
        assertEquals(0, empty.completedCount(), "Empty group has 0 completed");
        assertEquals(0, empty.totalCount(), "Empty group has 0 total");
        assertEquals(0, empty.drainPendingRewardPoints(), "Empty group pays 0 reward");
    }

    private void worldRestartResetsMissionsAndScorePreventsFarming() {
        WorldFactory gardenFactory = new GardenFactory();
        ScoreBoard scoreBoard = new ScoreBoard(0);
        scoreBoard.addPoints(100);
        scoreBoard.saveCheckpoint(); // saved at world start

        MissionGroup firstAttempt = gardenFactory.createMissions();
        firstAttempt.onEvent(new GameEvent.LengthChanged(10));
        scoreBoard.addPoints(firstAttempt.drainPendingRewardPoints());
        assertEquals(1, firstAttempt.completedCount(), "1 mission completed on first attempt");
        assertEquals(150, scoreBoard.score(), "Score includes +50 mission reward");

        // Player dies and restarts world: restore checkpoint and rebuild mission group
        scoreBoard.restoreCheckpoint();
        MissionGroup restartedAttempt = gardenFactory.createMissions();
        assertEquals(100, scoreBoard.score(), "Restart restores saved score (no reward farming)");
        assertEquals(0, restartedAttempt.completedCount(), "Restart resets mission progress");
        assertFalse(restartedAttempt.isComplete(), "Restarted mission group is incomplete");
    }

    private List<String> childTitles(MissionComponent group) {
        return group.children().stream().map(MissionComponent::title).toList();
    }

    private List<String> childProgress(MissionComponent group) {
        return group.children().stream().map(MissionComponent::progressText).toList();
    }

    private void eachDecoratorMatchesSpec() {
        SnakeAbilities base = new BaseAbilities(160, new ViperStage()); // 150% multiplier
        assertEquals(160, base.tickDelayMs(), "Base tick delay");
        assertEquals(15, base.pointsForApple(10), "Viper red apple = 15");
        assertEquals(-10, base.pointsForApple(-10), "Rotten apple not multiplied by stage");

        SnakeAbilities speed = new SpeedDecorator(base);
        assertEquals(112, speed.tickDelayMs(), "Speed tick delay = 160 * 7 / 10");
        assertEquals(20, speed.pointsForApple(10), "Speed adds +5 on positive apples");
        assertEquals(-10, speed.pointsForApple(-10), "Speed adds no bonus on rotten apples");

        SnakeAbilities slow = new SlowDecorator(base);
        assertEquals(224, slow.tickDelayMs(), "Slow tick delay = 160 * 14 / 10");

        SnakeAbilities shield = new ShieldDecorator(base);
        assertTrue(shield.hasShield(), "Shield enables hasShield");

        SnakeAbilities ghost = new GhostDecorator(base);
        assertTrue(ghost.canPassObstacles(), "Ghost passes obstacles");
        assertTrue(ghost.canPassSelf(), "Ghost passes self");

        SnakeAbilities doubler = new ScoreDoublerDecorator(base);
        assertEquals(30, doubler.pointsForApple(10), "Doubler doubles positive apples");
        assertEquals(-10, doubler.pointsForApple(-10), "Doubler does not double rotten apples");
    }

    private void effectsRefreshWithoutStackingAndExpire() {
        ActiveEffects effects = new ActiveEffects();
        effects.activate(PowerUpType.SPEED);
        effects.advance(4_000L);
        assertEquals(2_000L, effects.snapshot().get(PowerUpType.SPEED), "SPEED drops to 2000 ms");

        // Re-activating refreshes to 6000 ms (does not stack to 8000 ms)
        effects.activate(PowerUpType.SPEED);
        assertEquals(6_000L, effects.snapshot().get(PowerUpType.SPEED), "SPEED refreshes to 6000 ms");

        effects.activate(PowerUpType.SHIELD);
        effects.advance(6_000L);
        assertFalse(effects.isActive(PowerUpType.SPEED), "SPEED expires after 6000 ms");
        assertTrue(effects.isActive(PowerUpType.SHIELD), "SHIELD does not expire by time");
        assertTrue(effects.consumeShield(), "consumeShield removes active shield");
        assertFalse(effects.isActive(PowerUpType.SHIELD), "SHIELD gone after consume");
    }

    private void decoratorPickupOrderIndependent() {
        // Order A: Speed then Doubler (with Viper 150%): ((10 * 150 / 100) + 5) * 2 = 40
        ActiveEffects orderA = new ActiveEffects();
        orderA.activate(PowerUpType.SPEED);
        orderA.activate(PowerUpType.DOUBLER);
        orderA.activate(PowerUpType.SLOW);
        SnakeAbilities a = orderA.buildChain(160, new ViperStage());

        // Order B: Doubler then Slow then Speed
        ActiveEffects orderB = new ActiveEffects();
        orderB.activate(PowerUpType.DOUBLER);
        orderB.activate(PowerUpType.SLOW);
        orderB.activate(PowerUpType.SPEED);
        SnakeAbilities b = orderB.buildChain(160, new ViperStage());

        assertEquals(40, a.pointsForApple(10), "Stage 150% -> Speed +5 -> Doubler x2 = 40");
        assertEquals(a.pointsForApple(10), b.pointsForApple(10), "Points independent of pickup order");
        assertEquals(a.tickDelayMs(), b.tickDelayMs(), "Tick delay independent of pickup order");
    }

    private void enginePauseFreezesClockEffectsAndItems() {
        GameEngine engine = new GameEngine(List.of(new GardenFactory()), new Random(1L), 0, false);
        engine.handleCommand(InputCommand.CONFIRM);
        engine.handleCommand(InputCommand.RIGHT);
        engine.clearApplesForTest();
        engine.placeAppleForTest(new Apple(AppleType.GOLDEN, new Cell(20, 10), 8_000L));
        engine.placePowerUpForTest(new PowerUp(PowerUpType.SPEED, new Cell(6, 10), 8_000L));

        engine.update(); // step onto (6,10), collect SPEED, advance 160 ms
        assertTrue(engine.activeEffects().isActive(PowerUpType.SPEED), "SPEED active after pickup");
        long clockBefore = engine.gameClockMs();
        long effectBefore = engine.activeEffects().snapshot().get(PowerUpType.SPEED);
        long goldenBefore = engine.apples().get(0).remainingMs();

        engine.handleCommand(InputCommand.PAUSE_TOGGLE);
        assertEquals(ScreenId.PAUSED, engine.screen(), "Game is paused");
        engine.update();
        engine.update();
        engine.update();

        assertEquals(clockBefore, engine.gameClockMs(), "Pause freezes game clock");
        assertEquals(effectBefore, engine.activeEffects().snapshot().get(PowerUpType.SPEED), "Pause freezes effects");
        assertEquals(goldenBefore, engine.apples().get(0).remainingMs(), "Pause freezes item timers");
    }

    private void engineStateTransitionsAndWorldComplete() {
        GameEngine engine = new GameEngine(
                List.of(new GardenFactory(), new DesertFactory(), new IceFactory()),
                new Random(7L), 0, true);
        assertEquals(ScreenId.MENU, engine.screen(), "Starts in MENU");

        engine.handleCommand(InputCommand.CONFIRM);
        assertEquals(ScreenId.PLAYING, engine.screen(), "MENU -> PLAYING");
        assertEquals("Garden", engine.worldName(), "Starts in Garden");

        // Complete Garden missions through real engine ticks (eat 8 apples + grow to length 10)
        engine.handleCommand(InputCommand.RIGHT);
        engine.clearApplesForTest();
        for (int i = 0; i < 8; i++) {
            Cell next = engine.snake().head().offset(Direction.RIGHT);
            engine.placeAppleForTest(new Apple(AppleType.RED, next));
            engine.update();
        }
        // Length grows 1/tick; advance one more tick so length reaches 10 (3 + 7 -> +1 = 11 or 10)
        engine.update();
        assertEquals(ScreenId.WORLD_COMPLETE, engine.screen(), "Garden completes -> WORLD_COMPLETE");
        assertEquals(2, engine.lastWorldCompletedCount(), "Both Garden missions complete");

        engine.handleCommand(InputCommand.CONFIRM);
        assertEquals(ScreenId.PLAYING, engine.screen(), "WORLD_COMPLETE -> PLAYING (Desert)");
        assertEquals("Desert", engine.worldName(), "Advanced to Desert");

        // Trigger Game Over by hitting the top border from (5,10)
        engine.handleCommand(InputCommand.UP);
        for (int i = 0; i < 15 && engine.screen() == ScreenId.PLAYING; i++) {
            engine.update();
        }
        assertEquals(ScreenId.GAME_OVER, engine.screen(), "Fatal collision -> GAME_OVER");

        engine.handleCommand(InputCommand.MENU);
        assertEquals(ScreenId.MENU, engine.screen(), "GAME_OVER -> MENU");
    }

    private void engineRestartResetsMissionsAndRestoresScore() {
        GameEngine engine = new GameEngine(List.of(new GardenFactory()), new Random(3L), 0, false);
        engine.handleCommand(InputCommand.CONFIRM);
        engine.handleCommand(InputCommand.RIGHT);
        engine.clearApplesForTest();

        // Eat 2 apples to gain score and mission progress
        engine.placeAppleForTest(new Apple(AppleType.RED, new Cell(6, 10)));
        engine.update();
        engine.placeAppleForTest(new Apple(AppleType.RED, new Cell(7, 10)));
        engine.update();
        assertTrue(engine.scoreBoard().score() > 0, "Score increased from eating apples");
        assertEquals("2/8", engine.currentMissions().children().get(0).progressText(), "Mission tracked 2 apples");

        // Drive into top border to trigger Game Over
        engine.handleCommand(InputCommand.UP);
        for (int i = 0; i < 15 && engine.screen() == ScreenId.PLAYING; i++) {
            engine.update();
        }
        assertEquals(ScreenId.GAME_OVER, engine.screen(), "Border hit -> GAME_OVER");

        engine.handleCommand(InputCommand.RESTART);
        assertEquals(ScreenId.PLAYING, engine.screen(), "GAME_OVER -> PLAYING on RESTART");
        assertEquals(0, engine.scoreBoard().score(), "Restart restores saved world-start score (0)");
        assertEquals("0/8", engine.currentMissions().children().get(0).progressText(), "Restart resets missions");
    }

    private void engineShieldGracePeriodAndReversal() {
        GameEngine engine = new GameEngine(List.of(new GardenFactory()), new Random(5L), 0, false);
        engine.handleCommand(InputCommand.CONFIRM);
        engine.handleCommand(InputCommand.RIGHT);
        engine.clearApplesForTest();
        // Give player a shield via real pickup at (6,10)
        engine.placePowerUpForTest(new PowerUp(PowerUpType.SHIELD, new Cell(6, 10), 8_000L));
        engine.update();
        assertTrue(engine.abilities().hasShield(), "Shield is active");

        // Move toward top border (crate/border): put snake against border by turning UP until fatal
        engine.handleCommand(InputCommand.UP);
        while (engine.snake().head().y() > 0) {
            engine.update();
        }
        Cell beforeImpact = engine.snake().head();
        Direction facingBefore = engine.snake().facing();

        // Hit top border with Shield: consumed, grace starts, move cancelled, facing unchanged
        engine.update();
        assertEquals(ScreenId.PLAYING, engine.screen(), "Shield prevents Game Over");
        assertFalse(engine.abilities().hasShield(), "Shield consumed");
        assertTrue(engine.graceRemainingMs() > 0, "Grace period started");
        assertEquals(beforeImpact, engine.snake().head(), "Snake waits on cancelled move");
        assertEquals(facingBefore, engine.snake().facing(), "Facing unchanged on cancelled move");

        // Reversing directly into the neck (DOWN while facing UP) must still be rejected
        engine.handleCommand(InputCommand.DOWN);
        assertEquals(0, engine.snake().queuedTurnCount(), "Reversal into neck rejected during grace");
    }

    private void highScoreStoreHandlesMissingCorruptAndValid() {
        try {
            Path tempDir = Files.createTempDirectory("snake-hs-test-");
            Path hsFile = tempDir.resolve("nested").resolve("best.txt");
            HighScoreStore store = new HighScoreStore(hsFile);

            assertEquals(0, store.load(), "Missing file returns 0");

            store.save(240);
            assertEquals(240, store.load(), "Saved valid score loads back");

            Files.writeString(hsFile, "not-a-number", StandardCharsets.UTF_8);
            assertEquals(0, store.load(), "Corrupt file returns 0");

            Files.writeString(hsFile, "-50", StandardCharsets.UTF_8);
            assertEquals(0, store.load(), "Negative score clamps to 0");

            Files.writeString(hsFile, "   ", StandardCharsets.UTF_8);
            assertEquals(0, store.load(), "Blank file returns 0");

            Files.deleteIfExists(hsFile);
            Files.deleteIfExists(hsFile.getParent());
            Files.deleteIfExists(tempDir);
        } catch (Exception ex) {
            throw new AssertionError("HighScoreStore temp file test failed: " + ex.getMessage());
        }
    }

    private void demoModeNeverSavesBestScore() {
        int[] saveCalls = {0};
        GameEngine engine = new GameEngine(
                List.of(new GardenFactory()),
                new Random(11L),
                0,
                true,
                score -> saveCalls[0]++,
                ignored -> {});
        engine.handleCommand(InputCommand.CONFIRM);
        engine.handleCommand(InputCommand.DEMO_STAGE_DRAGON);
        assertEquals("Dragon", engine.stage().name(), "Demo jump sets Dragon stage");
        assertEquals(35, engine.scoreBoard().growthPoints(), "Demo jump sets growth points to 35");

        engine.handleCommand(InputCommand.RIGHT);
        engine.clearApplesForTest();
        engine.placeAppleForTest(new Apple(AppleType.RED, new Cell(6, 10)));
        engine.update();
        assertTrue(engine.scoreBoard().score() > 0, "Demo run earns score in memory");
        assertEquals(0, saveCalls[0], "Demo run must NEVER invoke bestScoreSaver");
    }

    private void gameLogRecordsEvolutionEffectMissionAndCollision() {
        try {
            Path tempDir = Files.createTempDirectory("snake-log-test-");
            Path logFile = tempDir.resolve("game.log");
            try (GameLog log = new GameLog(logFile)) {
                GameEngine engine = new GameEngine(
                        List.of(new GardenFactory(), new DesertFactory()), new Random(9L), 0, false, ignored -> {}, log::info);
                engine.handleCommand(InputCommand.CONFIRM);
                engine.handleCommand(InputCommand.RIGHT);
                engine.clearApplesForTest();
                // Collect a power-up
                engine.placePowerUpForTest(new PowerUp(PowerUpType.SPEED, new Cell(6, 10), 8_000L));
                engine.update();
                // Eat 2 golden apples (6 growth points -> Viper evolution!)
                engine.placeAppleForTest(new Apple(AppleType.GOLDEN, new Cell(7, 10), 8_000L));
                engine.update();
                engine.placeAppleForTest(new Apple(AppleType.GOLDEN, new Cell(8, 10), 8_000L));
                engine.update();
                // Eat 6 more red apples -> completes Garden missions (+50 each = +100 reward)
                for (int i = 0; i < 6; i++) {
                    engine.placeAppleForTest(new Apple(AppleType.RED, engine.snake().head().offset(Direction.RIGHT)));
                    engine.update();
                }
                // Advance to Desert if Garden completed, then hit top border for fatal collision
                if (engine.screen() == ScreenId.WORLD_COMPLETE) {
                    engine.handleCommand(InputCommand.CONFIRM);
                }
                engine.handleCommand(InputCommand.UP);
                for (int i = 0; i < 15 && engine.screen() == ScreenId.PLAYING; i++) {
                    engine.update();
                }
            }
            String content = Files.readString(logFile, StandardCharsets.UTF_8);
            assertTrue(content.contains("Factory selected: Garden"), "Log records factory selection");
            assertTrue(content.contains("Power-up collected: Speed Boost"), "Log records power-up effect");
            assertTrue(content.contains("Evolution -> Viper"), "Log records evolution");
            assertTrue(content.contains("Mission reward +"), "Log records mission completion");
            assertTrue(content.contains("Fatal collision:"), "Log records fatal collision");
            System.out.println("  --- Verified game.log entries ---");
            for (String line : content.split("\\R")) {
                if (line.contains("Evolution") || line.contains("Power-up")
                        || line.contains("Mission reward") || line.contains("Fatal collision")) {
                    System.out.println("  " + line);
                }
            }
            Files.deleteIfExists(logFile);
            Files.deleteIfExists(tempDir);
        } catch (Exception ex) {
            throw new AssertionError("GameLog verification failed: " + ex.getMessage());
        }
    }

    private void fullNormalRulesCampaignReachesVictory() {
        GameEngine engine = new GameEngine(
                List.of(new GardenFactory(), new DesertFactory(), new IceFactory()),
                new Random(2026L), 0, false); // demoMode = false!
        engine.handleCommand(InputCommand.CONFIRM);
        engine.handleCommand(InputCommand.RIGHT);

        // World 1 (Garden): eat 8 red apples & reach length 10
        engine.clearApplesForTest();
        for (int i = 0; i < 8; i++) {
            engine.placeAppleForTest(new Apple(AppleType.RED, engine.snake().head().offset(Direction.RIGHT)));
            engine.update();
        }
        engine.update(); // final growth tick -> length 10 -> WORLD_COMPLETE
        assertEquals(ScreenId.WORLD_COMPLETE, engine.screen(), "Garden completes under normal rules");

        // World 2 (Desert): eat 12 apples (3 golden), survive 60 s game time
        engine.handleCommand(InputCommand.CONFIRM);
        assertEquals("Desert", engine.worldName(), "Advanced to Desert");
        engine.handleCommand(InputCommand.RIGHT);
        engine.clearApplesForTest();
        for (int i = 0; i < 3; i++) {
            engine.placeAppleForTest(new Apple(AppleType.GOLDEN, engine.snake().head().offset(Direction.RIGHT), 6_000L));
            engine.update();
        }
        for (int i = 0; i < 9; i++) {
            engine.placeAppleForTest(new Apple(AppleType.RED, engine.snake().head().offset(Direction.RIGHT)));
            engine.update();
        }
        // Turn safely in an open corridor until 60 s of game time elapses (Desert row y=9..11, x=1..28; wrap/safe patrol)
        for (int t = 0; t < 600 && engine.screen() == ScreenId.PLAYING; t++) {
            Direction safe = chooseAutopilotDirection(engine);
            engine.handleCommand(toCommand(safe));
            engine.update();
        }
        assertEquals(ScreenId.WORLD_COMPLETE, engine.screen(), "Desert completes under normal rules");

        // World 3 (Ice): eat 15 apples (enough golden to reach Dragon stage), collect 3 power-ups, smash 2 crates
        engine.handleCommand(InputCommand.CONFIRM);
        assertEquals("Ice", engine.worldName(), "Advanced to Ice");
        engine.handleCommand(InputCommand.RIGHT);
        engine.clearApplesForTest();
        // Grow along y=10 (completely clear row in Ice except crates at (11,9) and (19,11) — adjacent!)
        for (int i = 0; i < 15; i++) {
            Cell next = engine.snake().head().offset(Direction.RIGHT);
            engine.placeAppleForTest(new Apple(AppleType.GOLDEN, next, 5_000L));
            if (i < 3) {
                engine.placePowerUpForTest(new PowerUp(PowerUpType.GHOST, next, 8_000L));
            }
            engine.update();
        }
        assertEquals("Dragon", engine.stage().name(), "Reached Dragon naturally via golden apples");
        // Now smash 2 crates using real ticks: move UP to (11,9) crate and smash, then to (19,11) or (26,3)
        // Drive directly using safe moves until crates are smashed or reposition cleanly via wrap!
        // Since we're at y=10 facing RIGHT with Dragon wrap, align to y=9 and hit crate at (11,9):
        int safety = 0;
        while (engine.screen() == ScreenId.PLAYING && safety++ < 200) {
            List<Obstacle> crates = engine.layout().obstacles().stream()
                    .filter(o -> o.type() == ObstacleType.CRATE).toList();
            if (crates.isEmpty()) break;
            Cell target = crates.get(0).cell();
            Direction dir = steerToward(engine, target, true);
            engine.handleCommand(toCommand(dir));
            engine.update();
        }
        assertEquals(ScreenId.WORLD_COMPLETE, engine.screen(), "Ice completes under normal rules");
        engine.handleCommand(InputCommand.CONFIRM);
        assertEquals(ScreenId.VICTORY, engine.screen(), "Campaign reaches VICTORY without demo shortcuts");
        assertEquals(9, engine.campaignMissions().completedCount(), "All 9 campaign missions completed");
    }

    private void hundredSeededGamesSimulation() {
        int gameCount = 100;
        int maxTicks = 5_000;
        int reachedGarden = 0, reachedDesert = 0, reachedIce = 0;
        int reachedHatchling = 0, reachedViper = 0, reachedPython = 0, reachedDragon = 0;
        int victories = 0, gameOvers = 0, hitTickLimit = 0;
        int totalCrateSmashes = 0;
        Map<PowerUpType, Integer> powerUpCounts = new EnumMap<>(PowerUpType.class);
        for (PowerUpType t : PowerUpType.values()) powerUpCounts.put(t, 0);

        for (int seed = 1; seed <= gameCount; seed++) {
            final int currentSeed = seed;
            int[] smashes = {0};
            GameEngine engine = new GameEngine(
                    List.of(new GardenFactory(), new DesertFactory(), new IceFactory()),
                    new Random(seed * 9973L),
                    0,
                    false,
                    ignored -> {},
                    msg -> {
                        if (msg.startsWith("Crate smashed")) smashes[0]++;
                        if (msg.startsWith("Power-up collected: ")) {
                            String name = msg.substring("Power-up collected: ".length());
                            for (PowerUpType t : PowerUpType.values()) {
                                if (t.displayName().equals(name)) {
                                    powerUpCounts.put(t, powerUpCounts.get(t) + 1);
                                }
                            }
                        }
                    });

            boolean sawDesert = false, sawIce = false;
            boolean sawViper = false, sawPython = false, sawDragon = false;
            reachedGarden++;
            reachedHatchling++;

            engine.handleCommand(InputCommand.CONFIRM);
            int tick = 0;
            while (tick < maxTicks && engine.screen() != ScreenId.GAME_OVER && engine.screen() != ScreenId.VICTORY) {
                tick++;
                if (engine.screen() == ScreenId.WORLD_COMPLETE) {
                    engine.handleCommand(InputCommand.CONFIRM);
                    continue;
                }
                Direction move = chooseAutopilotDirection(engine);
                engine.handleCommand(toCommand(move));
                try {
                    engine.update();
                } catch (Throwable ex) {
                    throw new AssertionError("Simulation exception at seed=" + currentSeed + " tick=" + tick + ": " + ex);
                }

                // Invariants after every tick
                if (engine.snake().length() < 3) {
                    throw new AssertionError("Length < 3 at seed=" + currentSeed + " tick=" + tick);
                }
                if (engine.scoreBoard().score() < 0) {
                    throw new AssertionError("Score < 0 at seed=" + currentSeed + " tick=" + tick);
                }
                for (Apple a : engine.apples()) {
                    if (!engine.layout().inBounds(a.cell()) || engine.layout().hasObstacle(a.cell())
                            || engine.snake().occupies(a.cell())) {
                        throw new AssertionError("Apple invariant violated at seed=" + currentSeed + " tick=" + tick + " cell=" + a.cell());
                    }
                }
                PowerUp p = engine.powerUp();
                if (p != null && (!engine.layout().inBounds(p.cell()) || engine.layout().hasObstacle(p.cell())
                        || engine.snake().occupies(p.cell()))) {
                    throw new AssertionError("PowerUp invariant violated at seed=" + currentSeed + " tick=" + tick + " cell=" + p.cell());
                }

                if ("Desert".equals(engine.worldName())) sawDesert = true;
                if ("Ice".equals(engine.worldName())) sawIce = true;
                String st = engine.stage().name();
                if ("Viper".equals(st)) sawViper = true;
                if ("Python".equals(st)) sawPython = true;
                if ("Dragon".equals(st)) sawDragon = true;
            }

            if (sawDesert) reachedDesert++;
            if (sawIce) reachedIce++;
            if (sawViper) reachedViper++;
            if (sawPython) reachedPython++;
            if (sawDragon) reachedDragon++;
            totalCrateSmashes += smashes[0];

            if (engine.screen() == ScreenId.VICTORY) victories++;
            else if (engine.screen() == ScreenId.GAME_OVER) gameOvers++;
            else hitTickLimit++;
        }

        System.out.printf("  [SIM 100] Worlds: Garden=%d, Desert=%d, Ice=%d%n", reachedGarden, reachedDesert, reachedIce);
        System.out.printf("  [SIM 100] Stages: Hatchling=%d, Viper=%d, Python=%d, Dragon=%d%n",
                reachedHatchling, reachedViper, reachedPython, reachedDragon);
        System.out.printf("  [SIM 100] Endings: Victory=%d, GameOver=%d, TickLimit=%d%n",
                victories, gameOvers, hitTickLimit);
        System.out.printf("  [SIM 100] PowerUps=%s, CrateSmashes=%d%n", powerUpCounts, totalCrateSmashes);
    }

    private void seededRunsPerWorldAndDragonInvariants() {
        List<WorldFactory> starts = List.of(new DesertFactory(), new IceFactory());
        for (WorldFactory factory : starts) {
            for (int seed = 1; seed <= 10; seed++) {
                GameEngine engine = new GameEngine(List.of(factory), new Random(seed * 313L), 0, true);
                engine.handleCommand(InputCommand.CONFIRM);
                if (factory instanceof IceFactory) {
                    engine.handleCommand(InputCommand.DEMO_STAGE_DRAGON);
                }
                for (int tick = 1; tick <= 500 && engine.screen() == ScreenId.PLAYING; tick++) {
                    engine.handleCommand(toCommand(chooseAutopilotDirection(engine)));
                    engine.update();
                    assertTrue(engine.snake().length() >= 3,
                            factory.worldName() + " seed=" + seed + " tick=" + tick + " length < 3");
                    assertTrue(engine.scoreBoard().score() >= 0,
                            factory.worldName() + " seed=" + seed + " tick=" + tick + " score < 0");
                }
            }
        }
    }

    private Direction chooseAutopilotDirection(GameEngine engine) {
        Cell target = engine.apples().stream()
                .filter(a -> a.type().countsAsMissionApple())
                .map(Apple::cell)
                .findFirst()
                .orElse(null);
        return steerToward(engine, target, false);
    }

    private Direction steerToward(GameEngine engine, Cell target, boolean allowCrateSmash) {
        CollisionResolver resolver = new CollisionResolver();
        Direction facing = engine.snake().facing();
        Direction best = facing;
        int bestScore = Integer.MAX_VALUE;
        for (Direction d : Direction.values()) {
            if (d.isOpposite(facing)) continue;
            Result r = resolver.resolve(
                    engine.snake(), d, engine.layout(),
                    engine.stage().canWrap(), engine.stage().canSmash(),
                    engine.abilities().canPassObstacles(), engine.abilities().canPassSelf());
            boolean safe = !r.resolution().isFatal()
                    && (allowCrateSmash || r.resolution() != Resolution.SMASH_CRATE);
            if (!safe) continue;
            int dist = (target == null) ? 0 : r.nextHead().manhattanDistance(target);
            if (dist < bestScore) {
                bestScore = dist;
                best = d;
            }
        }
        return best;
    }

    private InputCommand toCommand(Direction d) {
        return switch (d) {
            case UP -> InputCommand.UP;
            case DOWN -> InputCommand.DOWN;
            case LEFT -> InputCommand.LEFT;
            case RIGHT -> InputCommand.RIGHT;
        };
    }

    /** Minimal placeholder GameContext for testing GameState before GameEngine exists. */
    private static final class StubContext implements GameContext {
        GameState state;
        int totalWorlds;
        int worldIndex;
        int campaignStarts;
        int worldRestarts;
        int ticks;

        StubContext(GameState initial, int totalWorlds) {
            this.state = initial;
            this.totalWorlds = totalWorlds;
        }

        void handle(InputCommand cmd) {
            state.handle(this, cmd);
        }

        void update() {
            state.update(this);
        }

        @Override
        public void transitionTo(GameState nextState) {
            this.state = nextState;
            nextState.onEnter(this);
        }

        @Override
        public void startNewCampaign() {
            campaignStarts++;
            worldIndex = 0;
        }

        @Override
        public void advanceToNextWorldOrVictory() {
            if (worldIndex + 1 < totalWorlds) {
                worldIndex++;
                transitionTo(new PlayingState());
            } else {
                transitionTo(new VictoryState());
            }
        }

        @Override
        public void restartCurrentWorld() {
            worldRestarts++;
        }

        @Override
        public void queueDirection(Direction direction) {
        }

        @Override
        public void tickSimulation() {
            ticks++;
        }

        @Override
        public void handleDemoCommand(InputCommand cmd) {
        }
    }

    private Snake growSnakeRight(int extraSegments) {
        Snake snake = new Snake();
        snake.addPendingGrowth(extraSegments);
        for (int i = 0; i < extraSegments; i++) {
            snake.moveTo(snake.head().offset(Direction.RIGHT), Direction.RIGHT);
            snake.applyPendingGrowth();
        }
        return snake;
    }

    /**
     * Builds a 4-segment snake forming a 2x2 corner:
     * head (5,11), body (6,11), (6,10), tail (5,10), facing LEFT.
     * UP enters tail (5,10); RIGHT enters body (6,11).
     */
    private Snake makeLoopSnake() {
        Snake snake = new Snake(); // (5,10),(4,10),(3,10)
        snake.addPendingGrowth(1);
        snake.moveTo(new Cell(6, 10), Direction.RIGHT);
        snake.applyPendingGrowth(); // (6,10),(5,10),(4,10),(3,10)
        snake.moveTo(new Cell(6, 11), Direction.DOWN);  // (6,11),(6,10),(5,10),(4,10)
        snake.moveTo(new Cell(5, 11), Direction.LEFT);  // (5,11),(6,11),(6,10),(5,10)
        return snake;
    }
}
