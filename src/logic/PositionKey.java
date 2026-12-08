package logic;

import model.Board;
import model.Move;
import model.PieceColor;

/**
 * Tạo "khóa" nhận diện thế cờ để phát hiện lặp lại 3 lần.
 * Theo luật FIDE, hai thế cờ giống nhau khi: cùng xếp quân, cùng lượt đi,
 * cùng quyền nhập thành và cùng khả năng bắt tốt qua đường.
 */
public final class PositionKey {

    private PositionKey() {
    }

    public static String of(Board board, PieceColor sideToMove, MoveValidator validator) {
        StringBuilder sb = new StringBuilder(board.toPlacementFen());
        sb.append(' ').append(sideToMove == PieceColor.WHITE ? 'w' : 'b').append(' ');
        String castling = ""
                + (board.hasCastlingRight(PieceColor.WHITE, true) ? "K" : "")
                + (board.hasCastlingRight(PieceColor.WHITE, false) ? "Q" : "")
                + (board.hasCastlingRight(PieceColor.BLACK, true) ? "k" : "")
                + (board.hasCastlingRight(PieceColor.BLACK, false) ? "q" : "");
        sb.append(castling.isEmpty() ? "-" : castling).append(' ');
        // Chỉ tính ô en passant nếu thực sự có nước bắt tốt qua đường hợp lệ
        String ep = "-";
        if (board.getEnPassantTarget() != null) {
            for (Move m : validator.allLegalMoves(board, sideToMove)) {
                if (m.isEnPassant()) {
                    ep = board.getEnPassantTarget().toAlgebraic();
                    break;
                }
            }
        }
        sb.append(ep);
        return sb.toString();
    }
}
