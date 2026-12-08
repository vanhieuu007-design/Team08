package logic;

import model.Board;
import model.FenParser;
import model.Move;
import model.Piece;
import model.PieceColor;
import model.PieceType;
import model.Position;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** A small self-contained chess opponent using minimax and alpha-beta pruning. */
public final class ChessAi {
    private static final int MATE = 100_000;
    private final MoveValidator validator = new MoveValidator();
    private final PieceColor aiColor;
    private final int depth;

    public ChessAi(PieceColor aiColor, int depth) {
        if (aiColor == null) throw new IllegalArgumentException("AI color is required");
        this.aiColor = aiColor;
        this.depth = Math.max(1, Math.min(depth, 5));
    }

    /** Returns the best legal move in UCI notation, or empty if the game has ended. */
    public Optional<String> chooseMove(String fen) {
        FenParser.FenPosition parsed = FenParser.parse(fen);
        Board board = parsed.board();
        PieceColor turn = parsed.sideToMove();
        List<Move> moves = validator.allLegalMoves(board, turn);
        if (moves.isEmpty()) return Optional.empty();
        boolean maximizing = turn == aiColor;
        Move best = null;
        int bestScore = maximizing ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        int alpha = Integer.MIN_VALUE + 1, beta = Integer.MAX_VALUE;
        for (Move move : ordered(moves)) {
            board.makeMove(move);
            int score = search(board, turn.opposite(), depth - 1, alpha, beta, 1);
            board.undoMove(move);
            if ((maximizing && score > bestScore) || (!maximizing && score < bestScore)) {
                bestScore = score;
                best = move;
            }
            if (maximizing) alpha = Math.max(alpha, bestScore); else beta = Math.min(beta, bestScore);
        }
        return best == null ? Optional.empty() : Optional.of(best.toUci());
    }

    private int search(Board board, PieceColor turn, int remaining, int alpha, int beta, int ply) {
        List<Move> moves = validator.allLegalMoves(board, turn);
        if (moves.isEmpty()) {
            if (validator.isInCheck(board, turn)) {
                return turn == aiColor ? -MATE + ply : MATE - ply;
            }
            return 0;
        }
        if (remaining == 0) return evaluate(board);
        boolean maximizing = turn == aiColor;
        int best = maximizing ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        for (Move move : ordered(moves)) {
            board.makeMove(move);
            int score = search(board, turn.opposite(), remaining - 1, alpha, beta, ply + 1);
            board.undoMove(move);
            if (maximizing) {
                best = Math.max(best, score);
                alpha = Math.max(alpha, best);
            } else {
                best = Math.min(best, score);
                beta = Math.min(beta, best);
            }
            if (alpha >= beta) break;
        }
        return best;
    }

    private List<Move> ordered(List<Move> moves) {
        List<Move> copy = new ArrayList<>(moves);
        copy.sort(Comparator.comparingInt(this::movePriority).reversed());
        return copy;
    }

    private int movePriority(Move move) {
        int score = move.isCapture() ? 10 * move.getCaptured().getType().value() - move.getPiece().getType().value() : 0;
        if (move.isPromotion()) score += 80 + move.getPromotion().value();
        return score;
    }

    /** Material plus a modest centralization bonus; positive scores favor the AI. */
    private int evaluate(Board board) {
        int score = 0;
        for (PieceColor color : PieceColor.values()) {
            int sign = color == aiColor ? 1 : -1;
            for (Position square : board.getOccupiedSquares(color)) {
                Piece piece = board.getPiece(square);
                PieceType type = piece.getType();
                score += sign * type.value() * 100;
                if (type == PieceType.KNIGHT || type == PieceType.BISHOP || type == PieceType.QUEEN) {
                    int centerDistance = Math.abs(3 - square.file()) + Math.abs(3 - square.rank());
                    score += sign * (6 - centerDistance) * (type == PieceType.KNIGHT ? 4 : 2);
                }
            }
        }
        return score;
    }
}
