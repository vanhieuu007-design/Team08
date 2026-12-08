package logic;

import model.Move;
import model.PieceType;

import java.util.List;

/**
 * Chuyển nước đi sang ký hiệu đại số chuẩn SAN (Standard Algebraic Notation),
 * ví dụ: e4, Nf3, exd5, Raxd1, O-O, e8=Q+, Qh5#.
 */
public final class SanFormatter {

    private SanFormatter() {
    }

    /**
     * @param move          nước đi
     * @param legalBefore   tất cả nước hợp lệ của phe đi TRƯỚC khi thực hiện (để khử nhập nhằng)
     * @param statusAfter   trạng thái sau nước đi (để thêm + hoặc #)
     */
    public static String format(Move move, List<Move> legalBefore, GameStatus statusAfter) {
        StringBuilder sb = new StringBuilder();
        if (move.isCastling()) {
            sb.append(move.getTo().file() == 6 ? "O-O" : "O-O-O");
        } else {
            PieceType type = move.getPiece().getType();
            if (type == PieceType.PAWN) {
                if (move.isCapture()) {
                    sb.append(move.getFrom().fileChar());
                }
            } else {
                sb.append(type.symbol());
                sb.append(disambiguation(move, legalBefore));
            }
            if (move.isCapture()) {
                sb.append('x');
            }
            sb.append(move.getTo().toAlgebraic());
            if (move.isPromotion()) {
                sb.append('=').append(move.getPromotion().symbol());
            }
        }
        if (statusAfter == GameStatus.CHECKMATE) {
            sb.append('#');
        } else if (statusAfter == GameStatus.CHECK) {
            sb.append('+');
        }
        return sb.toString();
    }

    /** Thêm cột / hàng / cả hai khi có quân cùng loại khác cũng đi được tới ô đích. */
    private static String disambiguation(Move move, List<Move> legalBefore) {
        boolean ambiguous = false;
        boolean sameFile = false;
        boolean sameRank = false;
        for (Move other : legalBefore) {
            if (other.getTo().equals(move.getTo())
                    && !other.getFrom().equals(move.getFrom())
                    && other.getPiece().getType() == move.getPiece().getType()) {
                ambiguous = true;
                if (other.getFrom().file() == move.getFrom().file()) {
                    sameFile = true;
                }
                if (other.getFrom().rank() == move.getFrom().rank()) {
                    sameRank = true;
                }
            }
        }
        if (!ambiguous) {
            return "";
        }
        if (!sameFile) {
            return String.valueOf(move.getFrom().fileChar());
        }
        if (!sameRank) {
            return String.valueOf(move.getFrom().rankChar());
        }
        return move.getFrom().toAlgebraic();
    }
}
