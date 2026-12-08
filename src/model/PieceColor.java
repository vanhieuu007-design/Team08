package model;
/*Màu quân cờ (phe chơi).*/
public enum PieceColor {
    WHITE("White", 1, 0),
    BLACK("Black", -1, 7);

    private final String displayName;
    private final int pawnDirection;
    private final int homeRank;

    PieceColor(String displayName, int pawnDirection, int homeRank) {
        this.displayName = displayName;
        this.pawnDirection = pawnDirection;
        this.homeRank = homeRank;
    }
    /** Phe đối phương. */
    public PieceColor opposite() {
        return this == WHITE ? BLACK : WHITE;
    }
    /** Hướng tiến của tốt theo trục hàng (rank): Trắng +1, Đen -1. */
    public int pawnDirection() {
        return pawnDirection;
    }
    /** Hàng cuối của phe (hàng đặt Vua, Xe...): Trắng = 0 (hàng 1), Đen = 7 (hàng 8). */
    public int homeRank() {
        return homeRank;
    }
    /** Hàng xuất phát của tốt. */
    public int pawnStartRank() {
        return homeRank + pawnDirection;
    }
    /** Hàng phong cấp của tốt. */
    public int promotionRank() {
        return opposite().homeRank();
    }
    public String displayName() {
        return displayName;
    }
}
