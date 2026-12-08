package ui;

import animation.AnimationManager;
import audio.SoundManager;
import controller.ChessView;
import controller.GameController;
import graphics.BoardTheme;
import graphics.ImagePieceRenderer;
import graphics.PieceRenderer;
import graphics.VectorPieceRenderer;
import logic.Game;
import logic.GameListener;
import logic.ChessAi;
import puzzle.ChessPuzzle;
import puzzle.PuzzleManager;
import logic.MoveRecord;
import model.PieceColor;
import model.PieceType;
import profile.PlayerStats;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FlowLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Optional;

/**
 * Cửa sổ chính - nơi "lắp ráp" các thành phần (Composition Root):
 * tạo Game, AnimationManager, SoundManager, Controller và các panel giao diện,
 * nối chúng với nhau và đăng ký phím tắt.
 *
 * Giao diện có 2 màn hình (CardLayout): MENU (StartScreen) và GAME (bàn cờ + bảng bên phải).
 */
public class ChessFrame extends JFrame implements ChessView, SidePanel.Actions, GameListener {

    private static final Color GOLD = new Color(0xD4AF37);

    private final GameController controller;
    private final ChessPanel boardPanel;
    private final SidePanel sidePanel;
    private final SoundManager sounds;
    private final CardLayout cards = new CardLayout();
    private final JPanel cardHost = new JPanel(cards);
    private JButton puzzleHintButton;
    private NewGameDialog.Settings settings =
            new NewGameDialog.Settings("White", "Black", BoardTheme.AURUM_MARBLE, false, true, 0);
    private String activeMode = "LOCAL";
    private ChessAi activeAi;
    private boolean aiThinking;
    private SwingWorker<String, Void> aiWorker;
    private final PuzzleManager puzzleManager = new PuzzleManager();
    private int puzzleIndex;
    private final PlayerStats profileStats = new PlayerStats();
    private boolean resultRecorded;

