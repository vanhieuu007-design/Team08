package logic;

import model.Move;
import model.PieceColor;

/**
 * Bản ghi một nước đi đã thực hiện trong ván: nước đi, ký hiệu SAN,
 * và các trạng thái cần thiết để hoàn tác (undo) chính xác.
 */
public final class MoveRecord {

    private final Move move;
    private final String san;
    private final PieceColor color;
    private final int moveNumber;
    private final int previousHalfmoveClock;
    private final String positionKeyAfter;
    private final GameStatus statusAfter;

    public MoveRecord(Move move, String san, PieceColor color, int moveNumber,
                      int previousHalfmoveClock, String positionKeyAfter, GameStatus statusAfter) {
        this.move = move;
        this.san = san;
        this.color = color;
        this.moveNumber = moveNumber;
        this.previousHalfmoveClock = previousHalfmoveClock;
        this.positionKeyAfter = positionKeyAfter;
        this.statusAfter = statusAfter;
    }

    public Move getMove() {
        return move;
    }

    public String getSan() {
        return san;
    }

    public PieceColor getColor() {
        return color;
    }

    /** Số thứ tự nước (1, 2, 3...) - nước của Trắng và Đen cùng số. */
    public int getMoveNumber() {
        return moveNumber;
    }

    public int getPreviousHalfmoveClock() {
        return previousHalfmoveClock;
    }

    public String getPositionKeyAfter() {
        return positionKeyAfter;
    }

    public GameStatus getStatusAfter() {
        return statusAfter;
    }

    @Override
    public String toString() {
        return moveNumber + (color == PieceColor.WHITE ? ". " : "... ") + san;
    }
}
