package model;

/** Tượng: đi chéo không giới hạn. */
public class Bishop extends SlidingPiece {

    private static final int[][] DIRECTIONS = {{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};

    public Bishop(PieceColor color) {
        super(color);
    }

    @Override
    public PieceType getType() {
        return PieceType.BISHOP;
    }

    @Override
    protected int[][] directions() {
        return DIRECTIONS;
    }
}
