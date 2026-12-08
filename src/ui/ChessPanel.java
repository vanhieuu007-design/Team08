package ui;

import animation.AnimationManager;
import animation.Easing;
import animation.RenderLayer;
import controller.GameController;
import graphics.BoardGeometry;
import graphics.BoardTheme;
import graphics.MarbleTexture;
import graphics.PieceRenderer;
import graphics.UiFonts;
import logic.MoveRecord;
import model.Move;
import model.Piece;
import model.PieceType;
import model.Position;
import model.ReadableBoard;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * Panel vẽ bàn cờ bằng Graphics2D và chuyển sự kiện chuột thành tọa độ ô cho Controller.
 * <p>
 * Thứ tự vẽ (từ dưới lên): nền → khung → ô cờ → tọa độ → highlight (nước gần nhất,
 * ô chọn, hover) → animation lớp dưới → quân tĩnh → gợi ý nước đi → animation lớp trên →
 * quân đang kéo → bảng phong cấp → banner kết thúc.
 */
public class ChessPanel extends JPanel {

    private static final int TEXTURE_SIZE = 960;

    private final GameController controller;
    private final PieceRenderer renderer;
    private final AnimationManager animations;
    private final PromotionPicker promotionPicker = new PromotionPicker();

    private BoardTheme theme = BoardTheme.AURUM_MARBLE;
    private volatile BufferedImage texture;          // texture full-res của theme hiện tại
    private BufferedImage scaledTexture;             // texture đã scale theo kích thước bàn cờ
    private BufferedImage backgroundCache;
    private BoardGeometry geometry;
    private double mouseX = -1;
    private double mouseY = -1;
    private long promotionShownAt;
    private final Timer promotionTimer = new Timer(15, e -> repaint());

    public ChessPanel(GameController controller, PieceRenderer renderer, AnimationManager animations) {
        this.controller = controller;
        this.renderer = renderer;
        this.animations = animations;
        setOpaque(true);
        setBackground(UiColors.BACKGROUND);
        setPreferredSize(new Dimension(760, 760));
        setMinimumSize(new Dimension(420, 420));
        installMouseHandlers();
        setTheme(theme);
    }

    // ================================================================== theme

    public void setTheme(BoardTheme newTheme) {
        this.theme = newTheme;
        this.texture = null;
        this.scaledTexture = null;
        repaint();
        // Sinh texture vân đá trên luồng nền (mất ~0.3s), xong thì vẽ lại
        Thread worker = new Thread(() -> {
            BufferedImage img = MarbleTexture.createBoard(TEXTURE_SIZE, newTheme, 20261207L);
            SwingUtilities.invokeLater(() -> {
                if (theme == newTheme) {
                    texture = img;
                    scaledTexture = null;
                    repaint();
                }
            });
        }, "marble-texture");
        worker.setDaemon(true);
        worker.start();
    }

    public BoardTheme getTheme() {
        return theme;
    }

    /** Sinh texture đồng bộ (dùng khi chụp ảnh màn hình / test). */
    public void prepareTextureNow() {
        texture = MarbleTexture.createBoard(TEXTURE_SIZE, theme, 20261207L);
        scaledTexture = null;
    }

    // ================================================================== chuột

    private void installMouseHandlers() {
        MouseAdapter handler = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (geometry == null) {
                    return;
                }
                if (controller.isPromotionPending()) {
                    handlePromotionClick(e.getX(), e.getY());
                    return;
                }
                if (SwingUtilities.isRightMouseButton(e)) {
                    controller.onPress(null, e.getX(), e.getY());
                    return;
                }
                controller.onPress(geometry.squareAt(e.getX(), e.getY()), e.getX(), e.getY());
                updateCursor();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                mouseX = e.getX();
                mouseY = e.getY();
                if (geometry != null && SwingUtilities.isLeftMouseButton(e)) {
                    controller.onDrag(e.getX(), e.getY());
                    controller.onHover(geometry.squareAt(e.getX(), e.getY()));
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (geometry != null && SwingUtilities.isLeftMouseButton(e)) {
                    controller.onRelease(geometry.squareAt(e.getX(), e.getY()));
                    updateCursor();
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                mouseX = e.getX();
                mouseY = e.getY();
                if (geometry == null) {
                    return;
                }
                if (controller.isPromotionPending()) {
                    repaint();
                } else {
                    controller.onHover(geometry.squareAt(e.getX(), e.getY()));
                }
                updateCursor();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                mouseX = -1;
                mouseY = -1;
                controller.onHover(null);
            }
        };
        addMouseListener(handler);
        addMouseMotionListener(handler);
    }

    private void handlePromotionClick(double x, double y) {
        PieceType choice = promotionPicker.choiceAt(geometry, controller.getPromotionSquare(), x, y);
        if (choice != null) {
            controller.choosePromotion(choice);
        } else {
            controller.cancelPromotion();
        }
        repaint();
    }

