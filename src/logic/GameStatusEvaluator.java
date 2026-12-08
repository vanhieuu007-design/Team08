package logic;

import model.Board;
import model.Piece;
import model.PieceColor;
import model.PieceType;
import model.Position;

import java.util.ArrayList;
import java.util.List;

/**
 * Đánh giá trạng thái ván cờ: chiếu, chiếu hết, hết nước đi (stalemate)
 * và các luật hòa (50 nước, lặp lại 3 lần, không đủ quân chiếu hết).
 */
public class GameStatusEvaluator {

    /** 50 nước của MỖI bên = 100 nửa nước (ply) không ăn quân, không đi tốt. */
    public static final int FIFTY_MOVE_PLIES = 100;
    public static final int REPETITION_LIMIT = 3;

    private final MoveValidator validator;

    public GameStatusEvaluator(MoveValidator validator) {
        this.validator = validator;
    }

    /**
     * @param sideToMove      phe chuẩn bị đi
     * @param halfmoveClock   số nửa nước kể từ lần ăn quân / đi tốt gần nhất
     * @param repetitionCount số lần thế cờ hiện tại đã xuất hiện (tính cả lần này)
     */
    public GameStatus evaluate(Board board, PieceColor sideToMove, int halfmoveClock, int repetitionCount) {
        boolean inCheck = validator.isInCheck(board, sideToMove);
        boolean hasMove = validator.hasAnyLegalMove(board, sideToMove);

        // Chiếu hết / hết nước được ưu tiên trước các luật hòa khác
        if (!hasMove) {
            return inCheck ? GameStatus.CHECKMATE : GameStatus.STALEMATE;
        }
        if (isInsufficientMaterial(board)) {
            return GameStatus.DRAW_INSUFFICIENT_MATERIAL;
        }
        if (repetitionCount >= REPETITION_LIMIT) {
            return GameStatus.DRAW_THREEFOLD_REPETITION;
        }
        if (halfmoveClock >= FIFTY_MOVE_PLIES) {
            return GameStatus.DRAW_FIFTY_MOVE;
        }
        return inCheck ? GameStatus.CHECK : GameStatus.ONGOING;
    }

    /**
     * Không bên nào còn đủ quân để chiếu hết:
     * K-K, K+B-K, K+N-K, và K+B(s)-K+B(s) khi mọi Tượng cùng màu ô.
     */
    public boolean isInsufficientMaterial(Board board) {
        List<Position> minorSquares = new ArrayList<>();
        List<Piece> minors = new ArrayList<>();
        for (PieceColor color : PieceColor.values()) {
            for (Position pos : board.getOccupiedSquares(color)) {
                Piece p = board.getPiece(pos);
                switch (p.getType()) {
                    case KING:
                        break;
                    case BISHOP:
                    case KNIGHT:
                        minors.add(p);
                        minorSquares.add(pos);
                        break;
                    default:
                        return false; // còn Tốt, Xe hoặc Hậu
                }
            }
        }
        if (minors.size() <= 1) {
            return true;
        }
        // Chỉ còn Tượng (không có Mã) và tất cả Tượng cùng màu ô
        Boolean firstColor = null;
        for (int i = 0; i < minors.size(); i++) {
            if (minors.get(i).getType() != PieceType.BISHOP) {
                return false;
            }
            boolean light = minorSquares.get(i).isLightSquare();
            if (firstColor == null) {
                firstColor = light;
            } else if (firstColor != light) {
                return false;
            }
        }
        return true;
    }
}
