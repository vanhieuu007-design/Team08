package ui;

import graphics.UiFonts;
import logic.Game;
import logic.GameStatus;
import model.PieceColor;

import javax.swing.JComponent;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Ô trạng thái: hiển thị lượt đi (White / Black), Check, Checkmate, Draw.
 * Khi bị chiếu, viền và chấm màu đỏ nhấp nháy để cảnh báo.
 */
public class StatusIndicator extends JComponent {

    private String title = "White to move";
    private String detail = "";
    private Color accent = UiColors.GOLD;
    private PieceColor turnColor = PieceColor.WHITE;
    private boolean alert;
    private double pulse;
    private final Timer pulseTimer;

    public StatusIndicator() {
        setPreferredSize(new Dimension(300, 64));
        setMinimumSize(new Dimension(200, 64));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        pulseTimer = new Timer(30, e -> {
            pulse = (System.currentTimeMillis() % 1100) / 1100.0;
            repaint();
        });
    }

    public void update(Game game) {
        GameStatus status = game.getStatus();
        turnColor = game.getTurn();
        String side = turnColor.displayName();
        alert = false;
        switch (status) {
            case CHECK:
                title = "Check!";
                detail = side + "'s king is under attack!";
                accent = UiColors.DANGER;
                alert = true;
                break;
            case CHECKMATE:
                PieceColor winner = game.getWinner().orElse(PieceColor.WHITE);
                title = "Checkmate";
                detail = winner.displayName() + " wins the game";
                accent = UiColors.GOLD;
                break;
            case STALEMATE:
            case DRAW_FIFTY_MOVE:
            case DRAW_THREEFOLD_REPETITION:
            case DRAW_INSUFFICIENT_MATERIAL:
                title = "Draw";
                detail = status.description();
                accent = new Color(0xC9C2B0);
                break;
            case ONGOING:
            default:
                title = side + " to move";
                detail = "Move " + game.getFullmoveNumber()
                        + "  ·  50-move counter " + game.getHalfmoveClock() + "/100";
                accent = UiColors.GOLD;
                break;
        }
        if (alert) {
            pulseTimer.start();
        } else {
            pulseTimer.stop();
            pulse = 0;
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        double wave = alert ? 0.5 + 0.5 * Math.sin(pulse * Math.PI * 2) : 0;
        RoundRectangle2D box = new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, 14, 14);
        g2.setColor(alert ? UiColors.blend(new Color(0x2A1716), new Color(0x3A1A18), wave) : UiColors.CARD);
        g2.fill(box);
        g2.setStroke(new BasicStroke(alert ? 1.8f : 1f));
        g2.setColor(alert ? UiColors.withAlpha(accent, (int) (140 + 115 * wave)) : UiColors.BORDER);
        g2.draw(box);

        // chấm màu lượt đi
        double d = 16;
        double cx = 16;
        double cy = h / 2.0 - d / 2;
        g2.setColor(turnColor == PieceColor.WHITE ? new Color(0xF3EEE3) : new Color(0x1A1715));
        g2.fill(new Ellipse2D.Double(cx, cy, d, d));
        g2.setStroke(new BasicStroke(2f));
        g2.setColor(accent);
        g2.draw(new Ellipse2D.Double(cx, cy, d, d));
        if (alert) {
            double r = d / 2 + 4 + wave * 4;
            g2.setColor(UiColors.withAlpha(accent, (int) (120 * (1 - wave))));
            g2.draw(new Ellipse2D.Double(cx + d / 2 - r, cy + d / 2 - r, r * 2, r * 2));
        }

        g2.setFont(UiFonts.serif(Font.BOLD, 19f));
        g2.setColor(alert ? UiColors.blend(UiColors.DANGER, new Color(0xFF8A80), wave) : UiColors.TEXT);
        g2.drawString(title, 46, 29);
        g2.setFont(UiFonts.sans(Font.PLAIN, 12f));
        g2.setColor(UiColors.TEXT_MUTED);
        g2.drawString(detail, 46, 48);
        g2.dispose();
    }
}
