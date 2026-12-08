package ui;

import controller.GameController;
import graphics.PieceRenderer;
import graphics.UiFonts;
import logic.Game;
import model.PieceColor;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;

/**
 * Bảng bên phải: tiêu đề, thẻ hai người chơi, trạng thái ván, lịch sử nước đi
 * và các nút điều khiển. Chỉ ĐỌC dữ liệu từ Game; mọi hành động được chuyển cho Controller
 * hoặc cho {@link ChessFrame} (với các hành động cần hộp thoại).
 */
public class SidePanel extends JPanel {

    /** Các hành động cần cửa sổ chính xử lý (vì có hộp thoại). */
    public interface Actions {
        void newGame();

        void restart();

        void undo();
    }

    private final GameController controller;
    private final PlayerCard whiteCard;
    private final PlayerCard blackCard;
    private final StatusIndicator status = new StatusIndicator();
    private final MoveHistoryPanel history = new MoveHistoryPanel();
    private final ModernButton undoButton = new ModernButton("Undo", ModernButton.Style.SECONDARY);
    private final ModernButton soundButton = new ModernButton("Sound: On", ModernButton.Style.SECONDARY);
    private final JPanel cardsTop = transparentBox();
    private final JPanel cardsBottom = transparentBox();

    public SidePanel(GameController controller, PieceRenderer renderer, Actions actions) {
        this.controller = controller;
        this.whiteCard = new PlayerCard(PieceColor.WHITE, renderer);
        this.blackCard = new PlayerCard(PieceColor.BLACK, renderer);

        setOpaque(true);
        setBackground(UiColors.PANEL);
        setPreferredSize(new Dimension(340, 700));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, UiColors.BORDER),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        add(new Header());
        add(Box.createVerticalStrut(14));
        add(cardsTop);
        add(Box.createVerticalStrut(10));
        add(status);
        add(Box.createVerticalStrut(12));
        history.setAlignmentX(Component.LEFT_ALIGNMENT);
        history.setPreferredSize(new Dimension(300, 200));
        add(history);
        add(Box.createVerticalStrut(12));
        add(cardsBottom);
        add(Box.createVerticalStrut(14));

        ModernButton newGame = new ModernButton("New Game", ModernButton.Style.PRIMARY);
        ModernButton restart = new ModernButton("Restart", ModernButton.Style.SECONDARY);
        ModernButton flip = new ModernButton("Flip Board", ModernButton.Style.SECONDARY);
        newGame.addActionListener(e -> actions.newGame());
        restart.addActionListener(e -> actions.restart());
        undoButton.addActionListener(e -> actions.undo());
        flip.addActionListener(e -> controller.flipBoard());
        soundButton.addActionListener(e -> controller.toggleSound());
        newGame.setToolTipText("Start a new game with new settings (Ctrl+N)");
        restart.setToolTipText("Restart the current game (Ctrl+R)");
        undoButton.setToolTipText("Take back the last move (Ctrl+Z)");
        flip.setToolTipText("Flip the board (F)");
        soundButton.setToolTipText("Toggle sound effects (M)");

        JPanel row1 = buttonRow(3);
        row1.add(newGame);
        row1.add(undoButton);
        row1.add(restart);
        JPanel row2 = buttonRow(2);
        row2.add(flip);
        row2.add(soundButton);
        add(row1);
        add(Box.createVerticalStrut(8));
        add(row2);

        for (JComponent c : new JComponent[]{cardsTop, status, cardsBottom, row1, row2}) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        refresh();
    }

    private static JPanel transparentBox() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        return p;
    }

    private static JPanel buttonRow(int columns) {
        JPanel row = new JPanel(new GridLayout(1, columns, 8, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        row.setPreferredSize(new Dimension(300, 40));
        return row;
    }

    public void setPlayerNames(String white, String black) {
        whiteCard.setPlayerName(white);
        blackCard.setPlayerName(black);
    }

    /** Đọc lại toàn bộ trạng thái từ Game. */
    public void refresh() {
        Game game = controller.getGame();
        int balance = game.getMaterialBalance();
        whiteCard.update(!game.isGameOver() && game.getTurn() == PieceColor.WHITE,
                game.getCapturedPieces(PieceColor.BLACK), Math.max(0, balance), controller.getClockText(PieceColor.WHITE));
        blackCard.update(!game.isGameOver() && game.getTurn() == PieceColor.BLACK,
                game.getCapturedPieces(PieceColor.WHITE), Math.max(0, -balance), controller.getClockText(PieceColor.BLACK));

        // Thẻ trên/dưới khớp với hướng bàn cờ
        PlayerCard top = controller.isFlipped() ? whiteCard : blackCard;
        PlayerCard bottom = controller.isFlipped() ? blackCard : whiteCard;
        if (cardsTop.getComponentCount() == 0 || cardsTop.getComponent(0) != top) {
            cardsTop.removeAll();
            cardsBottom.removeAll();
            cardsTop.add(top);
            cardsBottom.add(bottom);
            revalidate();
        }

        status.update(game);
        history.setRecords(game.getHistory().getRecords());
        undoButton.setEnabled(game.canUndo());
        soundButton.setText(controller.isSoundEnabled() ? "Sound: On" : "Sound: Off");
        repaint();
    }

    // ------------------------------------------------------------------ tiêu đề

    private static final class Header extends JComponent {
        Header() {
            setPreferredSize(new Dimension(300, 54));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
            setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(UiFonts.serif(Font.BOLD, 26f));
            g2.setPaint(new GradientPaint(0, 4, UiColors.GOLD_LIGHT, 0, 30, UiColors.GOLD));
            g2.drawString("CHESS_TEAM8", 0, 28);
            g2.setFont(UiFonts.sans(Font.PLAIN, 12f));
            g2.setColor(UiColors.TEXT_MUTED);
            g2.drawString("Local two-player  ·  Java Swing", 1, 48);
            g2.setColor(new Color(0x3A3228));
            g2.fillRect(0, getHeight() - 1, getWidth(), 1);
            g2.dispose();
        }
    }
}
