package animation;

import graphics.BoardGeometry;
import graphics.PieceRenderer;
import model.Position;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;

/**
 * Hiệu ứng khi chọn quân: một vòng sáng vàng kim lan ra từ tâm ô rồi tan biến.
 */
public class SelectionAnimation extends AbstractAnimation {

    private final Position square;
    private final Color color;

    public SelectionAnimation(Position square, Color color) {
        super(0, 420, Easing.EASE_OUT_CUBIC);
        this.square = square;
        this.color = color;
    }

    @Override
    public RenderLayer layer() {
        return RenderLayer.UNDER_PIECES;
    }

    @Override
    public void render(Graphics2D g, BoardGeometry geo, PieceRenderer pieces) {
        if (isFinished()) {
            return;
        }
        double s = geo.squareSize();
        Point2D c = geo.center(square);
        double p = progress();
        double r = s * (0.18 + 0.42 * p);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.clip(geo.squareBounds(square));
        g2.setStroke(new BasicStroke((float) (s * 0.06 * (1 - p) + 1)));
        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), (int) (230 * (1 - p))));
        g2.draw(new Ellipse2D.Double(c.getX() - r, c.getY() - r, r * 2, r * 2));
        g2.dispose();
    }
}
