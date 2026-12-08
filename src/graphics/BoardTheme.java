package graphics;

import java.awt.Color;
import java.util.List;

/**
 * Bảng màu bàn cờ (bất biến). Có sẵn vài theme; thêm theme mới chỉ cần thêm hằng số
 * vào {@link #PRESETS} - không phải sửa code vẽ (Open/Closed Principle).
 */
public final class BoardTheme {

    public static final BoardTheme AURUM_MARBLE = new BoardTheme("Aurum Marble",
            new Color(0xECE6DA), new Color(0x8C919A), true,
            new Color(0x2A2118), new Color(0xD4AF37),
            new Color(212, 175, 55, 105), new Color(235, 200, 80, 150));

    public static final BoardTheme WALNUT = new BoardTheme("Walnut & Gold",
            new Color(0xEED8B4), new Color(0xA8774E), true,
            new Color(0x2B1C10), new Color(0xD4AF37),
            new Color(232, 196, 64, 115), new Color(250, 214, 92, 160));

    public static final BoardTheme EMERALD = new BoardTheme("Emerald Night",
            new Color(0xE4E8DA), new Color(0x557A63), false,
            new Color(0x15201A), new Color(0xC9A54C),
            new Color(214, 192, 70, 110), new Color(240, 214, 96, 150));

    public static final BoardTheme MIDNIGHT = new BoardTheme("Midnight Blue",
            new Color(0xDCE3EA), new Color(0x58708A), true,
            new Color(0x111923), new Color(0xC9A54C),
            new Color(212, 175, 55, 100), new Color(240, 205, 90, 150));

    // Bộ theme mở rộng: mỗi chế độ chơi có thể chọn một bản sắc bàn cờ riêng.
    public static final BoardTheme ROYAL_GOLD = new BoardTheme("Royal Gold",
            new Color(0xF2E4C5), new Color(0x9B713B), true,
            new Color(0x241A12), new Color(0xF0C45A),
            new Color(240, 190, 75, 115), new Color(255, 220, 115, 165));
    public static final BoardTheme NEON_CYAN = new BoardTheme("Neon Cyber",
            new Color(0xC5F4F3), new Color(0x277D89), false,
            new Color(0x071B27), new Color(0x35E8F4),
            new Color(53, 232, 244, 100), new Color(100, 255, 255, 155));
    public static final BoardTheme INFERNO = new BoardTheme("Inferno",
            new Color(0xF4D5B7), new Color(0xA94B3D), false,
            new Color(0x281313), new Color(0xFF795E),
            new Color(255, 105, 75, 105), new Color(255, 170, 115, 165));
    public static final BoardTheme FOREST = new BoardTheme("Mystic Forest",
            new Color(0xDCE8C8), new Color(0x527A52), true,
            new Color(0x122317), new Color(0xA8D878),
            new Color(160, 220, 105, 105), new Color(205, 245, 145, 160));
    public static final BoardTheme SLATE = new BoardTheme("Tournament Slate",
            new Color(0xE2E5E9), new Color(0x687789), false,
            new Color(0x171D27), new Color(0xA9C7E8),
            new Color(125, 170, 220, 105), new Color(180, 215, 250, 160));

    public static final List<BoardTheme> PRESETS = List.of(
            AURUM_MARBLE, WALNUT, EMERALD, MIDNIGHT,
            ROYAL_GOLD, NEON_CYAN, INFERNO, FOREST, SLATE);

    private final String name;
    private final Color lightSquare;
    private final Color darkSquare;
    private final boolean marble;
    private final Color frame;
    private final Color accent;
    private final Color lastMove;
    private final Color selected;

    public BoardTheme(String name, Color lightSquare, Color darkSquare, boolean marble,
                      Color frame, Color accent, Color lastMove, Color selected) {
        this.name = name;
        this.lightSquare = lightSquare;
        this.darkSquare = darkSquare;
        this.marble = marble;
        this.frame = frame;
        this.accent = accent;
        this.lastMove = lastMove;
        this.selected = selected;
    }

    public String name() {
        return name;
    }

    public Color lightSquare() {
        return lightSquare;
    }

    public Color darkSquare() {
        return darkSquare;
    }

    /** Có dùng vân đá cẩm thạch không (false = màu phẳng). */
    public boolean marble() {
        return marble;
    }

    public Color frame() {
        return frame;
    }

    public Color accent() {
        return accent;
    }

    public Color lastMove() {
        return lastMove;
    }

    public Color selected() {
        return selected;
    }

    /** Màu chữ tọa độ trên ô sáng / tối (dùng màu của ô đối diện như lichess). */
    public Color coordinateOn(boolean lightSquareBg) {
        return lightSquareBg ? darkSquare.darker() : lightSquare;
    }

    @Override
    public String toString() {
        return name;
    }
}
