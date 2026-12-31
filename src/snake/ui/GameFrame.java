package snake.ui;

import snake.engine.GameEngine;
import snake.model.InputCommand;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BorderLayout;

/**
 * Main Swing window owning the single {@link Timer} that drives {@link GameEngine}
 * on the event-dispatch thread.
 */
public final class GameFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private final GameEngine engine;
    private final BoardPanel boardPanel;
    private final HudPanel topHud;
    private final HudPanel sideHud;
    private final Timer loopTimer;

    private int prevScore;
    private int prevMissionsDone;
    private String prevStageName;

    public static void launch(GameEngine engine) {
        SwingUtilities.invokeLater(() -> new GameFrame(engine).setVisible(true));
    }

    public GameFrame(GameEngine engine) {
        super(engine.isDemoMode() ? "Snake Evolution [DEMO]" : "Snake Evolution");
        this.engine = engine;
        this.boardPanel = new BoardPanel(engine);
        this.topHud = HudPanel.createTopBar(engine);
        this.sideHud = HudPanel.createSideStrip(engine);

        this.prevScore = engine.scoreBoard().score();
        this.prevMissionsDone = engine.currentMissions().completedCount();
        this.prevStageName = engine.stage().name();

        JPanel root = new JPanel(new BorderLayout());
        root.add(topHud, BorderLayout.NORTH);
        root.add(boardPanel, BorderLayout.CENTER);
        root.add(sideHud, BorderLayout.EAST);

        KeyMapper.install(root, engine.isDemoMode(), this::onCommand);

        setContentPane(root);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);

        this.loopTimer = new Timer(engine.tickDelayMs(), e -> onTick());
        this.loopTimer.start();
    }

    private void onCommand(InputCommand cmd) {
        engine.handleCommand(cmd);
        syncFeedback();
        loopTimer.setDelay(engine.tickDelayMs());
        repaint();
    }

    private void onTick() {
        engine.update();
        syncFeedback();
        boardPanel.stepAnimations();
        loopTimer.setDelay(engine.tickDelayMs());
        repaint();
    }

    private void syncFeedback() {
        int score = engine.scoreBoard().score();
        int done = engine.currentMissions().completedCount();
        String stageName = engine.stage().name();

        if (score > prevScore) {
            boardPanel.triggerPop(engine.snake().head());
        }
        if (done > prevMissionsDone) {
            boardPanel.triggerToast("Mission complete! +50 pts");
        }
        if (!stageName.equals(prevStageName)) {
            boardPanel.triggerBanner("EVOLVED: " + stageName.toUpperCase() + "!");
        }
        prevScore = score;
        prevMissionsDone = done;
        prevStageName = stageName;
    }
}
