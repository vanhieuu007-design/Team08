package animation;

import graphics.BoardGeometry;
import graphics.PieceRenderer;
import model.PieceColor;
import model.PieceType;
import model.Position;

import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import java.util.Collections;
import java.util.Set;

/**
 * Quân cờ hiện dần và "nảy" về kích thước chuẩn. Dùng khi Undo trả lại quân bị ăn.
 */
public class FadeInAnimation extends AbstractAnimation {

    private final PieceType type;
    private final PieceColor color;
    private final Position square;

    public FadeInAnimation(PieceType type, PieceColor color, Position square, long delay, long duration) {
        super(delay, duration, Easing.EASE_OUT_BACK);
        this.type = type;
        this.color = color;
        this.square = square;
    }

    @Override
    public Set<Position> hiddenSquares() {
        return isFinished() ? Collections.emptySet() : Collections.singleton(square);
    }

    @Override
    public RenderLayer layer() {
        return RenderLayer.OVER_PIECES;
    }

    @Override
    public void render(Graphics2D g, BoardGeometry geo, PieceRenderer pieces) {
        if (isFinished() || !hasBegun()) {
            return;
        }
        Point2D c = geo.center(square);
        double p = progress();
        pieces.drawTransformed(g, type, color, c.getX(), c.getY(), geo.squareSize(),
                0.55 + 0.45 * p, Math.min(1, rawProgress() * 1.6), 0);
    }
}
