package snake.ui;

import snake.engine.GameEngine;
import snake.model.*;
import snake.state.game.ScreenId;

import javax.swing.JPanel;
import java.awt.*;
import java.awt.geom.Ellipse2D;

/**
 * Renders the 900x600 game board, items (with 2 s expiration blink), small
 * visual animations (eat pop, evolution banner, mission toast), and screen overlays.
 */
public final class BoardPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    public static final int CELL_SIZE = 30;
    public static final int BOARD_WIDTH = LevelLayout.DEFAULT_WIDTH * CELL_SIZE;
    public static final int BOARD_HEIGHT = LevelLayout.DEFAULT_HEIGHT * CELL_SIZE;
    private static final long BLINK_THRESHOLD_MS = 2_000L;

    private final GameEngine engine;
    private final SnakeRenderer snakeRenderer = new SnakeRenderer();

    private Cell popCell;
    private int popFrames;
    private String bannerText;
    private int bannerFrames;
    private String toastText;
    private int toastFrames;

    public BoardPanel(GameEngine engine) {
        this.engine = engine;
        setPreferredSize(new Dimension(BOARD_WIDTH, BOARD_HEIGHT));
        setFocusable(true);
    }

    public void triggerPop(Cell cell) {
        this.popCell = cell;
        this.popFrames = 4;
    }

    public void triggerBanner(String text) {
        this.bannerText = text;
        this.bannerFrames = 14;
    }

    public void triggerToast(String text) {
        this.toastText = text;
        this.toastFrames = 14;
    }

    public void stepAnimations() {
        if (popFrames > 0) popFrames--;
        if (bannerFrames > 0) bannerFrames--;
        if (toastFrames > 0) toastFrames--;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Theme theme = engine.theme();
        drawBackgroundAndGrid(g, theme);
        drawObstacles(g, theme);
        drawApples(g);
        drawPowerUp(g);
        snakeRenderer.draw(g, engine.snake(), engine.stage(), theme,
                engine.abilities().canPassSelf(), engine.abilities().hasShield());
        drawAnimations(g);
        drawOverlayIfNeeded(g);
        g.dispose();
    }

    private void drawBackgroundAndGrid(Graphics2D g, Theme theme) {
        g.setColor(new Color(theme.backgroundRgb()));
        g.fillRect(0, 0, BOARD_WIDTH, BOARD_HEIGHT);
        g.setColor(new Color(theme.gridLineRgb()));
        for (int x = 0; x <= LevelLayout.DEFAULT_WIDTH; x++) {
            g.drawLine(x * CELL_SIZE, 0, x * CELL_SIZE, BOARD_HEIGHT);
        }
        for (int y = 0; y <= LevelLayout.DEFAULT_HEIGHT; y++) {
            g.drawLine(0, y * CELL_SIZE, BOARD_WIDTH, y * CELL_SIZE);
        }
    }

    private void drawObstacles(Graphics2D g, Theme theme) {
        Color rock = new Color(theme.rockRgb());
        Color crate = new Color(theme.crateRgb());
        for (Obstacle obs : engine.layout().obstacles()) {
            int px = obs.cell().x() * CELL_SIZE;
            int py = obs.cell().y() * CELL_SIZE;
            if (obs.type() == ObstacleType.ROCK) {
                g.setColor(rock);
                g.fillRoundRect(px + 2, py + 2, CELL_SIZE - 4, CELL_SIZE - 4, 6, 6);
                g.setColor(rock.brighter());
                g.drawLine(px + 4, py + 4, px + CELL_SIZE - 5, py + 4);
                g.setColor(rock.darker());
                g.drawRoundRect(px + 2, py + 2, CELL_SIZE - 4, CELL_SIZE - 4, 6, 6);
            } else {
                g.setColor(crate);
                g.fillRect(px + 3, py + 3, CELL_SIZE - 6, CELL_SIZE - 6);
                g.setColor(crate.darker());
                g.drawRect(px + 3, py + 3, CELL_SIZE - 6, CELL_SIZE - 6);
                g.drawLine(px + 3, py + 3, px + CELL_SIZE - 4, py + CELL_SIZE - 4);
                g.drawLine(px + CELL_SIZE - 4, py + 3, px + 3, py + CELL_SIZE - 4);
            }
        }
    }

    private void drawApples(Graphics2D g) {
        for (Apple apple : engine.apples()) {
            if (shouldBlinkOut(apple.expires(), apple.remainingMs())) continue;
            int px = apple.cell().x() * CELL_SIZE;
            int py = apple.cell().y() * CELL_SIZE;
            switch (apple.type()) {
                case RED -> {
                    g.setColor(new Color(0xFF4757));
                    g.fill(new Ellipse2D.Double(px + 5, py + 6, 20, 19));
                    g.setColor(new Color(0x7BED9F));
                    g.fillOval(px + 14, py + 2, 7, 5);
                }
                case GOLDEN -> {
                    g.setColor(new Color(0xFFD32A));
                    g.fill(new Ellipse2D.Double(px + 4, py + 5, 22, 20));
                    g.setColor(new Color(0xFFF6C2));
                    g.drawOval(px + 4, py + 5, 22, 20);
                    g.fillOval(px + 9, py + 9, 5, 5);
                }
                case ROTTEN -> {
                    g.setColor(new Color(0x7D5A50));
                    g.fill(new Ellipse2D.Double(px + 5, py + 6, 20, 19));
                    g.setColor(new Color(0x3D2C2E));
                    g.fillOval(px + 9, py + 11, 4, 4);
                    g.fillOval(px + 16, py + 15, 5, 5);
                }
            }
        }
    }

    private void drawPowerUp(Graphics2D g) {
        PowerUp p = engine.powerUp();
        if (p == null || shouldBlinkOut(true, p.remainingMs())) return;
        int px = p.cell().x() * CELL_SIZE;
        int py = p.cell().y() * CELL_SIZE;
        int cx = px + CELL_SIZE / 2;
        int cy = py + CELL_SIZE / 2;

        switch (p.type()) {
            case SPEED -> {
                g.setColor(new Color(0x00D2D3));
                g.fillPolygon(new int[]{cx, px + 24, cx, px + 6}, new int[]{py + 3, cy, py + 27, cy}, 4);
            }
            case SLOW -> {
                g.setColor(new Color(0x54A0FF));
                g.fillRoundRect(px + 5, py + 5, 20, 20, 10, 10);
                g.setColor(Color.WHITE);
                g.drawLine(cx, py + 8, cx, cy);
                g.drawLine(cx, cy, cx + 5, cy + 3);
            }
            case SHIELD -> {
                g.setColor(new Color(0x48DBFB));
                g.fillPolygon(new int[]{cx, px + 25, px + 21, cx, px + 9, px + 5},
                        new int[]{py + 3, py + 9, py + 21, py + 27, py + 21, py + 9}, 6);
            }
            case GHOST -> {
                g.setColor(new Color(0xEAEAEA));
                g.fillOval(px + 6, py + 4, 18, 18);
                g.fillRect(px + 6, py + 13, 18, 12);
                g.setColor(Color.BLACK);
                g.fillOval(px + 10, py + 11, 3, 4);
                g.fillOval(px + 17, py + 11, 3, 4);
            }
            case DOUBLER -> {
                g.setColor(new Color(0xFF9F43));
                g.fillOval(px + 4, py + 4, 22, 22);
                g.setColor(Color.BLACK);
                g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
                g.drawString("2x", px + 8, py + 19);
            }
        }
    }

    private boolean shouldBlinkOut(boolean expires, long remainingMs) {
        return expires && remainingMs <= BLINK_THRESHOLD_MS && (remainingMs / 160L) % 2L == 1L;
    }

    private void drawAnimations(Graphics2D g) {
        if (popFrames > 0 && popCell != null) {
            int radius = (5 - popFrames) * 5 + 8;
            int cx = popCell.x() * CELL_SIZE + CELL_SIZE / 2;
            int cy = popCell.y() * CELL_SIZE + CELL_SIZE / 2;
            g.setColor(new Color(255, 255, 255, popFrames * 55));
            g.drawOval(cx - radius, cy - radius, radius * 2, radius * 2);
        }
        if (bannerFrames > 0 && bannerText != null) {
            g.setColor(new Color(0, 0, 0, 170));
            g.fillRoundRect(BOARD_WIDTH / 2 - 190, 26, 380, 44, 12, 12);
            g.setColor(new Color(0xFFD32A));
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
            drawCentered(g, bannerText, 55);
        }
        if (toastFrames > 0 && toastText != null) {
            g.setColor(new Color(20, 160, 90, 210));
            g.fillRoundRect(BOARD_WIDTH / 2 - 170, BOARD_HEIGHT - 54, 340, 34, 10, 10);
            g.setColor(Color.WHITE);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
            drawCentered(g, toastText, BOARD_HEIGHT - 32);
        }
    }

    private void drawOverlayIfNeeded(Graphics2D g) {
        ScreenId screen = engine.screen();
        if (screen == ScreenId.PLAYING && engine.isWaitingForStart()) {
            g.setColor(new Color(0, 0, 0, 130));
            g.fillRoundRect(BOARD_WIDTH / 2 - 180, BOARD_HEIGHT / 2 - 28, 360, 56, 12, 12);
            g.setColor(Color.WHITE);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
            drawCentered(g, "Press an arrow to start", BOARD_HEIGHT / 2 + 7);
            return;
        }
        if (screen == ScreenId.PLAYING) return;

        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(0, 0, BOARD_WIDTH, BOARD_HEIGHT);
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 34));

        switch (screen) {
            case MENU -> {
                drawCentered(g, "SNAKE EVOLUTION", 200);
                g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 18));
                drawCentered(g, "Press ENTER to start", 260);
                drawCentered(g, "Move: Arrows / WASD / ZQSD   Pause: P or Esc", 310);
                if (engine.isDemoMode()) {
                    g.setColor(new Color(0xFFD32A));
                    drawCentered(g, "DEMO: 1-3 Worlds   F1-F4 Stages (best score not saved)", 360);
                }
            }
            case PAUSED -> {
                drawCentered(g, "PAUSED", 260);
                g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 18));
                drawCentered(g, "Press P or Esc to resume", 310);
            }
            case WORLD_COMPLETE -> {
                drawCentered(g, "WORLD COMPLETE!", 220);
                g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 20));
                drawCentered(g, engine.worldName() + " — Missions: "
                        + engine.lastWorldCompletedCount() + "/" + engine.lastWorldTotalCount(), 275);
                drawCentered(g, "Score: " + engine.scoreBoard().score(), 310);
                drawCentered(g, "Press ENTER for next world", 365);
            }
            case GAME_OVER -> {
                g.setColor(new Color(0xFF6B6B));
                drawCentered(g, "GAME OVER", 230);
                g.setColor(Color.WHITE);
                g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 20));
                drawCentered(g, "Score: " + engine.scoreBoard().score()
                        + "   Best: " + engine.scoreBoard().bestScore(), 285);
                drawCentered(g, "Press R to retry world   M for menu", 340);
            }
            case VICTORY -> {
                g.setColor(new Color(0xFFD32A));
                drawCentered(g, "VICTORY!", 215);
                g.setColor(Color.WHITE);
                g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 20));
                drawCentered(g, "Campaign missions: " + engine.campaignMissions().completedCount()
                        + "/" + engine.campaignMissions().totalCount(), 275);
                drawCentered(g, "Final score: " + engine.scoreBoard().score()
                        + "   Best: " + engine.scoreBoard().bestScore(), 315);
                drawCentered(g, "Press M to return to menu", 370);
            }
            default -> {}
        }
    }

    private void drawCentered(Graphics2D g, String text, int y) {
        FontMetrics fm = g.getFontMetrics();
        int x = (BOARD_WIDTH - fm.stringWidth(text)) / 2;
        g.drawString(text, x, y);
    }
}
