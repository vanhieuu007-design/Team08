package animation;

import graphics.BoardGeometry;
import graphics.PieceRenderer;
import model.PieceColor;
import model.PieceType;
import model.Position;

import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Hiệu ứng mở đầu ván mới: các quân lần lượt "rơi" xuống vị trí theo làn sóng
 * từ giữa bàn cờ ra hai biên.
 */
public class IntroAnimation implements Animation {

    private static final long PIECE_MS = 420;
    private static final long STAGGER_MS = 28;

    /** Một quân trong hiệu ứng mở đầu. */
    public static final class Entry {
        final Position square;
        final PieceType type;
        final PieceColor color;
        final long delay;

        public Entry(Position square, PieceType type, PieceColor color) {
            this.square = square;
            this.type = type;
            this.color = color;
            int distFromCenter = (int) Math.abs(square.file() - 3.5);
            int rankOrder = (square.rank() == 1 || square.rank() == 6) ? 0 : 1; // tốt trước
            this.delay = (distFromCenter * 2L + rankOrder * 5L) * STAGGER_MS;
        }
    }

    private final List<Entry> entries;
    private long start;
    private long now;

    public IntroAnimation(List<Entry> entries) {
        this.entries = new ArrayList<>(entries);
    }

    @Override
    public void start(long nowMillis) {
        start = nowMillis;
        now = nowMillis;
    }

    @Override
    public void update(long nowMillis) {
        now = nowMillis;
    }

    private double progressOf(Entry e) {
        return Easing.clamp01((now - start - e.delay) / (double) PIECE_MS);
    }

    @Override
    public boolean isFinished() {
        for (Entry e : entries) {
            if (progressOf(e) < 1) {
                return false;
            }
        }
        return true;
    }

    @Override
    public Set<Position> hiddenSquares() {
        Set<Position> hidden = new HashSet<>();
        for (Entry e : entries) {
            if (progressOf(e) < 1) {
                hidden.add(e.square);
            }
        }
        return hidden;
    }

    @Override
    public RenderLayer layer() {
        return RenderLayer.OVER_PIECES;
    }

    @Override
    public void render(Graphics2D g, BoardGeometry geo, PieceRenderer pieces) {
        double s = geo.squareSize();
        for (Entry e : entries) {
            double raw = progressOf(e);
            if (raw <= 0 || raw >= 1) {
                continue;
            }
            double p = Easing.EASE_OUT_BACK.apply(raw);
            Point2D c = geo.center(e.square);
            double dy = (1 - p) * -s * 0.55;
            pieces.drawTransformed(g, e.type, e.color, c.getX(), c.getY() + dy, s,
                    1.18 - 0.18 * p, Math.min(1, raw * 2.2), 0);
        }
    }
}
