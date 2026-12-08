package ui;

import graphics.PieceRenderer;
import graphics.UiFonts;
import model.Piece;
import model.PieceColor;
import model.PieceType;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Thẻ người chơi: tên, màu quân, các quân đã ăn được và lợi thế vật chất.
 * Thẻ của phe đang tới lượt được viền vàng kim.
 */
public class PlayerCard extends JComponent {

    private final PieceColor color;
    private final PieceRenderer renderer;
    private String playerName;
    private boolean active;
    private List<Piece> capturedByPlayer = new ArrayList<>();
    private int advantage;
    private String clockText = "";

    public PlayerCard(PieceColor color, PieceRenderer renderer) {
        this.color = color;
        this.renderer = renderer;
        this.playerName = color.displayName();
        setPreferredSize(new Dimension(300, 68));
        setMinimumSize(new Dimension(200, 68));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
    }

    public PieceColor getColor() {
        return color;
    }

    public void setPlayerName(String name) {
        this.playerName = (name == null || name.isBlank()) ? color.displayName() : name.trim();
        repaint();
    }

    /**
     * @param active     có đang tới lượt không
     * @param captured   các quân của đối phương mà người này đã ăn
     * @param advantage  lợi thế vật chất (dương = hơn quân)
     */
    public void update(boolean active, List<Piece> captured, int advantage, String clockText) {
        this.active = active;
        this.capturedByPlayer = new ArrayList<>(captured);
        this.capturedByPlayer.sort(Comparator.comparingInt((Piece p) -> p.getType().value()).reversed());
        this.advantage = advantage;
        this.clockText = clockText == null ? "" : clockText;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        RoundRectangle2D card = new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, 14, 14);

        g2.setPaint(new GradientPaint(0, 0, active ? new Color(0x2E271D) : UiColors.CARD,
                0, h, active ? new Color(0x221D16) : new Color(0x1E1A16)));
        g2.fill(card);
        g2.setStroke(new BasicStroke(active ? 1.8f : 1f));
        g2.setColor(active ? UiColors.GOLD : UiColors.BORDER);
        g2.draw(card);
        if (active) {
            g2.setColor(UiColors.GOLD);
            g2.fill(new RoundRectangle2D.Double(0, 14, 4, h - 28, 4, 4));
        }

        // Avatar tròn chứa quân Vua
        int avatar = h - 22;
        int ax = 12;
        int ay = 11;
        g2.setPaint(color == PieceColor.WHITE
                ? new GradientPaint(ax, ay, new Color(0xF4EFE4), ax, ay + avatar, new Color(0xC9BFA9))
                : new GradientPaint(ax, ay, new Color(0x3A3632), ax, ay + avatar, new Color(0x151311)));
        g2.fill(new Ellipse2D.Double(ax, ay, avatar, avatar));
        g2.setColor(active ? UiColors.GOLD : UiColors.BORDER);
        g2.draw(new Ellipse2D.Double(ax, ay, avatar, avatar));
        renderer.draw(g2, PieceType.KING, color, ax + avatar / 2.0, ay + avatar / 2.0 + 1, avatar * 0.92);

        // Tên + trạng thái lượt
        int tx = ax + avatar + 12;
        g2.setFont(UiFonts.sans(Font.BOLD, 15f));
        g2.setColor(UiColors.TEXT);
        g2.drawString(playerName, tx, 29);
        if (active) {
            int nameWidth = g2.getFontMetrics().stringWidth(playerName);
            g2.setFont(UiFonts.sans(Font.BOLD, 10.5f));
            String label = "TO MOVE";
            int lw = g2.getFontMetrics().stringWidth(label) + 12;
            int lx = tx + nameWidth + 10;
            g2.setColor(UiColors.withAlpha(UiColors.GOLD, 50));
            g2.fillRoundRect(lx, 16, lw, 17, 9, 9);
            g2.setColor(UiColors.GOLD_LIGHT);
            g2.drawString(label, lx + 6, 29);
        }

        // Đồng hồ của từng bên (chỉ hiện ở chế độ nhanh/chớp).
        if (!clockText.isEmpty()) {
            g2.setFont(UiFonts.sans(Font.BOLD, 16f));
            g2.setColor(active ? UiColors.GOLD_LIGHT : UiColors.TEXT);
            String clock = clockText;
            int cw = g2.getFontMetrics().stringWidth(clock);
            g2.drawString(clock, w - cw - 13, 29);
        }

        // Quân đã ăn (xếp chồng nhẹ theo nhóm)
        int px = tx;
        int pieceSize = 24;
        PieceType lastType = null;
        for (Piece p : capturedByPlayer) {
            if (lastType != null && lastType != p.getType()) {
                px += 6;
            }
            if (p.getColor() == PieceColor.BLACK) {
                // quầng sáng nhẹ để quân đen nổi trên nền tối
                g2.setPaint(new java.awt.RadialGradientPaint(new java.awt.geom.Point2D.Double(px + pieceSize / 2.0, 48),
                        pieceSize * 0.55f, new float[]{0f, 1f},
                        new Color[]{new Color(255, 240, 210, 70), new Color(255, 240, 210, 0)}));
                g2.fill(new Ellipse2D.Double(px - 2, 48 - pieceSize / 2.0 - 2, pieceSize + 4, pieceSize + 4));
            }
            renderer.draw(g2, p.getType(), p.getColor(), px + pieceSize / 2.0, 48, pieceSize);
            px += 13;
            lastType = p.getType();
        }
        if (advantage > 0) {
            g2.setFont(UiFonts.sans(Font.BOLD, 12f));
            g2.setColor(UiColors.TEXT_MUTED);
            g2.drawString("+" + advantage, px + (capturedByPlayer.isEmpty() ? 0 : 14), 53);
        } else if (capturedByPlayer.isEmpty()) {
            g2.setFont(UiFonts.sans(Font.PLAIN, 12f));
            g2.setColor(UiColors.withAlpha(UiColors.TEXT_MUTED, 150));
            g2.drawString("No captures yet", tx, 53);
        }
        g2.dispose();
    }
}
