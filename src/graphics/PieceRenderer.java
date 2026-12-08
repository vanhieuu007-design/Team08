package graphics;

import model.PieceColor;
import model.PieceType;

import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/**
 * Strategy vẽ quân cờ. Có 2 cài đặt:
 * <ul>
 *     <li>{@link VectorPieceRenderer} - tự vẽ bằng Graphics2D (mặc định, không cần file ảnh),</li>
 *     <li>{@link ImagePieceRenderer} - dùng ảnh PNG trong resources/images nếu có.</li>
 * </ul>
 * Phần còn lại của chương trình chỉ phụ thuộc vào interface này (Dependency Inversion).
 */
public interface PieceRenderer {

    /** Ảnh quân cờ kích thước size x size (nên được cache). */
    BufferedImage getImage(PieceType type, PieceColor color, int size);

    /** Vẽ quân cờ có tâm tại (cx, cy). */
    default void draw(Graphics2D g, PieceType type, PieceColor color, double cx, double cy, double size) {
        int s = Math.max(1, (int) Math.round(size));
        double ds = deviceScale(g);
        int x = (int) Math.round(cx - s / 2.0);
        int y = (int) Math.round(cy - s / 2.0);
        if (ds > 1.01) {
            // Màn hình HiDPI (Windows 125%/150%, Retina): vẽ ảnh độ phân giải cao rồi thu về kích thước logic
            BufferedImage hi = getImage(type, color, (int) Math.round(s * ds));
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(hi, x, y, s, s, null);
            g2.dispose();
        } else {
            g.drawImage(getImage(type, color, s), x, y, null);
        }
    }

    /** Hệ số scale của màn hình (1.0 với màn hình thường). */
    static double deviceScale(Graphics2D g) {
        java.awt.GraphicsConfiguration gc = g.getDeviceConfiguration();
        double s = gc == null ? 1.0 : gc.getDefaultTransform().getScaleX();
        return Math.max(1.0, Math.min(4.0, s));
    }

    /**
     * Vẽ quân cờ có biến đổi (dùng cho animation).
     *
     * @param scale    tỉ lệ phóng (1 = bình thường)
     * @param alpha    độ trong suốt 0..1
     * @param rotation góc xoay (radian), xoay quanh điểm chân quân
     */
    default void drawTransformed(Graphics2D g, PieceType type, PieceColor color,
                                 double cx, double cy, double size,
                                 double scale, double alpha, double rotation) {
        if (alpha <= 0.001 || scale <= 0.001) {
            return;
        }
        int s = Math.max(1, (int) Math.round(size));
        double ds = deviceScale(g);
        BufferedImage img = getImage(type, color, (int) Math.round(s * ds));
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) Math.min(1.0, alpha)));
            double pivotY = s * 0.38; // chân quân nằm dưới tâm
            g2.translate(cx, cy + pivotY);
            if (rotation != 0) {
                g2.rotate(rotation);
            }
            g2.scale(scale, scale);
            g2.drawImage(img, -s / 2, (int) Math.round(-s / 2.0 - pivotY), s, s, null);
        } finally {
            g2.dispose();
        }
    }
}
