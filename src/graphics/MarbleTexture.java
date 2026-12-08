package graphics;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.Random;

/**
 * Sinh texture vân đá cẩm thạch theo thủ tục (procedural) bằng value-noise nhiều tầng (fBm).
 * Toàn bộ bàn cờ dùng chung một trường nhiễu liên tục nên các ô trông như cắt ra từ
 * cùng một phiến đá. Texture được sinh một lần cho mỗi theme rồi cache lại.
 */
public final class MarbleTexture {

    private final int[] perm = new int[512];

    private MarbleTexture(long seed) {
        int[] p = new int[256];
        for (int i = 0; i < 256; i++) {
            p[i] = i;
        }
        Random rnd = new Random(seed);
        for (int i = 255; i > 0; i--) {
            int j = rnd.nextInt(i + 1);
            int t = p[i];
            p[i] = p[j];
            p[j] = t;
        }
        for (int i = 0; i < 512; i++) {
            perm[i] = p[i & 255];
        }
    }

    /**
     * Tạo ảnh bàn cờ 8x8 kích thước {@code size} pixel (size chia hết cho 8 là đẹp nhất).
     */
    public static BufferedImage createBoard(int size, BoardTheme theme, long seed) {
        MarbleTexture noise = new MarbleTexture(seed);
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
        double sq = size / 8.0;
        int[] row = new int[size];
        for (int y = 0; y < size; y++) {
            int screenRow = Math.min(7, (int) (y / sq));
            for (int x = 0; x < size; x++) {
                int screenCol = Math.min(7, (int) (x / sq));
                // Ô (0,0) trên-trái là a8 khi nhìn từ phía Trắng -> ô sáng
                boolean light = (screenRow + screenCol) % 2 == 0;
                Color base = light ? theme.lightSquare() : theme.darkSquare();
                row[x] = theme.marble()
                        ? noise.marblePixel(x / (double) size, y / (double) size, base, light)
                        : noise.flatPixel(x / (double) size, y / (double) size, base);
            }
            img.setRGB(0, y, size, 1, row, 0, size);
        }
        return img;
    }

    private int marblePixel(double u, double v, Color base, boolean light) {
        double turb = fbm(u * 5.0, v * 5.0, 5);
        double t = (u * 3.2 + v * 1.9) * Math.PI * 2 + turb * 7.5;
        double vein = Math.pow(1 - Math.abs(Math.sin(t)), 9);          // đường vân mảnh
        double cloud = fbm(u * 14 + 7.3, v * 14 + 1.1, 4) - 0.5;        // vệt mây nhẹ
        double grain = (hash(u * 911, v * 577) - 0.5) * 0.025;         // hạt mịn
        double shade = 1 + cloud * 0.09 + grain;
        double veinStrength = light ? -0.20 : 0.16;                    // ô sáng vân tối, ô tối vân sáng
        double f = shade + vein * veinStrength;
        return rgb(base.getRed() * f, base.getGreen() * f, base.getBlue() * f + (light ? 0 : vein * 4));
    }

    private int flatPixel(double u, double v, Color base) {
        double f = 1 + (fbm(u * 10, v * 10, 3) - 0.5) * 0.05;
        return rgb(base.getRed() * f, base.getGreen() * f, base.getBlue() * f);
    }

    private static int rgb(double r, double g, double b) {
        int ri = (int) Math.max(0, Math.min(255, r));
        int gi = (int) Math.max(0, Math.min(255, g));
        int bi = (int) Math.max(0, Math.min(255, b));
        return (ri << 16) | (gi << 8) | bi;
    }

    // ------------------------------------------------------------------ value noise

    private double fbm(double x, double y, int octaves) {
        double sum = 0;
        double amp = 0.5;
        double freq = 1;
        double norm = 0;
        for (int i = 0; i < octaves; i++) {
            sum += amp * valueNoise(x * freq, y * freq);
            norm += amp;
            amp *= 0.5;
            freq *= 2.03;
        }
        return sum / norm;
    }

    private double valueNoise(double x, double y) {
        int xi = (int) Math.floor(x);
        int yi = (int) Math.floor(y);
        double xf = x - xi;
        double yf = y - yi;
        double u = xf * xf * (3 - 2 * xf);
        double v = yf * yf * (3 - 2 * yf);
        double a = lattice(xi, yi);
        double b = lattice(xi + 1, yi);
        double c = lattice(xi, yi + 1);
        double d = lattice(xi + 1, yi + 1);
        return lerp(lerp(a, b, u), lerp(c, d, u), v);
    }

    private double lattice(int x, int y) {
        return perm[(perm[x & 255] + y) & 511] / 255.0;
    }

    private double hash(double x, double y) {
        return lattice((int) x, (int) y);
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }
}
