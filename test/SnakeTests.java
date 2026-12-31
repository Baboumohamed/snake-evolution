import snake.engine.CollisionResolver;
import snake.engine.CollisionResolver.Resolution;
import snake.engine.CollisionResolver.Result;
import snake.engine.ScoreBoard;
import snake.engine.Spawner;
import snake.model.Apple;
import snake.model.AppleType;
import snake.model.Cell;
import snake.model.Direction;
import snake.model.LevelLayout;
import snake.model.Obstacle;
import snake.model.ObstacleType;
import snake.model.PowerUp;
import snake.model.PowerUpType;
import snake.model.Snake;

import java.util.List;
import java.util.Optional;
import java.util.Random;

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
