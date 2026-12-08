package graphics;

import model.PieceColor;
import model.PieceType;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.GeneralPath;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.QuadCurve2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Vẽ quân cờ dạng vector bằng Graphics2D - không cần file ảnh, sắc nét ở mọi kích thước.
 * <p>
 * Mỗi quân được thiết kế trong hệ tọa độ 100x100: silhouette là hợp (Area) của
 * các hình cơ bản, tô gradient (ngà cho Trắng, gỗ mun cho Đen), viền, ánh sáng
 * phản chiếu và các đường chi tiết (Đen có viền vàng kim - bản sắc "Aurum").
 * Ảnh được cache theo (loại, màu, kích thước) nên chi phí vẽ mỗi frame rất thấp.
 */
public class VectorPieceRenderer implements PieceRenderer {

    private static final float OUTLINE = 2.6f;

    private final Map<String, BufferedImage> cache = new HashMap<>();
    private final Map<PieceType, Shape> silhouettes = new EnumMap<>(PieceType.class);
    private final Map<PieceType, List<Shape>> details = new EnumMap<>(PieceType.class);

    public VectorPieceRenderer() {
        for (PieceType type : PieceType.values()) {
            List<Shape> detail = new ArrayList<>();
            silhouettes.put(type, buildSilhouette(type, detail));
            details.put(type, detail);
        }
    }

    @Override
    public BufferedImage getImage(PieceType type, PieceColor color, int size) {
        String key = type.name() + color.name() + size;
        BufferedImage img = cache.get(key);
        if (img == null) {
            if (cache.size() > 400) {
                cache.clear(); // tránh cache phình to khi resize liên tục
            }
            img = render(type, color, size);
            cache.put(key, img);
        }
        return img;
    }

    // ================================================================== render

