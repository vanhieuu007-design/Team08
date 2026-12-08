package ui;

import graphics.BoardGeometry;
import graphics.PieceRenderer;
import model.PieceColor;
import model.PieceType;
import model.Position;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Bảng chọn quân phong cấp hiển thị ngay trên cột của ô phong cấp (giống lichess):
 * 4 ô Hậu / Mã / Xe / Tượng xếp từ ô phong cấp vào giữa bàn cờ.
 * Lớp này chỉ lo bố cục, vẽ và hit-test; quyết định thuộc về Controller.
 */
public class PromotionPicker {

    private final PieceType[] choices = PieceType.promotionChoices();

    /** Vùng của lựa chọn thứ i. */
    public Rectangle2D cellBounds(BoardGeometry geo, Position square, int index) {
        double s = geo.squareSize();
        int row = geo.screenRow(square.rank());
        int direction = row == 0 ? 1 : -1;
        double x = geo.squareX(square);
        double y = geo.squareY(square) + direction * index * s;
        return new Rectangle2D.Double(x, y, s, s);
    }

    /** Lựa chọn tại điểm (x, y), hoặc null nếu không trúng ô nào. */
    public PieceType choiceAt(BoardGeometry geo, Position square, double x, double y) {
        for (int i = 0; i < choices.length; i++) {
            if (cellBounds(geo, square, i).contains(x, y)) {
                return choices[i];
            }
        }
        return null;
    }

    public void paint(Graphics2D g, BoardGeometry geo, PieceRenderer renderer, Position square,
                      PieceColor color, double hoverX, double hoverY, double appear) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        // làm tối bàn cờ
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) (0.55 * appear)));
        g2.setColor(Color.BLACK);
        g2.fill(geo.boardBounds());
        g2.setComposite(AlphaComposite.SrcOver);

        double s = geo.squareSize();
        for (int i = 0; i < choices.length; i++) {
            Rectangle2D cell = cellBounds(geo, square, i);
            double local = Math.max(0, Math.min(1, appear * 1.6 - i * 0.15));
            if (local <= 0) {
                continue;
            }
            boolean hover = cell.contains(hoverX, hoverY);
            double inset = s * 0.05;
            RoundRectangle2D card = new RoundRectangle2D.Double(cell.getX() + inset, cell.getY() + inset,
                    s - 2 * inset, s - 2 * inset, s * 0.18, s * 0.18);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) local));
            g2.setPaint(new GradientPaint((float) cell.getX(), (float) cell.getY(),
                    hover ? new Color(0xFFF3D0) : new Color(0xF4EFE4),
                    (float) cell.getX(), (float) cell.getMaxY(),
                    hover ? new Color(0xEBCF7A) : new Color(0xCFC5B2)));
            g2.fill(card);
            g2.setStroke(new BasicStroke(hover ? 3f : 1.5f));
            g2.setColor(hover ? UiColors.GOLD : new Color(0x6B5D45));
            g2.draw(card);
            double scale = (hover ? 1.06 : 0.96) * (0.6 + 0.4 * local);
            renderer.drawTransformed(g2, choices[i], color, cell.getCenterX(), cell.getCenterY(), s, scale, local, 0);
        }
        g2.dispose();
    }
}
