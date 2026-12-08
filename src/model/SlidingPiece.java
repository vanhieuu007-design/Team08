package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Lớp cơ sở cho các quân đi theo đường thẳng không giới hạn số ô
 * (Xe, Tượng, Hậu). Lớp con chỉ cần khai báo các hướng di chuyển,
 * toàn bộ logic trượt / chặn / ăn quân được dùng chung - tránh trùng lặp code.
 */
public abstract class SlidingPiece extends Piece {

    protected SlidingPiece(PieceColor color) {
        super(color);
    }

    /** Các vector hướng {df, dr}. */
    protected abstract int[][] directions();

    @Override
    public List<Move> generatePseudoLegalMoves(Board board, Position from) {
        List<Move> moves = new ArrayList<>();
        for (int[] d : directions()) {
            Position target = from.offset(d[0], d[1]);
            while (target != null) {
                Piece occupant = board.getPiece(target);
                if (occupant == null) {
                    moves.add(Move.normal(this, from, target, null));
                } else {
                    if (isEnemyOf(occupant)) {
                        moves.add(Move.normal(this, from, target, occupant));
                    }
                    break; // bị chặn
                }
                target = target.offset(d[0], d[1]);
            }
        }
        return moves;
    }

    @Override
    public boolean attacks(Board board, Position from, Position target) {
        int df = Integer.signum(target.file() - from.file());
        int dr = Integer.signum(target.rank() - from.rank());
        if (df == 0 && dr == 0) {
            return false;
        }
        // Ô đích phải nằm đúng trên một đường thẳng / chéo
        int fileDist = Math.abs(target.file() - from.file());
        int rankDist = Math.abs(target.rank() - from.rank());
        if (fileDist != 0 && rankDist != 0 && fileDist != rankDist) {
            return false;
        }
        if (!supportsDirection(df, dr)) {
            return false;
        }
        Position p = from.offset(df, dr);
        while (p != null && !p.equals(target)) {
            if (board.getPiece(p) != null) {
                return false; // có quân chặn giữa đường
            }
            p = p.offset(df, dr);
        }
        return p != null;
    }

    private boolean supportsDirection(int df, int dr) {
        for (int[] d : directions()) {
            if (d[0] == df && d[1] == dr) {
                return true;
            }
        }
        return false;
    }
}
