package snake.ui;

import snake.model.Cell;
import snake.model.Direction;
import snake.model.Snake;
import snake.model.Theme;
import snake.state.stage.SnakeStage;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.util.List;

/**
 * Renders the snake in checkered pixel style with a distinct head, directional
 * eyes, and visual evolution per {@link SnakeStage}.
 */
public final class SnakeRenderer {
    private static final int CELL = BoardPanel.CELL_SIZE;

    public void draw(Graphics2D g, Snake snake, SnakeStage stage, Theme theme, boolean ghost, boolean shielded) {
        List<Cell> body = snake.body();
        String style = stage.styleId();
        Color bodyA = bodyColorA(style, theme);
        Color bodyB = bodyColorB(style, theme);
        Color headColor = headColor(style, theme);

        int inset = switch (style) {
            case "hatchling" -> 4;
            case "viper" -> 2;
            case "python", "dragon" -> 1;
            default -> 2;
        };

        if (ghost) {
            bodyA = withAlpha(bodyA, 145);
            bodyB = withAlpha(bodyB, 145);
            headColor = withAlpha(headColor, 175);
        }

        // Draw tail-to-head so the head always sits cleanly on top
        for (int i = body.size() - 1; i >= 0; i--) {
            Cell seg = body.get(i);
            int px = seg.x() * CELL;
            int py = seg.y() * CELL;

            if (i == 0) {
                drawHead(g, px, py, snake.facing(), headColor, style, shielded);
            } else {
                Color segColor = (i % 2 == 0) ? bodyA : bodyB;
                g.setColor(segColor);
                g.fillRect(px + inset, py + inset, CELL - inset * 2, CELL - inset * 2);
                g.setColor(segColor.darker());
                g.drawRect(px + inset, py + inset, CELL - inset * 2, CELL - inset * 2);

                if ("viper".equals(style) && i % 2 == 1) {
                    g.setColor(withAlpha(new Color(0xFFF3B0), ghost ? 120 : 210));
                    int cx = px + CELL / 2;
                    int cy = py + CELL / 2;
                    Polygon diamond = new Polygon(
                            new int[]{cx, cx + 5, cx, cx - 5},
                            new int[]{cy - 5, cy, cy + 5, cy}, 4);
                    g.fillPolygon(diamond);
                } else if ("python".equals(style)) {
                    g.setColor(withAlpha(Color.BLACK, ghost ? 60 : 80));
                    g.fillRect(px + 9, py + 9, CELL - 18, CELL - 18);
                } else if ("dragon".equals(style)) {
                    g.setColor(withAlpha(new Color(0xFFE066), ghost ? 110 : 200));
                    g.fillRect(px + 10, py + 10, 10, 10);
                }
            }
        }
    }

    private void drawHead(Graphics2D g, int px, int py, Direction facing, Color headColor, String style, boolean shielded) {
        if (shielded) {
            g.setColor(new Color(80, 220, 255, 110));
            g.fillOval(px - 3, py - 3, CELL + 6, CELL + 6);
            g.setColor(new Color(140, 240, 255));
            g.drawOval(px - 3, py - 3, CELL + 6, CELL + 6);
        }

        g.setColor(headColor);
        g.fillRoundRect(px + 1, py + 1, CELL - 2, CELL - 2, 8, 8);
        g.setColor(headColor.darker());
        g.drawRoundRect(px + 1, py + 1, CELL - 2, CELL - 2, 8, 8);

        if ("dragon".equals(style)) {
            drawHorns(g, px, py, facing);
        }

        // Eyes oriented toward facing direction
        int[] e1 = eyePos(px, py, facing, -5);
        int[] e2 = eyePos(px, py, facing, 5);
        g.setColor(Color.WHITE);
        g.fillOval(e1[0] - 3, e1[1] - 3, 6, 6);
        g.fillOval(e2[0] - 3, e2[1] - 3, 6, 6);
        g.setColor(Color.BLACK);
        g.fillOval(e1[0] - 1 + facing.dx(), e1[1] - 1 + facing.dy(), 3, 3);
        g.fillOval(e2[0] - 1 + facing.dx(), e2[1] - 1 + facing.dy(), 3, 3);
    }

    private int[] eyePos(int px, int py, Direction facing, int sideOffset) {
        int cx = px + CELL / 2 + facing.dx() * 6;
        int cy = py + CELL / 2 + facing.dy() * 6;
        if (facing == Direction.LEFT || facing == Direction.RIGHT) {
            return new int[]{cx, cy + sideOffset};
        }
        return new int[]{cx + sideOffset, cy};
    }

    private void drawHorns(Graphics2D g, int px, int py, Direction facing) {
        g.setColor(new Color(0xFFE066));
        int cx = px + CELL / 2;
        int cy = py + CELL / 2;
        if (facing == Direction.RIGHT || facing == Direction.LEFT) {
            int back = -facing.dx() * 10;
            g.fillPolygon(new int[]{cx + back, cx, cx - facing.dx() * 4},
                    new int[]{py - 5, py + 3, py + 5}, 3);
            g.fillPolygon(new int[]{cx + back, cx, cx - facing.dx() * 4},
                    new int[]{py + CELL + 5, py + CELL - 3, py + CELL - 5}, 3);
        } else {
            int back = -facing.dy() * 10;
            g.fillPolygon(new int[]{px - 5, px + 3, px + 5},
                    new int[]{cy + back, cy, cy - facing.dy() * 4}, 3);
            g.fillPolygon(new int[]{px + CELL + 5, px + CELL - 3, px + CELL - 5},
                    new int[]{cy + back, cy, cy - facing.dy() * 4}, 3);
        }
    }

    private Color bodyColorA(String style, Theme theme) {
        return switch (style) {
            case "viper" -> new Color(0x52D1A0);
            case "python" -> new Color(0x9B6BFF);
            case "dragon" -> new Color(0xFF6B35);
            default -> new Color(theme.snakeBodyARgb());
        };
    }

    private Color bodyColorB(String style, Theme theme) {
        return switch (style) {
            case "viper" -> new Color(0x2F9E72);
            case "python" -> new Color(0x6D42C7);
            case "dragon" -> new Color(0xD9381E);
            default -> new Color(theme.snakeBodyBRgb());
        };
    }

    private Color headColor(String style, Theme theme) {
        return switch (style) {
            case "viper" -> new Color(0x7EF5C3);
            case "python" -> new Color(0xC29EFF);
            case "dragon" -> new Color(0xFFA62B);
            default -> new Color(theme.snakeHeadRgb());
        };
    }

    private Color withAlpha(Color c, int alpha) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha);
    }
}
