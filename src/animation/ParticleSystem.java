package animation;

import graphics.BoardGeometry;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Hệ hạt sáng đơn giản (tia lửa vàng kim) dùng cho hiệu ứng ăn quân, phong cấp, chiếu hết.
 * Tọa độ hạt tính theo "đơn vị ô" của màn hình nên không phụ thuộc kích thước cửa sổ.
 * Dùng composition: các animation chứa một ParticleSystem thay vì kế thừa.
 */
public class ParticleSystem {

    /** Bảng màu tia lửa vàng kim. */
    public static final Color[] GOLD = {
            new Color(255, 236, 170), new Color(255, 214, 102), new Color(246, 182, 60), new Color(255, 160, 40)
    };
    public static final Color[] CRIMSON = {
            new Color(255, 190, 170), new Color(255, 110, 90), new Color(230, 60, 50), new Color(255, 214, 102)
    };

    private static final class Particle {
        double x;
        double y;
        double vx;
        double vy;
        double life;
        final double maxLife;
        final double size;
        final Color color;

        Particle(double x, double y, double vx, double vy, double life, double size, Color color) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.life = life;
            this.maxLife = life;
            this.size = size;
            this.color = color;
        }
    }

    private final List<Particle> particles = new ArrayList<>();
    private final Random random = new Random();
    private final double gravity;
    private long lastUpdate = -1;

    public ParticleSystem(double gravity) {
        this.gravity = gravity;
    }

    /** Bắn một chùm hạt tỏa tròn tại (cx, cy) theo đơn vị ô. */
    public void burst(double cx, double cy, int count, double speed, Color[] palette) {
        for (int i = 0; i < count; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double v = speed * (0.35 + random.nextDouble() * 0.85);
            double life = 0.45 + random.nextDouble() * 0.55;
            double size = 0.03 + random.nextDouble() * 0.055;
            Color c = palette[random.nextInt(palette.length)];
            particles.add(new Particle(cx, cy, Math.cos(angle) * v, Math.sin(angle) * v - speed * 0.25, life, size, c));
        }
    }

    public void update(long nowMillis) {
        if (lastUpdate < 0) {
            lastUpdate = nowMillis;
            return;
        }
        double dt = Math.min(0.05, (nowMillis - lastUpdate) / 1000.0);
        lastUpdate = nowMillis;
        Iterator<Particle> it = particles.iterator();
        while (it.hasNext()) {
            Particle p = it.next();
            p.vy += gravity * dt;
            double drag = Math.pow(0.18, dt); // giảm tốc theo thời gian
            p.vx *= drag;
            p.vy *= drag;
            p.x += p.vx * dt;
            p.y += p.vy * dt;
            p.life -= dt;
            if (p.life <= 0) {
                it.remove();
            }
        }
    }

    public boolean isAlive() {
        return !particles.isEmpty();
    }

    public void render(Graphics2D g, BoardGeometry geo) {
        if (particles.isEmpty()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        double s = geo.squareSize();
        for (Particle p : particles) {
            double t = p.life / p.maxLife;           // 1 -> 0
            int alpha = (int) (255 * Math.min(1, t * 1.4));
            double px = geo.unitToPixelX(p.x);
            double py = geo.unitToPixelY(p.y);
            double r = p.size * s * (0.6 + 0.4 * t);
            // quầng sáng
            g2.setColor(new Color(p.color.getRed(), p.color.getGreen(), p.color.getBlue(), alpha / 5));
            g2.fill(new Ellipse2D.Double(px - r * 2.6, py - r * 2.6, r * 5.2, r * 5.2));
            // vệt tia lửa theo hướng bay
            g2.setStroke(new BasicStroke((float) Math.max(1, r), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(p.color.getRed(), p.color.getGreen(), p.color.getBlue(), alpha));
            g2.draw(new Line2D.Double(px, py, px - p.vx * s * 0.035, py - p.vy * s * 0.035));
            // lõi sáng
            g2.setColor(new Color(255, 250, 230, alpha));
            g2.fill(new Ellipse2D.Double(px - r / 2, py - r / 2, r, r));
        }
        g2.dispose();
    }
}
