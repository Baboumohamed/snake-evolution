package snake.ui;

import snake.engine.GameEngine;
import snake.mission.MissionComponent;
import snake.model.PowerUpType;
import snake.model.Theme;
import snake.state.stage.SnakeStage;

import javax.swing.JPanel;
import java.awt.*;
import java.util.Map;

/**
 * Provides both the 80 px top HUD bar and the 260 px right-side mission strip.
 * Mission rendering traverses {@link MissionComponent#children()} recursively
 * with zero {@code instanceof} checks.
 */
public final class HudPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    public static final int TOP_HEIGHT = 80;
    public static final int SIDE_WIDTH = 260;

    private final GameEngine engine;
    private final boolean sideMode;

    private HudPanel(GameEngine engine, boolean sideMode) {
        this.engine = engine;
        this.sideMode = sideMode;
        if (sideMode) {
            setPreferredSize(new Dimension(SIDE_WIDTH, BoardPanel.BOARD_HEIGHT));
        } else {
            setPreferredSize(new Dimension(BoardPanel.BOARD_WIDTH + SIDE_WIDTH, TOP_HEIGHT));
        }
    }

    public static HudPanel createTopBar(GameEngine engine) {
        return new HudPanel(engine, false);
    }

    public static HudPanel createSideStrip(GameEngine engine) {
        return new HudPanel(engine, true);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Theme theme = engine.theme();

        g.setColor(new Color(theme.panelBackgroundRgb()));
        g.fillRect(0, 0, getWidth(), getHeight());

        if (sideMode) {
            drawSideStrip(g, theme);
        } else {
            drawTopBar(g, theme);
        }
        g.dispose();
    }

    private void drawTopBar(Graphics2D g, Theme theme) {
        Color text = new Color(theme.textRgb());
        Color accent = new Color(theme.accentRgb());
        g.setColor(text);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        String worldLabel = "World " + (engine.worldIndex() + 1) + "/" + engine.totalWorlds()
                + ": " + engine.worldName() + (engine.isDemoMode() ? " [DEMO]" : "");
        g.drawString(worldLabel, 16, 28);

        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 15));
        g.drawString("Score: " + engine.scoreBoard().score(), 16, 56);
        g.drawString("Best: " + engine.scoreBoard().bestScore(), 160, 56);
        g.drawString("Len: " + engine.snake().length(), 290, 56);

        // Stage + evolution progress bar
        SnakeStage stage = engine.stage();
        int gp = engine.scoreBoard().growthPoints();
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        g.setColor(accent);
        g.drawString("Stage: " + stage.name() + " (" + stage.pointPercent() + "%)", 420, 28);

        int barX = 420, barY = 39, barW = 240, barH = 18;
        g.setColor(new Color(45, 55, 72));
        g.fillRoundRect(barX, barY, barW, barH, 8, 8);
        double ratio = stage.nextThreshold() < 0 ? 1.0
                : Math.min(1.0, Math.max(0.0,
                (double) (gp - stage.threshold()) / (stage.nextThreshold() - stage.threshold())));
        g.setColor(accent);
        g.fillRoundRect(barX, barY, (int) (barW * ratio), barH, 8, 8);
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 11));
        String gpText = stage.nextThreshold() < 0 ? gp + " GP (MAX)" : gp + "/" + stage.nextThreshold() + " GP";
        g.drawString(gpText, barX + 75, barY + 13);

        // Active effects summary on the right
        g.setColor(text);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        g.drawString("Active Effects:", 700, 26);
        g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        int ex = 700;
        Map<PowerUpType, Long> snapshot = engine.activeEffects().snapshot();
        if (snapshot.isEmpty() && engine.graceRemainingMs() <= 0) {
            g.setColor(text.darker());
            g.drawString("None", ex, 50);
        } else {
            g.setColor(accent);
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<PowerUpType, Long> entry : snapshot.entrySet()) {
                if (!sb.isEmpty()) sb.append("  ");
                sb.append(entry.getKey().name());
                if (entry.getKey().isTimed()) {
                    sb.append(" ").append(String.format("%.1fs", entry.getValue() / 1000.0));
                }
            }
            if (engine.graceRemainingMs() > 0) {
                if (!sb.isEmpty()) sb.append("  ");
                sb.append("GRACE ").append(String.format("%.1fs", engine.graceRemainingMs() / 1000.0));
            }
            g.drawString(sb.toString(), ex, 50);
        }
    }

    private void drawSideStrip(Graphics2D g, Theme theme) {
        Color text = new Color(theme.textRgb());
        Color accent = new Color(theme.accentRgb());
        g.setColor(accent);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        g.drawString("MISSIONS", 16, 30);

        g.setColor(text.darker());
        g.drawLine(16, 40, SIDE_WIDTH - 16, 40);

        drawMissionNode(g, engine.currentMissions(), 16, 66, 0, text, accent);

        int footY = BoardPanel.BOARD_HEIGHT - 68;
        g.setColor(text.darker());
        g.drawLine(16, footY - 14, SIDE_WIDTH - 16, footY - 14);
        g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        g.setColor(text);
        g.drawString("Clock: " + (engine.gameClockMs() / 1000) + " s", 16, footY + 6);
        g.drawString("Tick:  " + engine.tickDelayMs() + " ms", 16, footY + 26);
        if (engine.isDemoMode()) {
            g.setColor(new Color(0xFFD32A));
            g.drawString("Keys: 1-3 World | F1-F4 Stage", 16, footY + 48);
        }
    }

    /** Recursively draws any {@link MissionComponent} node without instanceof. */
    private int drawMissionNode(Graphics2D g, MissionComponent node, int x, int y, int depth, Color text, Color accent) {
        boolean done = node.isComplete();
        String marker = done ? "[x] " : "[ ] ";
        g.setColor(done ? accent : text);
        g.setFont(new Font(Font.SANS_SERIF, depth == 0 ? Font.BOLD : Font.PLAIN, depth == 0 ? 14 : 13));
        g.drawString(marker + node.title(), x + depth * 12, y);
        g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        String prog = node.progressText();
        int progX = SIDE_WIDTH - 16 - g.getFontMetrics().stringWidth(prog);
        g.drawString(prog, progX, y);
        int nextY = y + (depth == 0 ? 28 : 26);
        for (MissionComponent child : node.children()) {
            nextY = drawMissionNode(g, child, x, nextY, depth + 1, text, accent);
        }
        return nextY;
    }
}
