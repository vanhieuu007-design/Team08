package model;

import java.util.List;

/**
 * Vua: đi 1 ô mọi hướng, cộng thêm nước nhập thành.
 * <p>
 * Ở đây chỉ kiểm tra điều kiện "cấu trúc" của nhập thành (Vua và Xe chưa di chuyển,
 * các ô giữa trống). Điều kiện "an toàn" (Vua không đang bị chiếu, không đi qua / tới ô
 * bị tấn công) do {@code logic.MoveValidator} kiểm tra.
 */
public class King extends SteppingPiece {

    private static final int[][] OFFSETS = {
            {1, 0}, {-1, 0}, {0, 1}, {0, -1},
            {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
    };

    public King(PieceColor color) {
        super(color);
    }

    @Override
    public PieceType getType() {
        return PieceType.KING;
    }

    @Override
    protected int[][] offsets() {
        return OFFSETS;
    }

    @Override
    public List<Move> generatePseudoLegalMoves(Board board, Position from) {
        List<Move> moves = super.generatePseudoLegalMoves(board, from);
        if (board.canCastleStructurally(getColor(), true)) {
            moves.add(Move.castle(this, from, Position.of(6, from.rank()), true));
        }
        if (board.canCastleStructurally(getColor(), false)) {
            moves.add(Move.castle(this, from, Position.of(2, from.rank()), false));
        }
        return moves;
    }
}
