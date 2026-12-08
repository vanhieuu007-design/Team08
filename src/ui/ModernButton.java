package ui;

import graphics.UiFonts;

import javax.swing.JButton;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Nút bấm phong cách phẳng hiện đại: bo góc, chuyển màu mượt khi hover,
 * kiểu PRIMARY (vàng kim) hoặc SECONDARY (tối).
 */
public class ModernButton extends JButton {

    public enum Style { PRIMARY, SECONDARY }

    private final Style style;
    private double hoverLevel;      // 0..1, được nội suy để hover mượt
    private boolean hovered;
    private boolean pressed;
    private final Timer fadeTimer;

    public ModernButton(String text, Style style) {
        super(text);
        this.style = style;
        setFont(UiFonts.sans(Font.BOLD, 13f));
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(120, 38));

        fadeTimer = new Timer(15, e -> {
            double target = hovered ? 1 : 0;
            hoverLevel += (target - hoverLevel) * 0.25;
            if (Math.abs(target - hoverLevel) < 0.02) {
                hoverLevel = target;
                ((Timer) e.getSource()).stop();
            }
            repaint();
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                fadeTimer.start();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                pressed = false;
                fadeTimer.start();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                pressed = true;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                pressed = false;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        int offset = pressed ? 1 : 0;
        RoundRectangle2D shape = new RoundRectangle2D.Double(1, 1 + offset, w - 2, h - 3, 12, 12);

        boolean enabled = isEnabled();
        Color text;
        if (style == Style.PRIMARY) {
            Color top = UiColors.blend(new Color(0xE2BF52), new Color(0xF1D36E), hoverLevel);
            Color bottom = UiColors.blend(new Color(0xB38B22), new Color(0xC99E2E), hoverLevel);
            if (!enabled) {
                top = new Color(0x5A5040);
                bottom = new Color(0x4A4234);
            }
            g2.setPaint(new GradientPaint(0, 0, top, 0, h, bottom));
            g2.fill(shape);
            text = enabled ? new Color(0x1C150B) : new Color(0x8A8070);
        } else {
            Color bg = UiColors.blend(UiColors.CARD, UiColors.CARD_HOVER, hoverLevel);
            g2.setColor(bg);
            g2.fill(shape);
            g2.setStroke(new BasicStroke(1.2f));
            g2.setColor(UiColors.blend(UiColors.BORDER, UiColors.GOLD_DARK, hoverLevel));
            g2.draw(shape);
            text = enabled ? UiColors.blend(UiColors.TEXT, UiColors.GOLD_LIGHT, hoverLevel) : UiColors.TEXT_MUTED.darker();
        }

        g2.setFont(getFont());
        g2.setColor(text);
        FontMetrics fm = g2.getFontMetrics();
        String label = getText();
        int tx = (w - fm.stringWidth(label)) / 2;
        int ty = (h - fm.getHeight()) / 2 + fm.getAscent() + offset - 1;
        g2.drawString(label, tx, ty);
        g2.dispose();
    }
}
