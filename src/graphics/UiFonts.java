package graphics;

import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Chọn font đẹp nhất có sẵn trên máy (Windows / macOS / Linux) với danh sách dự phòng.
 */
public final class UiFonts {

    private static final Set<String> AVAILABLE = new HashSet<>(Arrays.asList(
            GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));

    private static final String SANS = pick("Segoe UI", "Inter", "SF Pro Text", "Helvetica Neue",
            "Open Sans", "DejaVu Sans", "Arial", Font.SANS_SERIF);
    private static final String SERIF = pick("Georgia", "Gelasio", "Cambria", "Palatino Linotype",
            "Book Antiqua", "DejaVu Serif", "Times New Roman", Font.SERIF);
    private static final String MONO = pick("Cascadia Mono", "Consolas", "JetBrains Mono", "Menlo",
            "DejaVu Sans Mono", Font.MONOSPACED);

    private UiFonts() {
    }

    private static String pick(String... candidates) {
        for (String c : candidates) {
            if (AVAILABLE.contains(c)) {
                return c;
            }
        }
        return candidates[candidates.length - 1];
    }

    public static Font sans(int style, float size) {
        return new Font(SANS, style, 12).deriveFont(size);
    }

    public static Font serif(int style, float size) {
        return new Font(SERIF, style, 12).deriveFont(size);
    }

    public static Font mono(int style, float size) {
        return new Font(MONO, style, 12).deriveFont(size);
    }
}
