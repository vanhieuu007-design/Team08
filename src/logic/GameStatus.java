package logic;

/**
 * Trạng thái ván cờ sau mỗi nước đi.
 */
public enum GameStatus {
    ONGOING("In progress", false, false),
    CHECK("Check", false, false),
    CHECKMATE("Checkmate", true, false),
    STALEMATE("Stalemate", true, true),
    DRAW_FIFTY_MOVE("50-move rule", true, true),
    DRAW_THREEFOLD_REPETITION("Threefold repetition", true, true),
    DRAW_INSUFFICIENT_MATERIAL("Insufficient material", true, true);

    private final String description;
    private final boolean gameOver;
    private final boolean draw;

    GameStatus(String description, boolean gameOver, boolean draw) {
        this.description = description;
        this.gameOver = gameOver;
        this.draw = draw;
    }

    public String description() {
        return description;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public boolean isDraw() {
        return draw;
    }

    /** Vua của phe đang đi có đang bị chiếu không (CHECK hoặc CHECKMATE). */
    public boolean isKingAttacked() {
        return this == CHECK || this == CHECKMATE;
    }
}
