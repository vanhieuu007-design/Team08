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

/**
 * Hiệu ứng quân bị ăn: quân vẫn đứng yên cho tới khi quân tấn công gần chạm tới (delay),
 * sau đó mờ dần (fade-out) + thu nhỏ (scale-down) + nghiêng nhẹ, đồng thời bùng một
 * chùm tia lửa vàng kim và một vầng sáng tại ô bị ăn.
 */
public class CaptureAnimation extends AbstractAnimation {

    public static final long DURATION = 380;

    private final PieceType type;
    private final PieceColor color;
    private final Position square;
    private final Position attackerFrom;
    private final ParticleSystem particles = new ParticleSystem(1.6);
    private boolean burstSpawned;
    private final double tiltDirection;

    /**
     * @param attackerFrom ô xuất phát của quân tấn công (để quân bị ăn bị "hất" theo hướng va chạm),
     *                     có thể null
     */
    public CaptureAnimation(PieceType type, PieceColor color, Position square, Position attackerFrom, long delay) {
        super(delay, DURATION, Easing.EASE_OUT_CUBIC);
        this.type = type;
        this.color = color;
        this.square = square;
        this.attackerFrom = attackerFrom;
        this.tiltDirection = Math.random() < 0.5 ? -1 : 1;
    }

    @Override
    public void update(long nowMillis) {
        super.update(nowMillis);
        particles.update(nowMillis);
    }

    @Override
    public boolean isFinished() {
        return super.isFinished() && !particles.isAlive();
    }

    @Override
    public boolean isBoundToPosition() {
        return false; // hiệu ứng trang trí, cho phép chạy nốt khi có nước đi tiếp theo
    }

    @Override
    public RenderLayer layer() {
        return RenderLayer.OVER_PIECES;
    }

    @Override
    public void render(Graphics2D g, BoardGeometry geo, PieceRenderer pieces) {
        double s = geo.squareSize();
        Point2D c = geo.center(square);

        if (!hasBegun()) {
            // quân bị ăn vẫn hiển thị bình thường trong lúc quân tấn công đang bay tới
            pieces.draw(g, type, color, c.getX(), c.getY(), s);
            return;
        }
        if (!burstSpawned) {
            Point2D u = geo.centerInUnits(square);
            particles.burst(u.getX(), u.getY(), 46, 3.2, ParticleSystem.GOLD);
            burstSpawned = true;
        }

        double p = progress();
        double raw = rawProgress();
        if (raw < 1) {
            // vầng sáng loang ra tại ô
            Graphics2D g2 = (Graphics2D) g.create();
            float glowAlpha = (float) (0.75 * (1 - raw));
            double r = s * (0.35 + 0.55 * p);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, glowAlpha));
            g2.setPaint(new RadialGradientPaint(c, (float) r, new float[]{0f, 0.45f, 1f},
                    new Color[]{new Color(255, 240, 190, 230), new Color(255, 196, 70, 140), new Color(255, 160, 40, 0)}));
            g2.fill(new Ellipse2D.Double(c.getX() - r, c.getY() - r, r * 2, r * 2));
            g2.dispose();

            // bị "hất" nhẹ theo hướng quân tấn công lao tới
            double dx = 0;
            double dy = 0;
            if (attackerFrom != null && !attackerFrom.equals(square)) {
                Point2D a = geo.center(attackerFrom);
                double len = Math.hypot(c.getX() - a.getX(), c.getY() - a.getY());
                dx = (c.getX() - a.getX()) / len * s * 0.22 * p;
                dy = (c.getY() - a.getY()) / len * s * 0.22 * p;
            }
            double scale = 1.0 - 0.7 * p;
            double alpha = 1.0 - raw;
            double rotation = tiltDirection * 0.6 * p;
            pieces.drawTransformed(g, type, color, c.getX() + dx, c.getY() + dy, s, scale, alpha, rotation);
        }
        particles.render(g, geo);
    }
}
