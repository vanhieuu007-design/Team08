package ui;

import java.awt.Color;

/**
 * Bảng màu giao diện "Aurum": nền tối ấm, điểm nhấn vàng kim.
 */
public final class UiColors {

    public static final Color BACKGROUND = new Color(0x110F0D);
    public static final Color PANEL = new Color(0x1A1714);
    public static final Color CARD = new Color(0x231F1A);
    public static final Color CARD_HOVER = new Color(0x2C2721);
    public static final Color BORDER = new Color(0x3A3228);
    public static final Color GOLD = new Color(0xD4AF37);
    public static final Color GOLD_LIGHT = new Color(0xF3D98A);
    public static final Color GOLD_DARK = new Color(0x8C6D1F);
    public static final Color TEXT = new Color(0xEDE6D6);
    public static final Color TEXT_MUTED = new Color(0x9C9384);
    public static final Color DANGER = new Color(0xE5534B);
    public static final Color SUCCESS = new Color(0x7FBF7F);

    private UiColors() {
    }

    public static Color withAlpha(Color c, int alpha) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, alpha)));
    }

    public static Color blend(Color a, Color b, double t) {
        t = Math.max(0, Math.min(1, t));
        return new Color(
                (int) (a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t),
                (int) (a.getAlpha() + (b.getAlpha() - a.getAlpha()) * t));
    }
}
