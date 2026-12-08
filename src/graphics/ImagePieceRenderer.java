package graphics;

import model.PieceColor;
import model.PieceType;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

/**
 * Vẽ quân cờ từ ảnh PNG trong thư mục resources/images, đặt tên theo quy ước:
 * wK.png, wQ.png, wR.png, wB.png, wN.png, wP.png, bK.png, ... (12 file).
 * <p>
 * Nếu thiếu bất kỳ ảnh nào, quân đó được vẽ bằng {@link VectorPieceRenderer} (fallback),
 * nên chương trình luôn chạy được kể cả khi không có ảnh.
 */
public class ImagePieceRenderer implements PieceRenderer {

    private final Map<PieceColor, Map<PieceType, BufferedImage>> sources = new EnumMap<>(PieceColor.class);
    private final Map<String, BufferedImage> scaledCache = new HashMap<>();
    private final PieceRenderer fallback;

    public ImagePieceRenderer(PieceRenderer fallback) {
        this.fallback = fallback;
        for (PieceColor color : PieceColor.values()) {
            Map<PieceType, BufferedImage> map = new EnumMap<>(PieceType.class);
            for (PieceType type : PieceType.values()) {
                BufferedImage img = load(fileName(type, color));
                if (img != null) {
                    map.put(type, img);
                }
            }
            sources.put(color, map);
        }
    }

    /** Có đủ cả 12 ảnh không. */
    public boolean isComplete() {
        return sources.values().stream().allMatch(m -> m.size() == PieceType.values().length);
    }

    /** Có ít nhất một ảnh không. */
    public boolean hasAnyImage() {
        return sources.values().stream().anyMatch(m -> !m.isEmpty());
    }

    @Override
    public BufferedImage getImage(PieceType type, PieceColor color, int size) {
        BufferedImage src = sources.get(color).get(type);
        if (src == null) {
            return fallback.getImage(type, color, size);
        }
        String key = type.name() + color.name() + size;
        return scaledCache.computeIfAbsent(key, k -> scale(src, size));
    }

    private static BufferedImage scale(BufferedImage src, int size) {
        BufferedImage out = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        int pad = Math.round(size * 0.06f);
        g.drawImage(src, pad, pad, size - 2 * pad, size - 2 * pad, null);
        g.dispose();
        return out;
    }

    private static String fileName(PieceType type, PieceColor color) {
        return (color == PieceColor.WHITE ? "w" : "b") + type.symbol() + ".png";
    }

    /** Tìm ảnh trên classpath (/images/...) rồi tới thư mục resources/images trên đĩa. */
    private static BufferedImage load(String name) {
        try (InputStream in = ImagePieceRenderer.class.getResourceAsStream("/images/" + name)) {
            if (in != null) {
                return ImageIO.read(in);
            }
        } catch (IOException ignored) {
            // thử tiếp trên đĩa
        }
        File file = new File("resources/images/" + name);
        if (file.isFile()) {
            try {
                return ImageIO.read(file);
            } catch (IOException ignored) {
                return null;
            }
        }
        return null;
    }
}
