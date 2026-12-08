package model;

/**
 * Factory tạo quân cờ theo loại - nơi duy nhất biết các lớp con cụ thể
 * (giúp code khác chỉ phụ thuộc vào abstraction {@link Piece}).
 */
public final class PieceFactory {

    private PieceFactory() {
    }

    public static Piece create(PieceType type, PieceColor color) {
        switch (type) {
            case KING:
                return new King(color);
            case QUEEN:
                return new Queen(color);
            case ROOK:
                return new Rook(color);
            case BISHOP:
                return new Bishop(color);
            case KNIGHT:
                return new Knight(color);
            case PAWN:
                return new Pawn(color);
            default:
                throw new IllegalArgumentException("Loại quân không hỗ trợ: " + type);
        }
    }

    /** Tạo quân từ ký hiệu FEN (chữ hoa = Trắng, chữ thường = Đen). */
    public static Piece fromFen(char c) {
        PieceColor color = Character.isUpperCase(c) ? PieceColor.WHITE : PieceColor.BLACK;
        return create(PieceType.fromSymbol(c), color);
    }
}
