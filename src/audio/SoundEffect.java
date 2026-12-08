package audio;

/**
 * Các hiệu ứng âm thanh của game. Tên file tương ứng trong resources/sounds
 * (nếu có) sẽ được ưu tiên dùng thay cho âm thanh tổng hợp.
 */
public enum SoundEffect {
    MOVE("move.wav"),
    CAPTURE("capture.wav"),
    CASTLE("castle.wav"),
    CHECK("check.wav"),
    PROMOTE("promote.wav"),
    GAME_END("game-end.wav"),
    SELECT("select.wav"),
    ILLEGAL("illegal.wav"),
    GAME_START("game-start.wav");

    private final String fileName;

    SoundEffect(String fileName) {
        this.fileName = fileName;
    }

    public String fileName() {
        return fileName;
    }
}
