package snake.model;

/**
 * UI-independent color palette for a world, stored as plain 24-bit RGB ints
 * so model and factory packages never import java.awt.
 */
public record Theme(
        int backgroundRgb,
        int gridLineRgb,
        int rockRgb,
        int crateRgb,
        int accentRgb,
        int textRgb,
        int panelBackgroundRgb,
        int snakeBodyARgb,
        int snakeBodyBRgb,
        int snakeHeadRgb) {
}
