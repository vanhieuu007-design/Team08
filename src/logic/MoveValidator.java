package logic;

import model.Board;
import model.Move;
import model.Piece;
import model.PieceColor;
import model.Position;

import java.util.ArrayList;
import java.util.List;

/**
 * Kiểm tra tính hợp lệ THỰC SỰ của nước đi theo luật cờ vua:
 * <ul>
 *   <li>Lấy các nước "giả hợp lệ" từ chính quân cờ (đa hình qua {@link Piece}),</li>
 *   <li>Loại bỏ nước khiến Vua phe mình bị chiếu (kể cả quân bị ghim, bắt tốt qua đường lộ Vua),</li>
 *   <li>Kiểm tra nhập thành: Vua không đang bị chiếu, không đi qua / đến ô bị tấn công.</li>
 * </ul>
 * Lớp không giữ trạng thái nên có thể dùng chung (stateless service).
 */
public class MoveValidator {

    /** Ô {@code square} có bị phe {@code byColor} tấn công không. */
    public boolean isSquareAttacked(Board board, Position square, PieceColor byColor) {
        for (Position from : board.getOccupiedSquares(byColor)) {
            Piece attacker = board.getPiece(from);
            if (attacker.attacks(board, from, square)) {
                return true;
            }
        }
        return false;
    }

    /** Vua của phe {@code color} có đang bị chiếu không. */
    public boolean isInCheck(Board board, PieceColor color) {
        Position king = board.findKing(color);
        return king != null && isSquareAttacked(board, king, color.opposite());
    }

    /** Các nước đi hợp lệ của quân tại ô {@code from} (rỗng nếu không phải quân của phe đang đi). */
    public List<Move> legalMovesFrom(Board board, Position from, PieceColor sideToMove) {
        Piece piece = board.getPiece(from);
        if (piece == null || piece.getColor() != sideToMove) {
            return new ArrayList<>();
        }
        List<Move> result = new ArrayList<>();
        for (Move move : piece.generatePseudoLegalMoves(board, from)) {
            if (isLegal(board, move)) {
                result.add(move);
            }
        }
        return result;
    }

    /** Toàn bộ nước đi hợp lệ của một phe. */
    public List<Move> allLegalMoves(Board board, PieceColor side) {
        List<Move> result = new ArrayList<>();
        for (Position from : board.getOccupiedSquares(side)) {
            result.addAll(legalMovesFrom(board, from, side));
        }
        return result;
    }

    /** Phe {@code side} còn ít nhất một nước hợp lệ không (dừng sớm khi tìm thấy). */
    public boolean hasAnyLegalMove(Board board, PieceColor side) {
        for (Position from : board.getOccupiedSquares(side)) {
            Piece piece = board.getPiece(from);
            for (Move move : piece.generatePseudoLegalMoves(board, from)) {
                if (isLegal(board, move)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Kiểm tra một nước giả hợp lệ có thực sự hợp lệ không. */
    public boolean isLegal(Board board, Move move) {
        PieceColor color = move.getPiece().getColor();
        if (move.isCastling() && !isCastlingSafe(board, move, color)) {
            return false;
        }
        board.makeMove(move);
        boolean kingSafe = !isInCheck(board, color);
        board.undoMove(move);
        return kingSafe;
    }

    /** Vua không đang bị chiếu và không đi qua ô bị tấn công (ô đích được kiểm tra ở isLegal). */
    private boolean isCastlingSafe(Board board, Move move, PieceColor color) {
        PieceColor enemy = color.opposite();
        if (isSquareAttacked(board, move.getFrom(), enemy)) {
            return false;
        }
        int step = Integer.signum(move.getTo().file() - move.getFrom().file());
        Position passThrough = move.getFrom().offset(step, 0);
        return !isSquareAttacked(board, passThrough, enemy);
    }
}
