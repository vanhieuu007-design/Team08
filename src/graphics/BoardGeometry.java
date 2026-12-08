package graphics;

import model.Position;

import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;

/**
 * Ánh xạ giữa tọa độ bàn cờ (file, rank) và tọa độ pixel trên màn hình.
 * Bất biến - được tạo lại mỗi khi panel đổi kích thước hoặc lật bàn cờ.
 * <p>
 * Animation lưu vị trí theo {@link Position} và chỉ đổi sang pixel lúc vẽ,
 * nên resize / lật bàn cờ giữa chừng animation vẫn hiển thị đúng.
 */
public final class BoardGeometry {

    private final double originX;
    private final double originY;
    private final double squareSize;
    private final boolean flipped;

    public BoardGeometry(double originX, double originY, double squareSize, boolean flipped) {
        this.originX = originX;
        this.originY = originY;
        this.squareSize = squareSize;
        this.flipped = flipped;
    }

    public double originX() {
        return originX;
    }

    public double originY() {
        return originY;
    }

    public double squareSize() {
        return squareSize;
    }

    public double boardSize() {
        return squareSize * 8;
    }

    public boolean isFlipped() {
        return flipped;
    }

    /** Cột hiển thị (0 = trái) của một file. */
    public int screenColumn(int file) {
        return flipped ? 7 - file : file;
    }

    /** Hàng hiển thị (0 = trên) của một rank. */
    public int screenRow(int rank) {
        return flipped ? rank : 7 - rank;
    }

    public double squareX(Position p) {
        return originX + screenColumn(p.file()) * squareSize;
    }

    public double squareY(Position p) {
        return originY + screenRow(p.rank()) * squareSize;
    }

    public Rectangle2D squareBounds(Position p) {
        return new Rectangle2D.Double(squareX(p), squareY(p), squareSize, squareSize);
    }

    public Point2D center(Position p) {
        return new Point2D.Double(squareX(p) + squareSize / 2, squareY(p) + squareSize / 2);
    }

    public Rectangle2D boardBounds() {
        return new Rectangle2D.Double(originX, originY, boardSize(), boardSize());
    }

    /** Ô tại điểm pixel (x, y); null nếu ngoài bàn cờ. */
    public Position squareAt(double x, double y) {
        int col = (int) Math.floor((x - originX) / squareSize);
        int row = (int) Math.floor((y - originY) / squareSize);
        if (col < 0 || col > 7 || row < 0 || row > 7) {
            return null;
        }
        int file = flipped ? 7 - col : col;
        int rank = flipped ? row : 7 - row;
        return Position.of(file, rank);
    }

    /** Đổi tọa độ "đơn vị ô" (tính từ góc trên-trái bàn cờ) sang pixel. */
    public double unitToPixelX(double u) {
        return originX + u * squareSize;
    }

    public double unitToPixelY(double v) {
        return originY + v * squareSize;
    }

    /** Tâm ô theo đơn vị ô (dùng cho hệ hạt - particle). */
    public Point2D centerInUnits(Position p) {
        return new Point2D.Double(screenColumn(p.file()) + 0.5, screenRow(p.rank()) + 0.5);
    }
}
