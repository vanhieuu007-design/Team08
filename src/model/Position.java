package model;

/**
 * Tọa độ một ô trên bàn cờ (bất biến).
 * <p>
 * file: cột 0..7 tương ứng a..h; rank: hàng 0..7 tương ứng 1..8.
 * Dùng {@link #of(int, int)} để lấy instance đã cache sẵn.
 */
public final class Position {

    private static final Position[][] CACHE = new Position[8][8];

    static {
        for (int f = 0; f < 8; f++) {
            for (int r = 0; r < 8; r++) {
                CACHE[f][r] = new Position(f, r);
            }
        }
    }

    private final int file;
    private final int rank;

    private Position(int file, int rank) {
        this.file = file;
        this.rank = rank;
    }

    /** Lấy ô (file, rank). Ném ngoại lệ nếu nằm ngoài bàn cờ. */
    public static Position of(int file, int rank) {
        if (!isInside(file, rank)) {
            throw new IllegalArgumentException("Ô nằm ngoài bàn cờ: " + file + "," + rank);
        }
        return CACHE[file][rank];
    }

    /** Chuyển từ ký hiệu đại số, ví dụ "e4". */
    public static Position fromAlgebraic(String text) {
        if (text == null || text.length() != 2) {
            throw new IllegalArgumentException("Ký hiệu ô không hợp lệ: " + text);
        }
        int file = text.charAt(0) - 'a';
        int rank = text.charAt(1) - '1';
        return of(file, rank);
    }

    public static boolean isInside(int file, int rank) {
        return file >= 0 && file < 8 && rank >= 0 && rank < 8;
    }

    /** Ô dịch chuyển (df, dr); trả về null nếu ra ngoài bàn cờ. */
    public Position offset(int df, int dr) {
        int f = file + df;
        int r = rank + dr;
        return isInside(f, r) ? CACHE[f][r] : null;
    }

    public int file() {
        return file;
    }

    public int rank() {
        return rank;
    }

    public boolean isLightSquare() {
        return (file + rank) % 2 != 0;
    }

    public char fileChar() {
        return (char) ('a' + file);
    }

    public char rankChar() {
        return (char) ('1' + rank);
    }

    public String toAlgebraic() {
        return "" + fileChar() + rankChar();
    }

    // Vì mọi Position đều lấy từ cache nên so sánh tham chiếu là đủ,
    // nhưng vẫn cài equals/hashCode đầy đủ cho an toàn.
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Position)) {
            return false;
        }
        Position other = (Position) o;
        return file == other.file && rank == other.rank;
    }

    @Override
    public int hashCode() {
        return file * 8 + rank;
    }

    @Override
    public String toString() {
        return toAlgebraic();
    }
}
