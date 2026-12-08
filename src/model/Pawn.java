package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Tốt: đi thẳng 1 ô (2 ô ở nước đầu), ăn chéo, bắt tốt qua đường, phong cấp.
 */
public class Pawn extends Piece {

    public Pawn(PieceColor color) {
        super(color);
    }

    @Override
    public PieceType getType() {
        return PieceType.PAWN;
    }

    @Override
    public List<Move> generatePseudoLegalMoves(Board board, Position from) {
        List<Move> moves = new ArrayList<>();
        int dir = getColor().pawnDirection();

        // 1. Đi thẳng
        Position one = from.offset(0, dir);
        if (one != null && board.isEmpty(one)) {
            addAdvance(moves, from, one, null);
            if (from.rank() == getColor().pawnStartRank()) {
                Position two = from.offset(0, 2 * dir);
                if (two != null && board.isEmpty(two)) {
                    moves.add(Move.doublePawnPush(this, from, two));
                }
            }
        }

        // 2. Ăn chéo + bắt tốt qua đường
        for (int df = -1; df <= 1; df += 2) {
            Position target = from.offset(df, dir);
            if (target == null) {
                continue;
            }
            Piece occupant = board.getPiece(target);
            if (isEnemyOf(occupant)) {
                addAdvance(moves, from, target, occupant);
            } else if (occupant == null && target.equals(board.getEnPassantTarget())) {
                Position capturedSquare = Position.of(target.file(), from.rank());
                Piece victim = board.getPiece(capturedSquare);
                if (victim != null && victim.getType() == PieceType.PAWN && isEnemyOf(victim)) {
                    moves.add(Move.enPassant(this, from, target, victim, capturedSquare));
                }
            }
        }
        return moves;
    }

    /** Thêm nước tiến / ăn; nếu tới hàng cuối thì sinh 4 nước phong cấp. */
    private void addAdvance(List<Move> moves, Position from, Position to, Piece captured) {
        if (to.rank() == getColor().promotionRank()) {
            for (PieceType type : PieceType.promotionChoices()) {
                moves.add(Move.promotion(this, from, to, captured, type));
            }
        } else {
            moves.add(Move.normal(this, from, to, captured));
        }
    }

    @Override
    public boolean attacks(Board board, Position from, Position target) {
        return target.rank() - from.rank() == getColor().pawnDirection()
                && Math.abs(target.file() - from.file()) == 1;
    }
}
