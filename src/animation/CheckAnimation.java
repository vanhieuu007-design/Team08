package animation;

import graphics.BoardGeometry;
import graphics.PieceRenderer;
import model.PieceColor;
import model.PieceType;
import model.Position;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.util.Collections;
import java.util.Set;

/**
 * Cảnh báo chiếu: ô Vua phát sáng đỏ "đập" liên tục (lặp vô hạn cho tới nước đi kế tiếp),
 * lúc bắt đầu có sóng xung kích đỏ lan ra và Vua rung nhẹ.
 */
public class CheckAnimation implements Animation {

    private static final long INTRO_MS = 520;
    private static final long SHAKE_MS = 420;
    private static final long PULSE_PERIOD_MS = 1100;

    private final Position kingSquare;
    private final PieceColor kingColor;
    private final long delay;
    private long start;
    private long now;

    public CheckAnimation(Position kingSquare, PieceColor kingColor, long delay) {
        this.kingSquare = kingSquare;
        this.kingColor = kingColor;
        this.delay = delay;
    }

    @Override
    public void start(long nowMillis) {
        start = nowMillis + delay;
        now = nowMillis;
    }

    @Override
    public void update(long nowMillis) {
        now = nowMillis;
    }

    @Override
    public boolean isFinished() {
        return false; // lặp cho tới khi bị xóa
    }

    @Override
    public boolean isPersistent() {
        return true;
    }

    @Override
    public boolean needsFrames() {
        return true;
    }

    private long elapsed() {
        return now - start;
    }

    @Override
    public Set<Position> hiddenSquares() {
        long e = elapsed();
        return e >= 0 && e < SHAKE_MS ? Collections.singleton(kingSquare) : Collections.emptySet();
    }

    @Override
    public RenderLayer layer() {
        return RenderLayer.UNDER_PIECES;
    }

    @Override
    public void render(Graphics2D g, BoardGeometry geo, PieceRenderer pieces) {
        long e = elapsed();
        if (e < 0) {
            return;
        }
        double s = geo.squareSize();
        Point2D c = geo.center(kingSquare);
        Graphics2D g2 = (Graphics2D) g.create();

        // Ánh đỏ nhịp đập
        double pulse = 0.80 + 0.20 * Math.sin(e * 2 * Math.PI / PULSE_PERIOD_MS);
        double fadeIn = Math.min(1, e / 200.0);
        float alpha = (float) (pulse * fadeIn);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        g2.clip(geo.squareBounds(kingSquare));
        g2.setPaint(new RadialGradientPaint(c, (float) (s * 0.72), new float[]{0f, 0.5f, 1f},
                new Color[]{new Color(255, 50, 40, 255), new Color(230, 30, 30, 200), new Color(170, 0, 0, 70)}));
        g2.fill(geo.squareBounds(kingSquare));
        g2.dispose();

        // Sóng xung kích lúc bắt đầu chiếu (không cắt theo ô)
        if (e < INTRO_MS) {
            double t = e / (double) INTRO_MS;
            double r = s * (0.3 + 1.1 * Easing.EASE_OUT_CUBIC.apply(t));
            Graphics2D g3 = (Graphics2D) g.create();
            g3.setStroke(new BasicStroke((float) (s * 0.07 * (1 - t) + 1)));
            g3.setColor(new Color(255, 70, 60, (int) (230 * (1 - t))));
            g3.draw(new Ellipse2D.Double(c.getX() - r, c.getY() - r, r * 2, r * 2));
            g3.dispose();
        }

        // Vua rung lắc
        if (e < SHAKE_MS) {
            double t = e / (double) SHAKE_MS;
            double dx = Math.sin(e / 18.0) * s * 0.05 * (1 - t);
            pieces.draw(g, PieceType.KING, kingColor, c.getX() + dx, c.getY(), s);
        }
    }
}