    private void updateCursor() {
        if (geometry == null) {
            return;
        }
        boolean hand = false;
        if (controller.isPromotionPending()) {
            hand = promotionPicker.choiceAt(geometry, controller.getPromotionSquare(), mouseX, mouseY) != null;
        } else if (!controller.getGame().isGameOver()) {
            Position sq = geometry.squareAt(mouseX, mouseY);
            if (sq != null) {
                Piece p = controller.getGame().getBoard().getPiece(sq);
                hand = (p != null && p.getColor() == controller.getGame().getTurn())
                        || controller.getTargets().containsKey(sq);
            }
        }
        setCursor(Cursor.getPredefinedCursor(hand ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
    }

    // ================================================================== vẽ

    private BoardGeometry computeGeometry() {
        int w = getWidth();
        int h = getHeight();
        int margin = Math.max(16, Math.min(w, h) / 28);
        int frame = Math.max(10, Math.min(w, h) / 52);
        int available = Math.min(w, h) - 2 * margin - 2 * frame;
        int square = Math.max(24, available / 8);
        int boardPx = square * 8;
        int ox = (w - boardPx) / 2;
        int oy = (h - boardPx) / 2;
        return new BoardGeometry(ox, oy, square, controller.isFlipped());
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        geometry = computeGeometry();
        paintBackground(g2);
        paintFrame(g2);
        paintSquares(g2);
        paintCoordinates(g2);
        paintHighlights(g2);
        animations.render(g2, geometry, renderer, RenderLayer.UNDER_PIECES);
        paintPieces(g2);
        paintMoveHints(g2);
        animations.render(g2, geometry, renderer, RenderLayer.OVER_PIECES);
        paintDraggedPiece(g2);
        paintPromotion(g2);
        animations.render(g2, geometry, renderer, RenderLayer.OVERLAY);
        g2.dispose();
    }

    /** Nền tối ấm với các đốm sáng vàng (bokeh) mờ ảo, cache theo kích thước panel. */
    private void paintBackground(Graphics2D g) {
        int w = getWidth();
        int h = getHeight();
        if (backgroundCache == null || backgroundCache.getWidth() != w || backgroundCache.getHeight() != h) {
            backgroundCache = new BufferedImage(Math.max(1, w), Math.max(1, h), BufferedImage.TYPE_INT_RGB);
            Graphics2D bg = backgroundCache.createGraphics();
            bg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            float radius = (float) Math.max(w, h) * 0.75f;
            bg.setPaint(new RadialGradientPaint(new Point2D.Double(w * 0.5, h * 0.45), radius,
                    new float[]{0f, 0.55f, 1f},
                    new Color[]{new Color(0x2A2219), new Color(0x17130F), new Color(0x0A0908)}));
            bg.fillRect(0, 0, w, h);
            Random rnd = new Random(42);
            for (int i = 0; i < 38; i++) {
                double r = 8 + rnd.nextDouble() * 46;
                double x = rnd.nextDouble() * w;
                double y = rnd.nextDouble() * h;
                int a = 10 + rnd.nextInt(26);
                bg.setPaint(new RadialGradientPaint(new Point2D.Double(x, y), (float) r, new float[]{0f, 0.7f, 1f},
                        new Color[]{new Color(255, 200, 90, a), new Color(255, 180, 60, a / 3), new Color(255, 160, 40, 0)}));
                bg.fill(new Ellipse2D.Double(x - r, y - r, r * 2, r * 2));
            }
            bg.dispose();
        }
        g.drawImage(backgroundCache, 0, 0, null);
    }

    private void paintFrame(Graphics2D g) {
        Rectangle2D b = geometry.boardBounds();
        double f = Math.max(10, geometry.squareSize() * 0.22);
        // bóng đổ mềm
        for (int i = 6; i >= 1; i--) {
            double spread = f + i * 4;
            g.setColor(new Color(0, 0, 0, 14 + (6 - i) * 6));
            g.fill(new RoundRectangle2D.Double(b.getX() - spread, b.getY() - spread + 6,
                    b.getWidth() + spread * 2, b.getHeight() + spread * 2, 26 + i * 4, 26 + i * 4));
        }
        RoundRectangle2D frame = new RoundRectangle2D.Double(b.getX() - f, b.getY() - f,
                b.getWidth() + 2 * f, b.getHeight() + 2 * f, 22, 22);
        Color fc = theme.frame();
        g.setPaint(new GradientPaint((float) b.getX(), (float) (b.getY() - f), fc.brighter(),
                (float) b.getX(), (float) (b.getMaxY() + f), fc.darker()));
        g.fill(frame);
        g.setStroke(new BasicStroke(1.4f));
        g.setColor(UiColors.withAlpha(theme.accent(), 150));
        g.draw(frame);
        // viền vàng mảnh sát bàn cờ
        g.setStroke(new BasicStroke(2f));
        g.setColor(UiColors.withAlpha(theme.accent(), 200));
        g.draw(new Rectangle2D.Double(b.getX() - 3, b.getY() - 3, b.getWidth() + 6, b.getHeight() + 6));
    }

    private void paintSquares(Graphics2D g) {
        int boardPx = (int) Math.round(geometry.boardSize());
        int ox = (int) Math.round(geometry.originX());
        int oy = (int) Math.round(geometry.originY());
        BufferedImage tex = texture;
        if (tex != null) {
            // Texture được scale sẵn theo kích thước pixel THẬT (tính cả HiDPI) và cache lại
            int devicePx = (int) Math.round(boardPx * PieceRenderer.deviceScale(g));
            if (scaledTexture == null || scaledTexture.getWidth() != devicePx) {
                scaledTexture = new BufferedImage(devicePx, devicePx, BufferedImage.TYPE_INT_RGB);
                Graphics2D sg = scaledTexture.createGraphics();
                sg.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                sg.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                sg.drawImage(tex, 0, 0, devicePx, devicePx, null);
                sg.dispose();
            }
            if (devicePx == boardPx) {
                g.drawImage(scaledTexture, ox, oy, null);
            } else {
                g.drawImage(scaledTexture, ox, oy, boardPx, boardPx, null);
            }
        } else {
            double s = geometry.squareSize();
            for (int row = 0; row < 8; row++) {
                for (int col = 0; col < 8; col++) {
                    g.setColor((row + col) % 2 == 0 ? theme.lightSquare() : theme.darkSquare());
                    g.fill(new Rectangle2D.Double(ox + col * s, oy + row * s, s, s));
                }
            }
        }
    }

    private void paintCoordinates(Graphics2D g) {
        double s = geometry.squareSize();
        g.setFont(UiFonts.sans(Font.BOLD, (float) Math.max(9, s * 0.15)));
        for (int i = 0; i < 8; i++) {
            // chữ cột ở hàng dưới cùng, số hàng ở cột trái cùng
            Position fileSquare = geometry.squareAt(geometry.originX() + i * s + 1, geometry.originY() + 7 * s + 1);
            Position rankSquare = geometry.squareAt(geometry.originX() + 1, geometry.originY() + i * s + 1);
            g.setColor(UiColors.withAlpha(theme.coordinateOn(fileSquare.isLightSquare()), 220));
            g.drawString(String.valueOf(fileSquare.fileChar()),
                    (float) (geometry.originX() + (i + 1) * s - s * 0.15), (float) (geometry.originY() + 8 * s - s * 0.06));
            g.setColor(UiColors.withAlpha(theme.coordinateOn(rankSquare.isLightSquare()), 220));
            g.drawString(String.valueOf(rankSquare.rankChar()),
                    (float) (geometry.originX() + s * 0.05), (float) (geometry.originY() + i * s + s * 0.2));
        }
    }

    private void paintHighlights(Graphics2D g) {
        // Nước đi gần nhất: tô ô xuất phát và ô đích
        controller.getGame().getLastMove().map(MoveRecord::getMove).ifPresent(m -> {
            g.setColor(theme.lastMove());
            g.fill(geometry.squareBounds(m.getFrom()));
            g.fill(geometry.squareBounds(m.getTo()));
        });

        Position selected = controller.getSelected();
        if (selected != null) {
            Rectangle2D r = geometry.squareBounds(selected);
            g.setColor(theme.selected());
            g.fill(r);
            g.setStroke(new BasicStroke((float) Math.max(2, geometry.squareSize() * 0.04)));
            g.setColor(UiColors.withAlpha(UiColors.GOLD_LIGHT, 220));
            double inset = geometry.squareSize() * 0.02;
            g.draw(new Rectangle2D.Double(r.getX() + inset, r.getY() + inset, r.getWidth() - 2 * inset, r.getHeight() - 2 * inset));
        }

        Position hover = controller.getHover();
        if (hover != null && !controller.isPromotionPending() && !hover.equals(selected)) {
            boolean isTarget = controller.getTargets().containsKey(hover);
            if (isTarget) {
                g.setColor(UiColors.withAlpha(UiColors.GOLD, 70));
                g.fill(geometry.squareBounds(hover));
            } else {
                Piece p = controller.getGame().getBoard().getPiece(hover);
                boolean own = p != null && p.getColor() == controller.getGame().getTurn();
                g.setColor(new Color(255, 255, 255, own ? 38 : 16));
                g.fill(geometry.squareBounds(hover));
            }
        }
        // Ô đang kéo tới: viền nổi bật
        if (controller.isDragging() && hover != null) {
            Rectangle2D r = geometry.squareBounds(hover);
            g.setStroke(new BasicStroke((float) (geometry.squareSize() * 0.05)));
            g.setColor(new Color(255, 255, 255, 120));
            double inset = geometry.squareSize() * 0.025;
            g.draw(new Rectangle2D.Double(r.getX() + inset, r.getY() + inset, r.getWidth() - 2 * inset, r.getHeight() - 2 * inset));
        }
    }

    private void paintPieces(Graphics2D g) {
        ReadableBoard board = controller.getGame().getBoard();
        Set<Position> hidden = animations.hiddenSquares();
        Position dragSource = controller.getDragSource();
        double s = geometry.squareSize();
        for (int f = 0; f < 8; f++) {
            for (int r = 0; r < 8; r++) {
                Position pos = Position.of(f, r);
                Piece piece = board.getPiece(pos);
                if (piece == null || hidden.contains(pos)) {
                    continue;
                }
                Point2D c = geometry.center(pos);
                if (pos.equals(dragSource)) {
                    // quân đang bị kéo: để lại "bóng ma" mờ ở ô gốc
                    renderer.drawTransformed(g, piece.getType(), piece.getColor(), c.getX(), c.getY(), s, 1, 0.3, 0);
                    continue;
                }
                renderer.draw(g, piece.getType(), piece.getColor(), c.getX(), c.getY(), s);
            }
        }
    }

    /** Chấm tròn cho ô trống, vòng tròn cho ô có thể ăn quân; "nở" ra khi vừa chọn quân. */
    private void paintMoveHints(Graphics2D g) {
        Map<Position, List<Move>> targets = controller.getTargets();
        if (targets.isEmpty() || controller.isPromotionPending()) {
            return;
        }
        double s = geometry.squareSize();
        double appear = Easing.EASE_OUT_BACK.apply(
                Easing.clamp01((AnimationManager.now() - controller.getSelectionTime()) / 220.0));
        Position hover = controller.getHover();
        for (Map.Entry<Position, List<Move>> e : targets.entrySet()) {
            Position target = e.getKey();
            boolean capture = e.getValue().get(0).isCapture();
            boolean hovered = target.equals(hover);
            Point2D c = geometry.center(target);
            if (capture) {
                double r = s * 0.46 * (0.85 + 0.15 * appear);
                g.setStroke(new BasicStroke((float) (s * 0.075)));
                g.setColor(hovered ? UiColors.withAlpha(UiColors.GOLD, 230) : new Color(25, 20, 12, 95));
                g.draw(new Ellipse2D.Double(c.getX() - r, c.getY() - r, r * 2, r * 2));
            } else {
                double r = s * (hovered ? 0.2 : 0.155) * appear;
                g.setColor(hovered ? UiColors.withAlpha(UiColors.GOLD, 235) : new Color(25, 20, 12, 85));
                g.fill(new Ellipse2D.Double(c.getX() - r, c.getY() - r, r * 2, r * 2));
            }
        }
    }

    private void paintDraggedPiece(Graphics2D g) {
        Position source = controller.getDragSource();
        if (source == null) {
            return;
        }
        Piece piece = controller.getGame().getBoard().getPiece(source);
        if (piece == null) {
            return;
        }
        double s = geometry.squareSize();
        double x = controller.getDragX();
        double y = controller.getDragY();
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.35f));
        g2.setPaint(new RadialGradientPaint(new Point2D.Double(x, y + s * 0.42), (float) (s * 0.38),
                new float[]{0f, 1f}, new Color[]{new Color(0, 0, 0, 220), new Color(0, 0, 0, 0)}));
        g2.fill(new Ellipse2D.Double(x - s * 0.38, y + s * 0.42 - s * 0.16, s * 0.76, s * 0.32));
        g2.dispose();
        renderer.drawTransformed(g, piece.getType(), piece.getColor(), x, y - s * 0.05, s, 1.12, 1, 0);
    }

    private void paintPromotion(Graphics2D g) {
        if (!controller.isPromotionPending()) {
            if (promotionTimer.isRunning()) {
                promotionTimer.stop();
            }
            promotionShownAt = 0;
            return;
        }
        if (promotionShownAt == 0) {
            promotionShownAt = AnimationManager.now();
            promotionTimer.start();
        }
        double appear = Easing.clamp01((AnimationManager.now() - promotionShownAt) / 260.0);
        if (appear >= 1 && promotionTimer.isRunning()) {
            promotionTimer.stop();
        }
        promotionPicker.paint(g, geometry, renderer, controller.getPromotionSquare(),
                controller.getPromotionColor(), mouseX, mouseY, Easing.EASE_OUT_CUBIC.apply(appear));
    }

    /** Hình học hiện tại (dùng cho test / chụp ảnh). */
    public BoardGeometry getGeometry() {
        return geometry == null ? computeGeometry() : geometry;
    }
}
