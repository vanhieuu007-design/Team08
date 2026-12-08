package model;

import java.util.List;

public abstract class Piece {

    private final PieceColor color;
    /** Số lần quân đã di chuyển; dùng đếm thay vì boolean để undo chính xác. */
    private int moveCount;

    protected Piece(PieceColor color) {
        this.color = color;
    }

    public abstract PieceType getType();

    /**
     * Sinh các nước đi "giả hợp lệ" (pseudo-legal): đúng cách di chuyển của quân,
     * không đi xuyên quân, không ăn quân cùng màu; chưa kiểm tra Vua có bị chiếu hay không.
     */
    public abstract List<Move> generatePseudoLegalMoves(Board board, Position from);

    /**
     * Quân (đang đứng ở {@code from}) có tấn công ô {@code target} hay không.
     * Lưu ý: tốt tấn công theo đường chéo, khác với cách nó di chuyển.
     */
    public abstract boolean attacks(Board board, Position from, Position target);

    public final PieceColor getColor() {
        return color;
    }

    public final boolean hasMoved() {
        return moveCount > 0;
    }

    public final int getMoveCount() {
        return moveCount;
    }

    /** Chỉ Board (cùng package) được thay đổi trạng thái di chuyển - đảm bảo đóng gói. */
    final void incrementMoveCount() {
        moveCount++;
    }

    final void decrementMoveCount() {
        if (moveCount > 0) {
            moveCount--;
        }
    }

    final void setMoveCount(int moveCount) {
        this.moveCount = Math.max(0, moveCount);
    }

    public final boolean isEnemyOf(Piece other) {
        return other != null && other.color != color;
    }

    public final boolean isFriendOf(Piece other) {
        return other != null && other.color == color;
    }

    /** Ký hiệu FEN: chữ hoa cho Trắng, chữ thường cho Đen. */
    public final char getFenSymbol() {
        char c = getType().symbol();
        return color == PieceColor.WHITE ? c : Character.toLowerCase(c);
    }

    /** Tạo bản sao độc lập (cùng loại, màu và số lần di chuyển). */
    public final Piece copy() {
        Piece p = PieceFactory.create(getType(), color);
        p.moveCount = moveCount;
        return p;
    }

    @Override
    public String toString() {
        return color.displayName() + " " + getType().displayName();
    }
}
