package animation;

import graphics.BoardGeometry;
import graphics.PieceRenderer;
import model.PieceColor;
import model.PieceType;
import model.Position;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.util.Collections;
import java.util.Set;

/**
 * Quân cờ trượt mượt từ ô xuất phát đến ô đích với easing, kèm hiệu ứng "nhấc lên"
 * (phóng to nhẹ ở giữa quãng đường), bóng đổ và vệt mờ phía sau.
 * Trong lúc chạy, ô đích bị ẩn để bàn cờ không vẽ quân tĩnh trùng lặp.
 */
public class MoveAnimation extends AbstractAnimation {

    public static final long DEFAULT_DURATION = 280;

    private final PieceType type;
    private final PieceColor color;
    private final Position from;
    private final Position to;

    public MoveAnimation(PieceType type, PieceColor color, Position from, Position to) {
        this(type, color, from, to, 0, DEFAULT_DURATION);
    }

    public MoveAnimation(PieceType type, PieceColor color, Position from, Position to, long delay, long duration) {
        super(delay, duration, Easing.EASE_IN_OUT_CUBIC);
        this.type = type;
        this.color = color;
        this.from = from;
        this.to = to;
    }

    @Override
    public Set<Position> hiddenSquares() {
        return isFinished() ? Collections.emptySet() : Collections.singleton(to);
    }

    @Override
    public RenderLayer layer() {
        return RenderLayer.OVER_PIECES;
    }

    @Override
    public void render(Graphics2D g, BoardGeometry geo, PieceRenderer pieces) {
        if (isFinished()) {
            return;
        }
        double s = geo.squareSize();
        Point2D a = geo.center(from);
        Point2D b = geo.center(to);
        double t = progress();
        double raw = rawProgress();
        double lift = Math.sin(Math.PI * raw);           // 0 -> 1 -> 0
        double x = Easing.lerp(a.getX(), b.getX(), t);
        double y = Easing.lerp(a.getY(), b.getY(), t);

        // Vệt mờ (motion trail) - 3 bóng mờ ở các thời điểm trước đó
        if (raw > 0.05 && raw < 0.95) {
            for (int i = 3; i >= 1; i--) {
                double tt = Easing.EASE_IN_OUT_CUBIC.apply(Math.max(0, raw - i * 0.06));
                double gx = Easing.lerp(a.getX(), b.getX(), tt);
                double gy = Easing.lerp(a.getY(), b.getY(), tt);
                pieces.drawTransformed(g, type, color, gx, gy, s, 1.0, 0.10 * (4 - i) * lift, 0);
            }
        }

        // Bóng đổ dưới quân khi được "nhấc" lên
        Graphics2D g2 = (Graphics2D) g.create();
        float shadowAlpha = (float) (0.30 * lift);
        if (shadowAlpha > 0.01f) {
            double r = s * 0.36;
            double sy = y + s * 0.30 + lift * s * 0.08;
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, shadowAlpha));
            g2.setPaint(new RadialGradientPaint(new Point2D.Double(x, sy), (float) r,
                    new float[]{0f, 1f}, new Color[]{new Color(0, 0, 0, 200), new Color(0, 0, 0, 0)}));
            g2.fill(new Ellipse2D.Double(x - r, sy - r * 0.45, r * 2, r * 0.9));
        }
        g2.dispose();

        double scale = 1.0 + 0.10 * lift;
        pieces.drawTransformed(g, type, color, x, y - lift * s * 0.06, s, scale, 1.0, 0);
    }
}
