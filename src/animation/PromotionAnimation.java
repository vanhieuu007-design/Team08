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
 * Phong cấp: Tốt tan biến trong ánh sáng, quân mới "nở" ra với hiệu ứng nảy,
 * kèm vòng sáng lan tỏa và tia lửa vàng kim.
 */
public class PromotionAnimation extends AbstractAnimation {

    public static final long DURATION = 620;

    private final Position square;
    private final PieceColor color;
    private final PieceType newType;
    private final ParticleSystem particles = new ParticleSystem(-0.4); // tia bay lên
    private boolean burstSpawned;

    public PromotionAnimation(Position square, PieceColor color, PieceType newType, long delay) {
        super(delay, DURATION, Easing.LINEAR);
        this.square = square;
        this.color = color;
        this.newType = newType;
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
    public Set<Position> hiddenSquares() {
        return super.isFinished() ? Collections.emptySet() : Collections.singleton(square);
    }

    @Override
    public RenderLayer layer() {
        return RenderLayer.OVER_PIECES;
    }

    @Override
    public void render(Graphics2D g, BoardGeometry geo, PieceRenderer pieces) {
        if (!hasBegun()) {
            return; // Tốt đang được MoveAnimation vẽ trên đường bay
        }
        double s = geo.squareSize();
        Point2D c = geo.center(square);
        double t = rawProgress();

        if (!burstSpawned) {
            Point2D u = geo.centerInUnits(square);
            particles.burst(u.getX(), u.getY(), 40, 2.2, ParticleSystem.GOLD);
            burstSpawned = true;
        }

        if (t < 1) {
            Graphics2D g2 = (Graphics2D) g.create();
            // cột sáng / vầng hào quang
            double glowR = s * (0.4 + 0.5 * Easing.EASE_OUT_CUBIC.apply(t));
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) (0.85 * (1 - t))));
            g2.setPaint(new RadialGradientPaint(c, (float) glowR, new float[]{0f, 1f},
                    new Color[]{new Color(255, 236, 170, 240), new Color(255, 200, 80, 0)}));
            g2.fill(new Ellipse2D.Double(c.getX() - glowR, c.getY() - glowR, glowR * 2, glowR * 2));
            // vòng sóng lan ra
            double ringR = s * (0.2 + 0.9 * Easing.EASE_OUT_CUBIC.apply(t));
            g2.setStroke(new BasicStroke((float) (s * 0.04 * (1 - t) + 1)));
            g2.setColor(new Color(255, 214, 102, (int) (220 * (1 - t))));
            g2.draw(new Ellipse2D.Double(c.getX() - ringR, c.getY() - ringR, ringR * 2, ringR * 2));
            g2.dispose();
        }

        // Tốt mờ dần trong 40% đầu
        double pawnPhase = Easing.clamp01(t / 0.4);
        if (pawnPhase < 1) {
            pieces.drawTransformed(g, PieceType.PAWN, color, c.getX(), c.getY(), s,
                    1 - 0.4 * pawnPhase, 1 - pawnPhase, 0);
        }
        // Quân mới nở ra từ 25%
        double newPhase = Easing.clamp01((t - 0.25) / 0.75);
        if (newPhase > 0) {
            double scale = 0.3 + 0.7 * Easing.EASE_OUT_BACK.apply(newPhase);
            pieces.drawTransformed(g, newType, color, c.getX(), c.getY(), s, scale, Math.min(1, newPhase * 2), 0);
        }
        particles.render(g, geo);
    }
}
