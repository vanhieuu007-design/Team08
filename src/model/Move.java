package model;

import java.util.Objects;

/**
 * Một nước đi (bất biến). Chứa đủ thông tin để Board thực hiện và hoàn tác:
 * quân di chuyển, quân bị ăn (và ô của nó - khác ô đích khi bắt tốt qua đường),
 * loại nước đi và loại quân phong cấp.
 * <p>
 * Dùng các factory method tĩnh để tạo Move đúng loại.
 */
public final class Move {

    private final Position from;
    private final Position to;
    private final Piece piece;
    private final Piece captured;
    private final Position capturedSquare;
    private final MoveType type;
    private final PieceType promotion;

    private Move(Position from, Position to, Piece piece, Piece captured,
                 Position capturedSquare, MoveType type, PieceType promotion) {
        this.from = Objects.requireNonNull(from);
        this.to = Objects.requireNonNull(to);
        this.piece = Objects.requireNonNull(piece);
        this.captured = captured;
        this.capturedSquare = captured == null ? null : capturedSquare;
        this.type = Objects.requireNonNull(type);
        this.promotion = promotion;
    }

    // ------------------------------------------------------------ factories

    public static Move normal(Piece piece, Position from, Position to, Piece captured) {
        return new Move(from, to, piece, captured, to, MoveType.NORMAL, null);
    }

    public static Move doublePawnPush(Piece pawn, Position from, Position to) {
        return new Move(from, to, pawn, null, null, MoveType.DOUBLE_PAWN_PUSH, null);
    }

    public static Move enPassant(Piece pawn, Position from, Position to, Piece capturedPawn, Position capturedSquare) {
        return new Move(from, to, pawn, capturedPawn, capturedSquare, MoveType.EN_PASSANT, null);
    }

    public static Move castle(Piece king, Position from, Position to, boolean kingside) {
        return new Move(from, to, king, null, null,
                kingside ? MoveType.CASTLE_KINGSIDE : MoveType.CASTLE_QUEENSIDE, null);
    }

    public static Move promotion(Piece pawn, Position from, Position to, Piece captured, PieceType promoteTo) {
        if (promoteTo == null || promoteTo == PieceType.KING || promoteTo == PieceType.PAWN) {
            throw new IllegalArgumentException("Không thể phong cấp thành " + promoteTo);
        }
        return new Move(from, to, pawn, captured, to, MoveType.PROMOTION, promoteTo);
    }

    // ------------------------------------------------------------ getters

    public Position getFrom() {
        return from;
    }

    public Position getTo() {
        return to;
    }

    public Piece getPiece() {
        return piece;
    }

    public Piece getCaptured() {
        return captured;
    }

    public Position getCapturedSquare() {
        return capturedSquare;
    }

    public MoveType getType() {
        return type;
    }

    public PieceType getPromotion() {
        return promotion;
    }

    public boolean isCapture() {
        return captured != null;
    }

    public boolean isPromotion() {
        return type == MoveType.PROMOTION;
    }

    public boolean isCastling() {
        return type.isCastling();
    }

    public boolean isEnPassant() {
        return type == MoveType.EN_PASSANT;
    }

    /** Ô xuất phát của Xe khi nhập thành (null nếu không phải nhập thành). */
    public Position getRookFrom() {
        if (!isCastling()) {
            return null;
        }
        return Position.of(type == MoveType.CASTLE_KINGSIDE ? 7 : 0, from.rank());
    }

    /** Ô đích của Xe khi nhập thành (null nếu không phải nhập thành). */
    public Position getRookTo() {
        if (!isCastling()) {
            return null;
        }
        return Position.of(type == MoveType.CASTLE_KINGSIDE ? 5 : 3, from.rank());
    }

    /** So khớp theo (from, to, promotion) - dùng khi người chơi chọn nước đi. */
    public boolean matches(Position from, Position to, PieceType promotion) {
        return this.from.equals(from) && this.to.equals(to) && Objects.equals(this.promotion, promotion);
    }

    /** Ký hiệu UCI, ví dụ "e2e4", "e7e8q". */
    public String toUci() {
        String s = from.toAlgebraic() + to.toAlgebraic();
        return promotion == null ? s : s + Character.toLowerCase(promotion.symbol());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Move)) {
            return false;
        }
        Move m = (Move) o;
        return from.equals(m.from) && to.equals(m.to) && Objects.equals(promotion, m.promotion);
    }

    @Override
    public int hashCode() {
        return Objects.hash(from, to, promotion);
    }

    @Override
    public String toString() {
        return toUci();
    }
}
