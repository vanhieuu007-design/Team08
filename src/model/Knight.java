package model;

/** Mã: nhảy hình chữ L, không bị chặn. */
public class Knight extends SteppingPiece {

    private static final int[][] OFFSETS = {
            {1, 2}, {2, 1}, {2, -1}, {1, -2},
            {-1, -2}, {-2, -1}, {-2, 1}, {-1, 2}
    };

    public Knight(PieceColor color) {
        super(color);
    }

    @Override
    public PieceType getType() {
        return PieceType.KNIGHT;
    }

    @Override
    protected int[][] offsets() {
        return OFFSETS;
    }
}
