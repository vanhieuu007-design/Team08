package animation;

import graphics.BoardGeometry;
import graphics.PieceRenderer;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Banner kết thúc ván (Checkmate / Draw) trượt nhẹ lên và hiện dần trên bàn cờ.
 * Persistent cho tới khi người chơi click để ẩn, Undo, hoặc bắt đầu ván mới.
 */
public class GameOverBannerAnimation extends AbstractAnimation {

    private final String title;
    private final String subtitle;
    private final Color accent;
    private final Font titleFont;
    private final Font subtitleFont;

    public GameOverBannerAnimation(String title, String subtitle, Color accent,
                                   Font titleFont, Font subtitleFont, long delay) {
        super(delay, 550, Easing.EASE_OUT_CUBIC);
        this.title = title;
        this.subtitle = subtitle;
        this.accent = accent;
        this.titleFont = titleFont;
        this.subtitleFont = subtitleFont;
    }

    @Override
    public boolean isPersistent() {
        return true;
    }

    @Override
    public RenderLayer layer() {
        return RenderLayer.OVERLAY;
    }

    @Override
    public void render(Graphics2D g, BoardGeometry geo, PieceRenderer pieces) {
        if (!hasBegun()) {
            return;
        }
        double p = progress();
        Rectangle2D board = geo.boardBounds();
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // làm tối bàn cờ
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) (0.42 * p)));
        g2.setColor(Color.BLACK);
        g2.fill(board);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) p));

        double w = board.getWidth() * 0.74;
        double h = board.getHeight() * 0.25;
        double x = board.getCenterX() - w / 2;
        double y = board.getCenterY() - h / 2 + (1 - p) * board.getHeight() * 0.05;
        RoundRectangle2D panel = new RoundRectangle2D.Double(x, y, w, h, h * 0.22, h * 0.22);

        g2.setPaint(new GradientPaint((float) x, (float) y, new Color(32, 27, 22, 245),
                (float) x, (float) (y + h), new Color(14, 12, 10, 245)));
        g2.fill(panel);
        g2.setStroke(new BasicStroke((float) Math.max(1.5, h * 0.018)));
        g2.setColor(accent);
        g2.draw(panel);

        // Tiêu đề - chữ gradient vàng kim
        float titleSize = (float) (h * 0.34);
        Font tf = titleFont.deriveFont(titleSize);
        g2.setFont(tf);
        FontMetrics fm = g2.getFontMetrics();
        int tw = fm.stringWidth(title);
        float tx = (float) (board.getCenterX() - tw / 2.0);
        float ty = (float) (y + h * 0.50);
        g2.setPaint(new GradientPaint(tx, ty - titleSize, new Color(255, 236, 170), tx, ty, accent));
        g2.drawString(title, tx, ty);

        // Phụ đề
        Font sf = subtitleFont.deriveFont((float) (h * 0.15));
        g2.setFont(sf);
        fm = g2.getFontMetrics();
        g2.setColor(new Color(235, 228, 214));
        int sw = fm.stringWidth(subtitle);
        g2.drawString(subtitle, (float) (board.getCenterX() - sw / 2.0), (float) (y + h * 0.73));

        // Gợi ý
        String hint = "Click to view the board  ·  Ctrl+Z to undo  ·  Ctrl+N for a new game";
        Font hf = subtitleFont.deriveFont((float) (h * 0.085));
        g2.setFont(hf);
        fm = g2.getFontMetrics();
        g2.setColor(new Color(170, 160, 140));
        g2.drawString(hint, (float) (board.getCenterX() - fm.stringWidth(hint) / 2.0), (float) (y + h * 0.9));
        g2.dispose();
    }
}
