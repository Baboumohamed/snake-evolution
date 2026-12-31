package snake.model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Objects;

/**
 * Represents the player's snake, including its body segments, facing direction,
 * bounded two-turn input queue, and pending growth counter.
 *
 * <p>The facing direction only changes when a move actually occurs. Cancelled
 * moves (for example, via Shield or grace period) discard the queued turn
 * without updating {@code facing}, so reversal checks stay anchored to the last
 * real movement direction.</p>
 */
public final class Snake {
    public static final int MIN_LENGTH = 3;
    public static final int MAX_INPUT_QUEUE = 2;
    public static final Cell START_HEAD = new Cell(5, 10);
    public static final Direction START_DIRECTION = Direction.RIGHT;

    private final Deque<Cell> body = new ArrayDeque<>();
    private final Deque<Direction> inputQueue = new ArrayDeque<>();
    private Direction facing;
    private int pendingGrowth;
    private Cell lastRemovedTail;

    public Snake() {
        reset();
    }

    /** Resets the snake to its starting pose: length 3 at (5,10), (4,10), (3,10) facing right. */
    public void reset() {
        body.clear();
        body.addLast(START_HEAD);
        body.addLast(new Cell(START_HEAD.x() - 1, START_HEAD.y()));
        body.addLast(new Cell(START_HEAD.x() - 2, START_HEAD.y()));
        facing = START_DIRECTION;
        inputQueue.clear();
        pendingGrowth = 0;
        lastRemovedTail = null;
    }

    public Cell head() {
        return body.peekFirst();
    }

    public Cell tail() {
        return body.peekLast();
    }

    public Direction facing() {
        return facing;
    }

    public int length() {
        return body.size();
    }

    public int pendingGrowth() {
        return pendingGrowth;
    }

    public List<Cell> body() {
        return Collections.unmodifiableList(new ArrayList<>(body));
    }

    public int queuedTurnCount() {
        return inputQueue.size();
    }

    /**
     * Queues a direction change (at most 2 pending turns), validating against
     * the last queued direction (or the current facing direction if empty).
     * Direct reversals and redundant duplicates are ignored.
     *
     * @return true if the direction was accepted into the queue
     */
    public boolean queueDirection(Direction direction) {
        Objects.requireNonNull(direction, "direction");
        if (inputQueue.size() >= MAX_INPUT_QUEUE) {
            return false;
        }
        Direction reference = inputQueue.isEmpty() ? facing : inputQueue.peekLast();
        if (direction == reference || direction.isOpposite(reference)) {
            return false;
        }
        inputQueue.addLast(direction);
        return true;
    }

    /**
     * Removes and returns the next queued direction, or returns the current
     * facing direction if no turn is queued. Does not modify {@code facing}.
     */
    public Direction consumeNextDirection() {
        Direction next = inputQueue.pollFirst();
        return next != null ? next : facing;
    }

    /**
     * Moves the snake one step into {@code nextHead} using {@code moveDirection},
     * updating {@code facing} and saving the vacated tail for growth on this tick.
     */
    public void moveTo(Cell nextHead, Direction moveDirection) {
        Objects.requireNonNull(nextHead, "nextHead");
        Objects.requireNonNull(moveDirection, "moveDirection");
        body.addFirst(nextHead);
        lastRemovedTail = body.removeLast();
        facing = moveDirection;
    }

    /** Adds segments to grow gradually (one segment per tick). */
    public void addPendingGrowth(int segments) {
        if (segments > 0) {
            pendingGrowth += segments;
        }
    }

    /** Applies at most one segment of pending growth using the tail vacated by the last move. */
    public void applyPendingGrowth() {
        if (pendingGrowth > 0 && lastRemovedTail != null) {
            body.addLast(lastRemovedTail);
            pendingGrowth--;
            lastRemovedTail = null;
        }
    }

    /**
     * Removes up to {@code segments} tail segments immediately, never shrinking
     * below {@link #MIN_LENGTH}.
     *
     * @return the number of segments actually removed
     */
    public int shrink(int segments) {
        int removed = 0;
        while (removed < segments && body.size() > MIN_LENGTH) {
            body.removeLast();
            removed++;
        }
        return removed;
    }

    /** Returns true if any segment of the snake occupies {@code cell}. */
    public boolean occupies(Cell cell) {
        return body.contains(cell);
    }

    /**
     * Checks whether moving the head into {@code cell} hits the snake's own body.
     * Moving into the current tail cell is legal when the snake is not growing on this tick.
     */
    public boolean wouldHitBody(Cell cell) {
        if (!occupies(cell)) {
            return false;
        }
        boolean leavingTail = pendingGrowth == 0 && cell.equals(tail());
        return !leavingTail;
    }
}