    public ChessFrame() {
        super("Chess_Team8 — Java OOP");
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        PieceRenderer renderer = createPieceRenderer();
        sounds = new SoundManager();
        Game game = new Game();

        // Panel cần AnimationManager và ngược lại (để repaint) -> dùng holder
        ChessPanel[] panelRef = new ChessPanel[1];
        AnimationManager animations = new AnimationManager(() -> {
            if (panelRef[0] != null) {
                panelRef[0].repaint();
            }
        });
        controller = new GameController(game, animations, sounds);
        boardPanel = new ChessPanel(controller, renderer, animations);
        panelRef[0] = boardPanel;
        sidePanel = new SidePanel(controller, renderer, this);
        controller.setView(this);
        game.addListener(this); // Observer: Game báo thay đổi -> cập nhật bảng thông tin

        // Màn hình GAME: thanh Menu ở trên, bàn cờ ở giữa, bảng thông tin bên phải
        JPanel gameUi = new JPanel(new BorderLayout());
        gameUi.setBackground(UiColors.BACKGROUND);
        gameUi.add(createTopBar(), BorderLayout.NORTH);
        gameUi.add(boardPanel, BorderLayout.CENTER);
        gameUi.add(sidePanel, BorderLayout.EAST);

        // Màn hình MENU
        StartScreen menu = new StartScreen(renderer, settings, this::startGame, this::dispose, this::showProfile);

        cardHost.add(menu, "MENU");
        cardHost.add(gameUi, "GAME");
        setContentPane(cardHost);
        cards.show(cardHost, "MENU"); // trang đầu tiên là menu

        installKeyBindings(gameUi);
        setIconImages(createIcons(renderer));
        setMinimumSize(new Dimension(900, 640));
        setSize(new Dimension(1180, 820));
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                sounds.shutdown();
            }
        });
    }

    private void showProfile() {
        PlayerProfileDialog.show(this, profileStats);
    }

    /** Thanh phía trên màn hình game: nút quay về menu. */
    private JPanel createTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UiColors.BACKGROUND);
        bar.setBorder(new EmptyBorder(6, 10, 0, 10));

        JButton analysis = new JButton("✦  Analysis");
        analysis.setFocusable(false); analysis.setForeground(new Color(0xE8CE91));
        analysis.setBackground(new Color(0x20243A)); analysis.setFont(new Font("SansSerif", Font.BOLD, 12));
        analysis.setBorder(new EmptyBorder(7, 14, 7, 14));
        analysis.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        analysis.addActionListener(e -> GameAnalysisDialog.show(this, controller.getGame().getHistory()));

        JButton back = new JButton("←  Menu");
        back.setToolTipText("Quay về menu (Ctrl+H)");
        back.setFocusable(false);
        back.setContentAreaFilled(false);
        back.setBorderPainted(false);
        back.setOpaque(true);
        back.setBackground(new Color(0x2A2A35));
        back.setForeground(GOLD);
        back.setFont(new Font("SansSerif", Font.BOLD, 14));
        back.setBorder(new EmptyBorder(7, 16, 7, 16));
        back.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        back.addActionListener(e -> showMenu());
        back.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                back.setBackground(new Color(0x3A3A48));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                back.setBackground(new Color(0x2A2A35));
            }
        });

        JLabel title = new JLabel("CHESS_TEAM8", JLabel.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 18));
        title.setForeground(new Color(0xA8A8B4));

        // Panel phụ để nút không bị kéo giãn hết chiều ngang
        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);
        JPanel leftButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0)); leftButtons.setOpaque(false);
        leftButtons.add(back); leftButtons.add(analysis);
        left.add(leftButtons, BorderLayout.WEST);

        bar.add(left, BorderLayout.WEST);
        bar.add(title, BorderLayout.CENTER);
        puzzleHintButton = new JButton("✦  Hint");
        puzzleHintButton.setFocusable(false);
        puzzleHintButton.setVisible(false);
        puzzleHintButton.setForeground(GOLD);
        puzzleHintButton.setBackground(new Color(0x2A2A35));
        puzzleHintButton.setFont(new Font("SansSerif", Font.BOLD, 13));
        puzzleHintButton.setBorder(new EmptyBorder(7, 16, 7, 16));
        puzzleHintButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        puzzleHintButton.addActionListener(e -> showPuzzleHint());
        bar.add(puzzleHintButton, BorderLayout.EAST);
        return bar;
    }

    /** Dùng ảnh PNG nếu có đủ trong resources/images, nếu không vẽ vector. */
    private static PieceRenderer createPieceRenderer() {
        VectorPieceRenderer vector = new VectorPieceRenderer();
        ImagePieceRenderer images = new ImagePieceRenderer(vector);
        return images.hasAnyImage() ? images : vector;
    }

    private static List<Image> createIcons(PieceRenderer renderer) {
        int[] sizes = {16, 32, 48, 64, 128};
        java.util.ArrayList<Image> icons = new java.util.ArrayList<>();
        for (int s : sizes) {
            BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
            java.awt.Graphics2D g = img.createGraphics();
            renderer.draw(g, PieceType.KING, PieceColor.BLACK, s / 2.0, s / 2.0, s);
            g.dispose();
            icons.add(img);
        }
        return icons;
    }

    private void installKeyBindings(JComponent root) {
        InputMap in = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = root.getActionMap();
        bind(in, am, KeyStroke.getKeyStroke(KeyEvent.VK_Z, java.awt.event.InputEvent.CTRL_DOWN_MASK), "undo", this::undo);
        bind(in, am, KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "undo2", this::undo);
        bind(in, am, KeyStroke.getKeyStroke(KeyEvent.VK_N, java.awt.event.InputEvent.CTRL_DOWN_MASK), "new", this::newGame);
        bind(in, am, KeyStroke.getKeyStroke(KeyEvent.VK_R, java.awt.event.InputEvent.CTRL_DOWN_MASK), "restart", this::restart);
        bind(in, am, KeyStroke.getKeyStroke(KeyEvent.VK_H, java.awt.event.InputEvent.CTRL_DOWN_MASK), "menu", this::showMenu);
        bind(in, am, KeyStroke.getKeyStroke(KeyEvent.VK_F, 0), "flip", controller::flipBoard);
        bind(in, am, KeyStroke.getKeyStroke(KeyEvent.VK_M, 0), "mute", controller::toggleSound);
        bind(in, am, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancel", () -> {
            controller.cancelPromotion();
            controller.onPress(null, -1, -1);
        });
    }

    private static void bind(InputMap in, ActionMap am, KeyStroke key, String name, Runnable action) {
        in.put(key, name);
        am.put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }

    // ------------------------------------------------------------------ chuyển màn hình

    /** Người chơi chọn chế độ ở menu: áp dụng thiết lập, sang bàn cờ và bắt đầu ván mới. */
    private void startGame(NewGameDialog.Settings s) {
        stopAiSearch();
        resultRecorded = false;
        applySettings(s);
        cards.show(cardHost, "GAME");
        activeMode = s.mode;
        if (puzzleHintButton != null) puzzleHintButton.setVisible("PUZZLE".equals(activeMode));
        aiThinking = false;
        activeAi = isAiMode() ? new ChessAi(PieceColor.BLACK, "RANKED".equals(activeMode) ? profileStats.getRankedAiDepth() : s.aiDepth) : null;
        if ("PUZZLE".equals(activeMode)) {
            puzzleIndex = 0;
            loadCurrentPuzzle();
        } else {
            // Đợi bố cục bàn cờ xong rồi mới chạy intro + âm thanh khởi đầu
            SwingUtilities.invokeLater(controller::newGame);
        }
    }

    /** Quay về menu (hỏi xác nhận nếu ván đang dở). */
    public void showMenu() {
        if (controller.getGame().canUndo()) {
            int choice = JOptionPane.showConfirmDialog(this,
                    "Quay về menu? Ván hiện tại sẽ bị mất.",
                    "Menu", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (choice != JOptionPane.OK_OPTION) {
                return;
            }
        }
        stopAiSearch();
        activeMode = "LOCAL";
        activeAi = null;
        if (puzzleHintButton != null) puzzleHintButton.setVisible(false);
        cards.show(cardHost, "MENU");
    }

    /** Áp dụng thiết lập (tên, theme, hướng bàn, giờ, âm thanh) lên giao diện và controller. */
    private void applySettings(NewGameDialog.Settings s) {
        settings = s;
        sidePanel.setPlayerNames(s.whiteName, s.blackName);
        if (boardPanel.getTheme() != s.theme) {
            boardPanel.setTheme(s.theme);
        }
        controller.setFlipped(s.blackAtBottom);
        controller.setTimeControl(s.timeMinutes);
        if (controller.isSoundEnabled() != s.sound) {
            controller.toggleSound();
        }
    }

    // ------------------------------------------------------------------ SidePanel.Actions

    @Override
    public void newGame() {
        NewGameDialog.show(this, settings).ifPresent(s -> {
            stopAiSearch();
            resultRecorded = false;
            applySettings(s);
            activeMode = s.mode;
            if (puzzleHintButton != null) puzzleHintButton.setVisible("PUZZLE".equals(activeMode));
            activeAi = isAiMode() ? new ChessAi(PieceColor.BLACK, "RANKED".equals(activeMode) ? profileStats.getRankedAiDepth() : s.aiDepth) : null;
            if ("PUZZLE".equals(activeMode)) {
                puzzleIndex = 0;
                loadCurrentPuzzle();
            } else {
                controller.newGame();
            }
        });
    }

    @Override
    public void undo() {
        if (isAiMode()) {
            stopAiSearch();
            // Rewind the AI reply and the player's preceding move as one human turn.
            if (controller.getGame().canUndo()) controller.undo();
            if (controller.getGame().canUndo()) controller.undo();
        } else if ("PUZZLE".equals(activeMode)) {
            loadCurrentPuzzle();
        } else {
            controller.undo();
        }
    }

    @Override
    public void restart() {
        if (controller.getGame().canUndo()) {
            int choice = JOptionPane.showConfirmDialog(this,
                    "Restart the current game? All moves will be lost.",
                    "Restart", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (choice != JOptionPane.OK_OPTION) {
                return;
            }
        }
        stopAiSearch();
        resultRecorded = false;
        if ("PUZZLE".equals(activeMode)) {
            loadCurrentPuzzle();
        } else {
            controller.newGame();
        }
    }

    // ------------------------------------------------------------------ ChessView

    @Override
    public void repaintBoard() {
        boardPanel.repaint();
    }

    @Override
    public void refreshInfo() {
        sidePanel.refresh();
    }

    // ------------------------------------------------------------------ GameListener

    @Override
    public void onTimeExpired(PieceColor loser) {
        PieceColor winner = loser == PieceColor.WHITE ? PieceColor.BLACK : PieceColor.WHITE;
        if (!"PUZZLE".equals(activeMode)) showMatchResult(winner, false, true);
        refreshInfo();
    }

    @Override
    public void onMoveMade(MoveRecord record) {
        sidePanel.refresh();
        if ("PUZZLE".equals(activeMode)) {
            handlePuzzleMove(record);
        } else if (controller.getGame().isGameOver()) {
            showMatchResult(controller.getGame().getWinner().orElse(null),
                    controller.getGame().getStatus().isDraw(), false);
        } else if (isAiMode()) {
            maybeStartAiTurn();
        }
    }

    /** Records a completed match once and opens the animated fantasy result screen. */
    private void showMatchResult(PieceColor winner, boolean draw, boolean timedOut) {
        if (resultRecorded || "PUZZLE".equals(activeMode)) return;
        resultRecorded = true;
        boolean againstAi = isAiMode();
        int rankedDelta = 0;
        if ("RANKED".equals(activeMode)) rankedDelta = profileStats.recordRankedResult(draw, !draw && winner == PieceColor.WHITE, profileStats.getRating() + 100);
        boolean whiteWon = winner == PieceColor.WHITE;
        profileStats.recordGame(draw, whiteWon, againstAi);

        String headline;
        String subtitle;
        boolean victory = againstAi && !draw && whiteWon;
        if (draw) {
            headline = "A HONORABLE DRAW";
            subtitle = timedOut ? "The clock has decided the battle." : "Neither side could claim the throne.";
        } else if (againstAi) {
            headline = victory ? "VICTORY!" : "DEFEAT";
            subtitle = victory ? "You have defeated Chess_Team8 AI." : "Chess_Team8 AI claims this match. Train and return.";
            if ("RANKED".equals(activeMode)) subtitle += "  Rating " + (rankedDelta >= 0 ? "+" : "") + rankedDelta + " · " + profileStats.getRating() + " RP";
        } else {
            String winnerName = whiteWon ? settings.whiteName : settings.blackName;
            headline = winnerName.toUpperCase() + " WINS";
            subtitle = timedOut ? "Victory by timeout." : "The final move decides the kingdom.";
            victory = true;
        }

        final String resultHeadline = headline;
        final String resultSubtitle = subtitle;
        final boolean playerVictory = victory;
        // Let the controller finish adding the final move/checkmate animations first.
        SwingUtilities.invokeLater(() -> GameResultDialog.show(this, resultHeadline, resultSubtitle,
                playerVictory, profileStats,
                () -> {
                    resultRecorded = false;
                    stopAiSearch();
                    controller.newGame();
                },
                () -> {
                    stopAiSearch();
                    activeMode = "LOCAL";
                    activeAi = null;
                    if (puzzleHintButton != null) puzzleHintButton.setVisible(false);
                    cards.show(cardHost, "MENU");
                }));
    }

    private boolean isAiMode() { return "AI".equals(activeMode) || "RANKED".equals(activeMode); }

    private void maybeStartAiTurn() {
        if (!isAiMode() || activeAi == null || aiThinking
                || controller.getGame().isGameOver()
                || controller.getGame().getTurn() != PieceColor.BLACK) return;
        aiThinking = true;
        setTitle("Chess_Team8 — AI is thinking...");
        final String fen = controller.getGame().toFen();
        final ChessAi engine = activeAi;
        aiWorker = new SwingWorker<String, Void>() {
            @Override protected String doInBackground() {
                return engine.chooseMove(fen).orElse(null);
            }
            @Override protected void done() {
                if (isCancelled()) return;
                aiThinking = false;
                aiWorker = null;
                setTitle("Chess_Team8 — Java OOP");
                try {
                    String uci = get();
                    if (uci != null && !controller.playUci(uci)) {
                        JOptionPane.showMessageDialog(ChessFrame.this,
                                "AI returned a move that is no longer legal. Please restart the game.",
                                "AI error", JOptionPane.WARNING_MESSAGE);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(ChessFrame.this,
                            "Could not calculate the computer move: " + ex.getMessage(),
                            "AI error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        aiWorker.execute();
    }

    private void stopAiSearch() {
        if (aiWorker != null) {
            aiWorker.cancel(true);
            aiWorker = null;
        }
        aiThinking = false;
    }

    private void showPuzzleHint() {
        if (!"PUZZLE".equals(activeMode) || puzzleManager.getPuzzles().isEmpty()) return;
        ChessPuzzle puzzle = puzzleManager.getPuzzles().get(puzzleIndex);
        JOptionPane.showMessageDialog(this, puzzle.getHint(), "Puzzle hint", JOptionPane.INFORMATION_MESSAGE);
    }

    private void loadCurrentPuzzle() {
        List<ChessPuzzle> puzzles = puzzleManager.getPuzzles();
        if (puzzles.isEmpty()) return;
        if (puzzleIndex >= puzzles.size()) puzzleIndex = 0;
        ChessPuzzle puzzle = puzzles.get(puzzleIndex);
        controller.loadPosition(puzzle.getFen());
        setTitle("Chess_Team8 — Puzzle Arena · " + (puzzleIndex + 1) + "/" + puzzles.size());
        // Keep the board visible: the puzzle title and hint live in the title bar / Hint control,
        // rather than interrupting every challenge with a plain white modal message.
        if (puzzleHintButton != null) {
            puzzleHintButton.setToolTipText(puzzle.getTitle() + " · Rating " + puzzle.getRating() + " · " + puzzle.getHint());
        }
    }

    private void handlePuzzleMove(MoveRecord record) {
        ChessPuzzle puzzle = puzzleManager.getPuzzles().get(puzzleIndex);
        String played = record.getMove().toUci();
        if (puzzleManager.isCorrect(puzzle, played)) {
            profileStats.recordPuzzleSolved();
            int cleared = puzzleIndex + 1;
            int total = puzzleManager.getPuzzles().size();
            PuzzleSuccessDialog.show(this, puzzle.getTitle(), puzzle.getExplanation(), cleared, total, () -> {
                puzzleIndex++;
                if (puzzleIndex >= total) puzzleIndex = 0;
                loadCurrentPuzzle();
            });
        } else {
            JOptionPane.showMessageDialog(this,
                    "Not quite. Try again.\n\nHint: " + puzzle.getHint(),
                    "Try again", JOptionPane.INFORMATION_MESSAGE);
            controller.loadPosition(puzzle.getFen());
        }
    }

    @Override
    public void onMoveUndone(MoveRecord record) {
        sidePanel.refresh();
    }

    @Override
    public void onGameReset() {
        sidePanel.refresh();
    }

    // ------------------------------------------------------------------ cho test / demo

    public GameController getController() {
        return controller;
    }

    public ChessPanel getBoardPanel() {
        return boardPanel;
    }
}
