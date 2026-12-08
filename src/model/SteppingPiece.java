package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Lớp cơ sở cho các quân nhảy / bước đúng một lần theo tập offset cố định
 * (Mã, Vua). Lớp con khai báo các offset; logic sinh nước và kiểm tra tấn công dùng chung.
 */
public abstract class SteppingPiece extends Piece {

    protected SteppingPiece(PieceColor color) {
        super(color);
    }

    /** Các offset {df, dr} quân có thể bước tới. */
    protected abstract int[][] offsets();

    @Override
    public List<Move> generatePseudoLegalMoves(Board board, Position from) {
        List<Move> moves = new ArrayList<>();
        for (int[] o : offsets()) {
            Position target = from.offset(o[0], o[1]);
            if (target == null) {
                continue;
            }
            Piece occupant = board.getPiece(target);
            if (occupant == null || isEnemyOf(occupant)) {
                moves.add(Move.normal(this, from, target, occupant));
            }
        }
        return moves;
    }

    @Override
    public boolean attacks(Board board, Position from, Position target) {
        int df = target.file() - from.file();
        int dr = target.rank() - from.rank();
        for (int[] o : offsets()) {
            if (o[0] == df && o[1] == dr) {
                return true;
            }
        }
        return false;
    }
}
