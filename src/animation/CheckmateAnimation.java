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
import java.awt.geom.Point2D;
import java.util.Collections;
import java.util.Set;

/**
 * Chiếu hết: Vua bị chiếu hết đổ nghiêng xuống (với easing nảy), ô Vua đỏ rực,
 * một trận mưa tia lửa vàng kim bùng lên. Giữ nguyên khung hình cuối (persistent).
 */
public class CheckmateAnimation extends AbstractAnimation {

    private static final double FALL_ANGLE = 1.15; // ~66 độ

    private final Position kingSquare;
    private final PieceColor kingColor;
    private final ParticleSystem particles = new ParticleSystem(2.2);
    private boolean burstSpawned;

    public CheckmateAnimation(Position kingSquare, PieceColor kingColor, long delay) {
        super(delay, 950, Easing.EASE_OUT_BOUNCE);
        this.kingSquare = kingSquare;
        this.kingColor = kingColor;
    }

    @Override
    public void update(long nowMillis) {
        super.update(nowMillis);
        particles.update(nowMillis);
    }

    @Override
    public boolean isPersistent() {
        return true;
    }

    @Override
    public boolean needsFrames() {
        return !super.isFinished() || particles.isAlive();
    }

    @Override
    public Set<Position> hiddenSquares() {
        return hasBegun() ? Collections.singleton(kingSquare) : Collections.emptySet();
    }

    @Override
    public RenderLayer layer() {
        return RenderLayer.OVER_PIECES;
    }

    @Override
    public void render(Graphics2D g, BoardGeometry geo, PieceRenderer pieces) {
        if (!hasBegun()) {
            return;
        }
        double s = geo.squareSize();
        Point2D c = geo.center(kingSquare);
        if (!burstSpawned) {
            Point2D u = geo.centerInUnits(kingSquare);
            particles.burst(u.getX(), u.getY(), 70, 4.0, ParticleSystem.GOLD);
            particles.burst(u.getX(), u.getY(), 25, 2.5, ParticleSystem.CRIMSON);
            burstSpawned = true;
        }

        // ô đỏ rực
        Graphics2D g2 = (Graphics2D) g.create();
        double fade = Math.min(1, elapsedSinceBegin() / 300.0);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) (0.9 * fade)));
        g2.clip(geo.squareBounds(kingSquare));
        g2.setPaint(new RadialGradientPaint(c, (float) (s * 0.75), new float[]{0f, 1f},
                new Color[]{new Color(230, 30, 30, 255), new Color(120, 0, 0, 40)}));
        g2.fill(geo.squareBounds(kingSquare));
        g2.dispose();

        // Vua đổ
        double p = progress();
        double angle = FALL_ANGLE * p;
        // nâng nhẹ điểm xoay để Vua đổ nằm gọn trong ô
        pieces.drawTransformed(g, PieceType.KING, kingColor, c.getX() - s * 0.08 * p, c.getY() - s * 0.16 * p,
                s, 1.0, 1.0, angle);
        particles.render(g, geo);
    }
}
