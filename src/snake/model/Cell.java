package snake.model;

/**
 * Immutable grid coordinate on the game board (x left-to-right, y top-to-bottom).
 */
public record Cell(int x, int y) {

    /** Returns the adjacent cell one step in the given direction. */
    public Cell offset(Direction direction) {
        return new Cell(x + direction.dx(), y + direction.dy());
    }

    /** Wraps this cell's coordinates inside [0, width) x [0, height). */
    public Cell wrap(int width, int height) {
        int wrappedX = Math.floorMod(x, width);
        int wrappedY = Math.floorMod(y, height);
        return new Cell(wrappedX, wrappedY);
    }

    /** Returns the Manhattan distance between this cell and another. */
    public int manhattanDistance(Cell other) {
        return Math.abs(this.x - other.x) + Math.abs(this.y - other.y);
    }
}