    private BufferedImage render(PieceType type, PieceColor color, int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.scale(size / 100.0, size / 100.0);

        boolean white = color == PieceColor.WHITE;
        Shape body = silhouettes.get(type);

        // 1. Bóng đổ mềm dưới chân
        RadialGradientPaint shadow = new RadialGradientPaint(
                new Point2D.Double(50, 90), 34, new Point2D.Double(50, 90),
                new float[]{0f, 1f}, new Color[]{new Color(0, 0, 0, 95), new Color(0, 0, 0, 0)},
                java.awt.MultipleGradientPaint.CycleMethod.NO_CYCLE);
        Graphics2D gs = (Graphics2D) g.create();
        gs.scale(1, 0.28);
        gs.translate(0, 90 / 0.28 - 90);
        gs.setPaint(shadow);
        gs.fill(new Ellipse2D.Double(14, 70, 72, 40));
        gs.dispose();

        // 2. Thân quân: gradient theo chiều ngang tạo cảm giác khối tròn
        Color[] stops = white
                ? new Color[]{new Color(0xFFFDF7), new Color(0xF3EBDD), new Color(0xD9CDB6), new Color(0xA89A80)}
                : new Color[]{new Color(0x5E5A63), new Color(0x36333A), new Color(0x1E1C21), new Color(0x0C0B0D)};
        g.setPaint(new LinearGradientPaint(20, 0, 82, 0, new float[]{0f, 0.35f, 0.7f, 1f}, stops));
        g.fill(body);

        // 3. Ánh sáng phản chiếu bên trái (gloss)
        Graphics2D gl = (Graphics2D) g.create();
        gl.clip(body);
        gl.setPaint(new LinearGradientPaint(20, 0, 50, 0, new float[]{0f, 1f},
                new Color[]{new Color(255, 255, 255, white ? 150 : 70), new Color(255, 255, 255, 0)}));
        gl.fill(new Rectangle2D.Double(0, 0, 100, 100));
        // tối dần phía chân
        gl.setPaint(new LinearGradientPaint(0, 60, 0, 92, new float[]{0f, 1f},
                new Color[]{new Color(0, 0, 0, 0), new Color(0, 0, 0, white ? 45 : 60)}));
        gl.fill(new Rectangle2D.Double(0, 0, 100, 100));
        gl.dispose();

        // 4. Viền ngoài
        g.setStroke(new BasicStroke(OUTLINE, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(white ? new Color(0x2A2219) : new Color(0x050505));
        g.draw(body);

        // 5. Chi tiết: Trắng viền nâu sẫm, Đen viền vàng kim
        g.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(white ? new Color(0x3B2F22) : new Color(0xD4AF37));
        for (Shape d : details.get(type)) {
            g.draw(d);
        }
        // Đen: viền sáng mảnh bên trong để nổi khối trên nền tối
        if (!white) {
            Graphics2D gr = (Graphics2D) g.create();
            gr.clip(body);
            gr.setStroke(new BasicStroke(1.6f));
            gr.setColor(new Color(212, 175, 55, 70));
            gr.draw(body);
            gr.dispose();
        }
        g.dispose();
        return img;
    }

    // ================================================================== hình dáng

    private static Area base(double width) {
        double x = 50 - width / 2;
        Area a = new Area(new RoundRectangle2D.Double(x, 80, width, 10, 6, 6));
        a.add(new Area(new RoundRectangle2D.Double(x + 6, 74, width - 12, 8, 5, 5)));
        return a;
    }

    private Shape buildSilhouette(PieceType type, List<Shape> detail) {
        switch (type) {
            case PAWN:
                return pawn(detail);
            case ROOK:
                return rook(detail);
            case KNIGHT:
                return knight(detail);
            case BISHOP:
                return bishop(detail);
            case QUEEN:
                return queen(detail);
            case KING:
            default:
                return king(detail);
        }
    }

    private Shape pawn(List<Shape> detail) {
        Area a = base(50);
        GeneralPath body = new GeneralPath();
        body.moveTo(33, 76);
        body.quadTo(42, 66, 43, 50);
        body.lineTo(57, 50);
        body.quadTo(58, 66, 67, 76);
        body.closePath();
        a.add(new Area(body));
        a.add(new Area(new Ellipse2D.Double(36, 45, 28, 9)));
        a.add(new Area(new Ellipse2D.Double(37, 21, 26, 26)));
        detail.add(new Line2D.Double(31, 81, 69, 81));
        detail.add(new QuadCurve2D.Double(40, 50, 50, 53, 60, 50));
        return a;
    }

    private Shape rook(List<Shape> detail) {
        Area a = base(62);
        GeneralPath body = new GeneralPath();
        body.moveTo(29, 76);
        body.lineTo(33, 42);
        body.lineTo(67, 42);
        body.lineTo(71, 76);
        body.closePath();
        a.add(new Area(body));
        a.add(new Area(new RoundRectangle2D.Double(26, 36, 48, 9, 3, 3)));
        Area top = new Area(new RoundRectangle2D.Double(27, 17, 46, 22, 3, 3));
        top.subtract(new Area(new Rectangle2D.Double(36.5, 14, 7, 10)));
        top.subtract(new Area(new Rectangle2D.Double(56.5, 14, 7, 10)));
        a.add(top);
        detail.add(new Line2D.Double(26, 81, 74, 81));
        detail.add(new Line2D.Double(31, 69, 69, 69));
        detail.add(new Line2D.Double(28, 45, 72, 45));
        detail.add(new Line2D.Double(30, 36, 70, 36));
        return a;
    }

    private Shape bishop(List<Shape> detail) {
        Area a = base(54);
        GeneralPath body = new GeneralPath();
        body.moveTo(34, 76);
        body.quadTo(43, 64, 43, 50);
        body.lineTo(57, 50);
        body.quadTo(57, 64, 66, 76);
        body.closePath();
        a.add(new Area(body));
        a.add(new Area(new Ellipse2D.Double(34, 45, 32, 9)));
        GeneralPath mitre = new GeneralPath();
        mitre.moveTo(50, 13);
        mitre.curveTo(64, 22, 67, 37, 60, 47);
        mitre.lineTo(40, 47);
        mitre.curveTo(33, 37, 36, 22, 50, 13);
        mitre.closePath();
        a.add(new Area(mitre));
        a.add(new Area(new Ellipse2D.Double(45.5, 6, 9, 9)));
        detail.add(new Line2D.Double(28, 81, 72, 81));
        detail.add(new Line2D.Double(56, 23, 48, 35));
        detail.add(new QuadCurve2D.Double(38, 50, 50, 54, 62, 50));
        return a;
    }

    private Shape knight(List<Shape> detail) {
        Area a = base(58);
        GeneralPath head = new GeneralPath();
        head.moveTo(30, 76);
        head.curveTo(31, 64, 38, 57, 45, 52);   // ngực -> cổ trước
        head.curveTo(40, 54, 33, 57, 27, 60);   // dưới hàm
        head.curveTo(20, 63, 14, 59, 15, 53);   // cằm / mõm dưới
        head.curveTo(16, 48, 19, 45, 23, 42);   // mõm trước
        head.lineTo(36, 27);                    // sống mũi
        head.curveTo(39, 22, 43, 19, 46, 18);   // trán
        head.lineTo(49, 8);                     // tai trước
        head.lineTo(55, 17);                    // tai sau
        head.curveTo(68, 20, 76, 32, 76, 48);   // gáy / bờm
        head.curveTo(76, 60, 73, 68, 71, 76);   // lưng xuống chân
        head.closePath();
        a.add(new Area(head));
        detail.add(new Line2D.Double(27, 81, 73, 81));
        detail.add(new Ellipse2D.Double(36, 29, 4.5, 4.5));                 // mắt
        detail.add(new QuadCurve2D.Double(19, 51, 21, 48, 24, 49));          // lỗ mũi
        detail.add(new QuadCurve2D.Double(57, 21, 70, 34, 68, 62));          // bờm
        detail.add(new QuadCurve2D.Double(62, 24, 72, 38, 71, 54));
        return a;
    }

    private Shape queen(List<Shape> detail) {
        Area a = base(62);
        GeneralPath crown = new GeneralPath();
        crown.moveTo(31, 76);
        crown.lineTo(21, 30);
        crown.lineTo(34, 51);
        crown.lineTo(36, 24);
        crown.lineTo(45, 48);
        crown.lineTo(50, 19);
        crown.lineTo(55, 48);
        crown.lineTo(64, 24);
        crown.lineTo(66, 51);
        crown.lineTo(79, 30);
        crown.lineTo(69, 76);
        crown.closePath();
        a.add(new Area(crown));
        double[][] balls = {{21, 28}, {36, 21}, {50, 16}, {64, 21}, {79, 28}};
        for (double[] b : balls) {
            a.add(new Area(new Ellipse2D.Double(b[0] - 4.5, b[1] - 4.5, 9, 9)));
        }
        detail.add(new Line2D.Double(26, 81, 74, 81));
        detail.add(new QuadCurve2D.Double(32, 69, 50, 73, 68, 69));
        detail.add(new QuadCurve2D.Double(30, 61, 50, 65, 70, 61));
        return a;
    }

    private Shape king(List<Shape> detail) {
        Area a = base(62);
        GeneralPath body = new GeneralPath();
        body.moveTo(31, 76);
        body.quadTo(34, 58, 30, 42);
        body.lineTo(70, 42);
        body.quadTo(66, 58, 69, 76);
        body.closePath();
        a.add(new Area(body));
        GeneralPath dome = new GeneralPath();
        dome.moveTo(29, 44);
        dome.curveTo(26, 26, 74, 26, 71, 44);
        dome.closePath();
        a.add(new Area(dome));
        a.add(new Area(new RoundRectangle2D.Double(46.5, 5, 7, 26, 2, 2)));
        a.add(new Area(new RoundRectangle2D.Double(40, 11, 20, 7, 2, 2)));
        detail.add(new Line2D.Double(26, 81, 74, 81));
        detail.add(new Line2D.Double(31, 44, 69, 44));
        detail.add(new QuadCurve2D.Double(32, 68, 50, 72, 68, 68));
        Path2D.Double band = new Path2D.Double();
        band.moveTo(33, 52);
        band.quadTo(50, 56, 67, 52);
        detail.add(band);
        return a;
    }
}
