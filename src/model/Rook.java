package model;

/** Xe: đi ngang / dọc không giới hạn. */
public class Rook extends SlidingPiece {

    private static final int[][] DIRECTIONS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    public Rook(PieceColor color) {
        super(color);
    }

    @Override
    public PieceType getType() {
        return PieceType.ROOK;
    }

    @Override
    protected int[][] directions() {
        return DIRECTIONS;
    }
}
