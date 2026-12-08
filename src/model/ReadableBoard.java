package model;

/**
 * Giao diện CHỈ ĐỌC của bàn cờ - tầng UI chỉ được nhìn thấy interface này,
 * nên không thể vô tình thay đổi trạng thái game (Interface Segregation + Encapsulation).
 */
public interface ReadableBoard {

    Piece getPiece(Position position);

    default Piece getPiece(int file, int rank) {
        return getPiece(Position.of(file, rank));
    }

    default boolean isEmpty(Position position) {
        return getPiece(position) == null;
    }

    /** Vị trí Vua của một phe (null nếu không có - chỉ xảy ra với thế cờ thử nghiệm). */
    Position findKing(PieceColor color);

    /** Ô có thể bắt tốt qua đường (null nếu không có). */
    Position getEnPassantTarget();

    /** Quyền nhập thành (Vua và Xe tương ứng chưa từng di chuyển). */
    boolean hasCastlingRight(PieceColor color, boolean kingside);

    /** Phần xếp quân của chuỗi FEN. */
    String toPlacementFen();
}
