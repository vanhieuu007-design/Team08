package model;

/** Hậu: kết hợp Xe và Tượng. */
public class Queen extends SlidingPiece {

    private static final int[][] DIRECTIONS = {
            {1, 0}, {-1, 0}, {0, 1}, {0, -1},
            {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
    };

    public Queen(PieceColor color) {
        super(color);
    }

    @Override
    public PieceType getType() {
        return PieceType.QUEEN;
    }

    @Override
    protected int[][] directions() {
        return DIRECTIONS;
    }
}
