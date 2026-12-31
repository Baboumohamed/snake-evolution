package snake.engine;

import snake.model.Cell;
import snake.model.Direction;
import snake.model.LevelLayout;
import snake.model.Obstacle;
import snake.model.ObstacleType;
import snake.model.Snake;

import java.util.Optional;

/**
 * Pure collision evaluator for steps 2-6 of the game tick.
 * Does not mutate the snake or layout; returns a {@link Result} describing
 * the target cell and whether the move is clear, smashes a crate, or is fatal.
 */
public final class CollisionResolver {
    public static final int MIN_SMASH_LENGTH = 5;

    public enum Resolution {
        CLEAR,
        SMASH_CRATE,
        FATAL_BORDER,
        FATAL_ROCK,
        FATAL_CRATE,
        FATAL_SELF;

        public boolean isFatal() {
            return this == FATAL_BORDER
                    || this == FATAL_ROCK
                    || this == FATAL_CRATE
                    || this == FATAL_SELF;
        }
    }

    public record Result(Cell nextHead, Resolution resolution) {
    }

    /**
     * Resolves a single proposed step for {@code snake} moving in {@code moveDirection}.
     */
    public Result resolve(
            Snake snake,
            Direction moveDirection,
            LevelLayout layout,
            boolean canWrap,
            boolean canSmash,
            boolean passObstacles,
            boolean passSelf) {

        // Step 2: compute the next head cell
        Cell nextHead = snake.head().offset(moveDirection);

        // Step 3: border check (Ghost never passes the border)
        if (!layout.inBounds(nextHead)) {
            if (canWrap) {
                nextHead = nextHead.wrap(layout.width(), layout.height());
            } else {
                return new Result(nextHead, Resolution.FATAL_BORDER);
            }
        }

        // Steps 4 & 5: rock and crate checks
        Optional<Obstacle> obstacleOpt = layout.obstacleAt(nextHead);
        if (obstacleOpt.isPresent()) {
            ObstacleType type = obstacleOpt.get().type();
            if (type == ObstacleType.ROCK) {
                if (!passObstacles) {
                    return new Result(nextHead, Resolution.FATAL_ROCK);
                }
            } else if (type == ObstacleType.CRATE) {
                if (!passObstacles) {
                    if (canSmash && snake.length() >= MIN_SMASH_LENGTH) {
                        return new Result(nextHead, Resolution.SMASH_CRATE);
                    }
                    return new Result(nextHead, Resolution.FATAL_CRATE);
                }
            }
        }

        // Step 6: own body check (tail rule applied inside Snake.wouldHitBody)
        if (!passSelf && snake.wouldHitBody(nextHead)) {
            return new Result(nextHead, Resolution.FATAL_SELF);
        }

        Resolution resolution = (obstacleOpt.isPresent()
                && obstacleOpt.get().type() == ObstacleType.CRATE
                && !passObstacles)
                ? Resolution.SMASH_CRATE
                : Resolution.CLEAR;

        return new Result(nextHead, resolution);
    }
}
