package model;
/*Loại quân cờ, kèm ký hiệu FEN/SAN và giá trị vật chất.*/
public enum PieceType {
    KING('K', "King", 0),
    QUEEN('Q', "Queen", 9),
    ROOK('R', "Rook", 5),
    BISHOP('B', "Bishop", 3),
    KNIGHT('N', "Knight", 3),
    PAWN('P', "Pawn", 1);

    private final char symbol;
    private final String displayName;
    private final int value;

    PieceType(char symbol, String displayName, int value) {
        this.symbol = symbol;
        this.displayName = displayName;
        this.value = value;
    }
    /** Ký hiệu chữ hoa (K, Q, R, B, N, P). */
    public char symbol() {
        return symbol;
    }
    public String displayName() {
        return displayName;
    }
    /** Giá trị vật chất quy ước (dùng để hiển thị chênh lệch quân). */
    public int value() {
        return value;
    }
    /** Các loại quân mà tốt có thể phong cấp thành, theo thứ tự hiển thị. */
    public static PieceType[] promotionChoices() {
        return new PieceType[]{QUEEN, KNIGHT, ROOK, BISHOP};
    }
    public static PieceType fromSymbol(char c) {
        char upper = Character.toUpperCase(c);
        for (PieceType type : values()) {
            if (type.symbol == upper) {
                return type;
            }
        }
        throw new IllegalArgumentException("Ký hiệu quân cờ không hợp lệ: " + c);
    }
}
