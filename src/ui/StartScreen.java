package ui;

import graphics.BoardTheme;
import graphics.PieceRenderer;
import model.PieceColor;
import model.PieceType;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

/**
 * Fantasy-inspired game hub.
 * UI-only: every playable card delegates a time control/settings object to ChessFrame.
 * Modes requiring an engine or a server are shown as previews, never as fake functionality.
 */
public class StartScreen extends JPanel {
    private static final Color BG = new Color(0x080A19);
    private static final Color TEXT = new Color(0xF5F4FF);
    private static final Color MUTED = new Color(0x9998BA);
    private static final Color CYAN = new Color(0x35E8F4);
    private static final Color VIOLET = new Color(0xA45BFF);

    private final PieceRenderer renderer;
    private final Consumer<NewGameDialog.Settings> onPlay;
    private final Runnable onQuit;
    private final Runnable onProfile;
    private final CardLayout pageLayout = new CardLayout();
    private final JPanel pageHost = new JPanel(pageLayout);
    private final JTextField whiteName;
    private final JTextField blackName;
    private final ThemeSelector themeBox;
    private final JCheckBox flipBox;
    private final JCheckBox soundBox;
    private final List<Star> stars = new ArrayList<>();
    private final Random random = new Random(17);
    private double tick;

    public StartScreen(PieceRenderer renderer, NewGameDialog.Settings initial,
                       Consumer<NewGameDialog.Settings> onPlay, Runnable onQuit, Runnable onProfile) {
        this.renderer = renderer;
        this.onPlay = onPlay;
        this.onQuit = onQuit;
        this.onProfile = onProfile;
        setLayout(new BorderLayout());
        setOpaque(false);

        whiteName = textField(initial.whiteName);
        blackName = textField(initial.blackName);
        themeBox = new ThemeSelector(BoardTheme.PRESETS, initial.theme);
        flipBox = toggle("Black pieces at bottom", initial.blackAtBottom);
        soundBox = toggle("Sound effects", initial.sound);

        for (int i = 0; i < 95; i++) stars.add(new Star(random.nextDouble(), random.nextDouble(),
                .3 + random.nextDouble() * 1.5, random.nextDouble() * Math.PI * 2));
        pageHost.setOpaque(false);
        pageHost.add(buildPlayPage(), "PLAY");
        pageHost.add(buildSettingsPage(), "SETTINGS");
        add(buildTopBar(), BorderLayout.NORTH);
        add(pageHost, BorderLayout.CENTER);

        Timer animation = new Timer(33, e -> {
            tick += .035;
            if (isShowing()) repaint();
        });
        animation.start();
    }

    private JComponent buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(15, 34, 13, 34));

        JLabel logo = new JLabel("CHESS");
        logo.setForeground(CYAN);
        logo.setFont(new Font("SansSerif", Font.BOLD, 27));
        JLabel suffix = new JLabel("_TEAM8");
        suffix.setForeground(new Color(0xD9D9FF));
        suffix.setFont(new Font("SansSerif", Font.BOLD, 27));
        JPanel brand = transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        brand.add(logo);
        brand.add(suffix);

        JPanel navigation = transparent(new FlowLayout(FlowLayout.CENTER, 34, 7));
        navigation.add(nav("RANK / PROFILE", false, onProfile));
        navigation.add(nav("PLAY", true, () -> pageLayout.show(pageHost, "PLAY")));
        navigation.add(nav("INVENTORY", false, () -> showNotice("Inventory",
                "Bộ sưu tập skin sẽ được bổ sung trong phiên bản sau.")));

        JButton profile = new JButton("♟  LOCAL PLAYER   ⋯");
        profile.setFont(new Font("SansSerif", Font.BOLD, 12));
        profile.setForeground(TEXT);
        profile.setFocusPainted(false);
        profile.setContentAreaFilled(false);
        profile.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x69658E), 1, true),
                new EmptyBorder(9, 14, 9, 14)));
        profile.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        profile.addActionListener(e -> onProfile.run());

        bar.add(brand, BorderLayout.WEST);
        bar.add(navigation, BorderLayout.CENTER);
        bar.add(profile, BorderLayout.EAST);
        JPanel wrapper = transparent(new BorderLayout());
        wrapper.add(bar, BorderLayout.CENTER);
        JSeparator separator = new JSeparator();
        separator.setForeground(new Color(0x51476D));
        separator.setBackground(new Color(0x51476D));
        wrapper.add(separator, BorderLayout.SOUTH);
        return wrapper;
    }

    private JLabel nav(String title, boolean selected, Runnable action) {
        JLabel label = new JLabel(title);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        label.setForeground(selected ? TEXT : MUTED);
        label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        label.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { action.run(); }
            @Override public void mouseEntered(MouseEvent e) { label.setForeground(CYAN); }
            @Override public void mouseExited(MouseEvent e) { label.setForeground(selected ? TEXT : MUTED); }
        });
        return label;
    }

    private JComponent buildPlayPage() {
        JPanel root = transparent(new BorderLayout(0, 15));
        root.setBorder(new EmptyBorder(18, 38, 18, 38));

        JPanel intro = transparent(new GridBagLayout());
        JPanel titleStack = transparent(new GridLayout(0, 1, 0, 3));
        JLabel eyebrow = centered("✦  YOUR NEXT MOVE STARTS HERE  ✦",
                new Font("SansSerif", Font.BOLD, 11), CYAN);
        JLabel title = centered("CHOOSE YOUR GAME MODE",
                new Font("SansSerif", Font.BOLD, 29), TEXT);
        JLabel subtitle = centered("Play your way. Sharpen your mind. Own the board.",
                new Font("SansSerif", Font.PLAIN, 13), MUTED);
        titleStack.add(eyebrow);
        titleStack.add(title);
        titleStack.add(subtitle);
        intro.add(titleStack);
        root.add(intro, BorderLayout.NORTH);

        JPanel grid = transparent(new GridLayout(3, 3, 17, 15));
        grid.add(new ModeCard("QUICK MATCH", "Classic · No clock", "01", PieceType.KING,
                new Color(0xB74DFF), "POPULAR", true, () -> start(0, BoardTheme.AURUM_MARBLE, "LOCAL", 2)));
        grid.add(new ModeCard("RAPID", "10 minutes per player", "02", PieceType.QUEEN,
                new Color(0xFFB64C), "10 MIN", true, () -> start(10, BoardTheme.ROYAL_GOLD, "LOCAL", 2)));
        grid.add(new ModeCard("BLITZ", "3 minutes per player", "03", PieceType.KNIGHT,
                new Color(0x27DDF2), "3 MIN", true, () -> start(3, BoardTheme.NEON_CYAN, "LOCAL", 2)));
        grid.add(new ModeCard("BULLET", "1 minute per player", "04", PieceType.ROOK,
                new Color(0xFF5D86), "1 MIN", true, () -> start(1, BoardTheme.INFERNO, "LOCAL", 2)));
        grid.add(new ModeCard("PLAY A FRIEND", "Two players · same device", "05", PieceType.BISHOP,
                new Color(0x43DDA4), "LOCAL 2P", true, () -> start(0, BoardTheme.FOREST, "LOCAL", 2)));
        grid.add(new ModeCard("PRACTICE", "Explore moves at your pace", "06", PieceType.PAWN,
                new Color(0x66A5FF), "NO CLOCK", true, () -> start(0, BoardTheme.SLATE, "LOCAL", 2)));
        grid.add(new ModeCard("PUZZLE ARENA", "Solve tactical positions", "07", PieceType.QUEEN,
                new Color(0xE879F9), "PLAY NOW", true,
                () -> start(0, BoardTheme.NEON_CYAN, "PUZZLE", 2)));
        grid.add(new ModeCard("PLAY VS AI", "Choose a casual difficulty", "08", PieceType.KING,
                new Color(0x8CF36B), "5 LEVELS", true, this::chooseAi));
        grid.add(new ModeCard("RANKED ARENA", "Climb the local competitive ladder", "09", PieceType.QUEEN,
                new Color(0xF3C66B), "EARN RATING", true,
                () -> start(0, BoardTheme.INFERNO, "RANKED", 0)));
        root.add(grid, BorderLayout.CENTER);

        JPanel bottom = transparent(new BorderLayout());
        JPanel actions = transparent(new FlowLayout(FlowLayout.CENTER, 12, 0));
        actions.add(new GlowButton("⚙  SETTINGS", () -> pageLayout.show(pageHost, "SETTINGS")));
        actions.add(new GlowButton("HOW TO PLAY", () -> HowToPlayDialog.show(SwingUtilities.getWindowAncestor(this))));
        actions.add(new GlowButton("EXIT", onQuit));
        bottom.add(actions, BorderLayout.CENTER);
        JLabel footer = centered("CHESS_TEAM8  •  JAVA EDITION",
                new Font("SansSerif", Font.BOLD, 9), new Color(0x656486));
        footer.setBorder(new EmptyBorder(10, 0, 0, 0));
        bottom.add(footer, BorderLayout.SOUTH);
        root.add(bottom, BorderLayout.SOUTH);
        return root;
    }

    private JComponent buildSettingsPage() {
        JPanel outer = transparent(new GridBagLayout());
        JPanel content = transparent(new BorderLayout(0, 17));
        content.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x786AB0), 1, true),
                new EmptyBorder(22, 25, 19, 25)));
        content.setBackground(new Color(0xF00F1731, true));
        content.setPreferredSize(new Dimension(860, 610));

        JPanel header = transparent(new BorderLayout(0, 4));
        JPanel headingStack = transparent(new GridLayout(0, 1, 0, 4));
        JLabel eyebrow = centered("CHESS_TEAM8  /  CUSTOMIZE YOUR MATCH", new Font("SansSerif", Font.BOLD, 10), CYAN);
        JLabel heading = centered("BATTLE CONFIGURATION", new Font("SansSerif", Font.BOLD, 25), TEXT);
        JLabel subtitle = centered("Set your player identity, board style and match preferences.",
                new Font("SansSerif", Font.PLAIN, 11), MUTED);
        headingStack.add(eyebrow); headingStack.add(heading); headingStack.add(subtitle);
        header.add(headingStack, BorderLayout.CENTER);
        content.add(header, BorderLayout.NORTH);

        JPanel sections = transparent(new GridLayout(3, 1, 0, 10));
        sections.add(settingsSection("01  PLAYER IDENTITY", "Choose the names displayed beside the board.",
                playerFields()));
        sections.add(settingsSection("02  BOARD APPEARANCE", "Choose a visual atmosphere for your next match.",
                boardAppearance()));
        sections.add(settingsSection("03  GAMEPLAY PREFERENCES", "Personalize board orientation and sound feedback.",
                preferences()));
        content.add(sections, BorderLayout.CENTER);

        JPanel actions = transparent(new BorderLayout());
        JLabel footnote = labelLeft("Your settings will be used when you start the next game.", 10, MUTED);
        actions.add(footnote, BorderLayout.WEST);
        JPanel buttons = transparent(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.add(new GlowButton("←  BACK TO PLAY", () -> pageLayout.show(pageHost, "PLAY")));
        buttons.add(new GlowButton("START CLASSIC GAME  →", () -> start(0, themeBox.getSelectedItem())));
        actions.add(buttons, BorderLayout.EAST);
        content.add(actions, BorderLayout.SOUTH);

        outer.add(content);
        return outer;
    }

    private JComponent playerFields() {
        JPanel fields = transparent(new GridLayout(1, 2, 12, 0));
        fields.add(fieldCard("WHITE PLAYER", whiteName, CYAN));
        fields.add(fieldCard("BLACK PLAYER", blackName, new Color(0xC39AFF)));
        return fields;
    }

    private JComponent boardAppearance() {
        JPanel row = transparent(new BorderLayout(16, 0));
        JPanel left = transparent(new BorderLayout(0, 7));
        left.add(labelLeft("BOARD THEME", 10, MUTED), BorderLayout.NORTH);
        themeBox.setPreferredSize(new Dimension(320, 36));
        themeBox.setMinimumSize(new Dimension(220, 34));
        left.add(themeBox, BorderLayout.CENTER);
        row.add(left, BorderLayout.CENTER);
        ThemePreview preview = new ThemePreview();
        themeBox.addSelectionListener(preview::repaint);
        row.add(preview, BorderLayout.EAST);
        return row;
    }

    private JComponent preferences() {
        JPanel cards = transparent(new GridLayout(1, 2, 12, 0));
        cards.add(preferenceCard("BOARD ORIENTATION", "Flip the board for the black side.", flipBox, CYAN));
        cards.add(preferenceCard("AUDIO FEEDBACK", "Play subtle effects during a match.", soundBox, new Color(0xF3C66B)));
        return cards;
    }

    private JPanel settingsSection(String title, String description, JComponent body) {
        JPanel panel = transparent(new BorderLayout(0, 8));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x41466F)), new EmptyBorder(10, 13, 10, 13)));
        JPanel text = transparent(new BorderLayout(12, 0));
        JLabel label = labelLeft(title, 10, CYAN);
        JLabel hint = labelLeft(description, 9, MUTED);
        JPanel stack = transparent(new GridLayout(2, 1, 0, 2)); stack.add(label); stack.add(hint);
        text.add(stack, BorderLayout.CENTER);
        panel.add(text, BorderLayout.NORTH);
        panel.add(body, BorderLayout.CENTER);
        return panel;
    }

    private JPanel fieldCard(String title, JTextField field, Color accent) {
        JPanel card = transparent(new BorderLayout(0, 5));
        card.add(labelLeft(title, 9, accent), BorderLayout.NORTH);
        field.setPreferredSize(new Dimension(300, 35));
        field.setMinimumSize(new Dimension(180, 33));
        field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(0x535D85)),
                new EmptyBorder(6, 9, 6, 9)));
        card.add(field, BorderLayout.CENTER); return card;
    }

    private JPanel preferenceCard(String title, String hint, JCheckBox control, Color accent) {
        JPanel card = transparent(new BorderLayout(0, 4));
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(0x3E456F)),
                new EmptyBorder(8, 10, 8, 10)));
        card.add(labelLeft(title, 9, accent), BorderLayout.NORTH);
        control.setForeground(TEXT); control.setOpaque(false); control.setFont(new Font("SansSerif", Font.BOLD, 10));
        control.setFocusPainted(false); control.setBorder(new EmptyBorder(2, 0, 0, 0));
        JPanel row = transparent(new BorderLayout(6, 0));
        row.add(labelLeft(hint, 9, MUTED), BorderLayout.CENTER);
        row.add(control, BorderLayout.EAST);
        card.add(row, BorderLayout.CENTER); return card;
    }

    private static JLabel labelLeft(String text, int size, Color color) {
        JLabel label = new JLabel(text); label.setFont(new Font("SansSerif", Font.BOLD, size)); label.setForeground(color); return label;
    }

    private static final class ThemeSelector extends JButton {
        private final JPopupMenu popup = new JPopupMenu();
        private final List<Runnable> listeners = new ArrayList<>();
        private BoardTheme selected;

        ThemeSelector(List<BoardTheme> themes, BoardTheme initial) {
            selected = initial != null ? initial : themes.get(0);
            setText(selected.name() + "     ▾");
            setFont(new Font("SansSerif", Font.PLAIN, 12));
            setForeground(TEXT); setBackground(new Color(0x171B36));
            setFocusPainted(false); setContentAreaFilled(false); setOpaque(false);
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(new EmptyBorder(7, 10, 7, 10));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            popup.setBackground(new Color(0x171B36));
            popup.setBorder(BorderFactory.createLineBorder(new Color(0x68749A)));
            for (BoardTheme theme : themes) {
                JMenuItem item = new JMenuItem(theme.name());
                item.setForeground(TEXT); item.setBackground(new Color(0x171B36));
                item.setFont(new Font("SansSerif", Font.PLAIN, 12));
                item.setBorder(new EmptyBorder(8, 12, 8, 12));
                item.addActionListener(e -> {
                    selected = theme;
                    setText(selected.name() + "     ▾");
                    for (Runnable listener : List.copyOf(listeners)) listener.run();
                    repaint();
                });
                popup.add(item);
            }
            addActionListener(e -> popup.show(this, 0, getHeight()));
        }

        BoardTheme getSelectedItem() { return selected; }
        void addSelectionListener(Runnable listener) { listeners.add(listener); }

        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(0x171B36)); g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 7, 7);
            g.setStroke(new BasicStroke(1f)); g.setColor(new Color(0x59658D));
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 7, 7);
            g.setColor(CYAN); g.drawString("▾", getWidth() - 20, getHeight() / 2 + 4);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private final class ThemePreview extends JComponent {
        ThemePreview() { setPreferredSize(new Dimension(170, 82)); setToolTipText("Preview of the selected chessboard theme"); }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            BoardTheme theme = themeBox.getSelectedItem();
            if (theme == null) theme = BoardTheme.AURUM_MARBLE;
            int size = 14, startX = 5, startY = 8;
            for (int r = 0; r < 4; r++) for (int c = 0; c < 4; c++) {
                g.setColor(((r + c) & 1) == 0 ? theme.lightSquare() : theme.darkSquare());
                g.fillRect(startX + c * size, startY + r * size, size, size);
            }
            g.setColor(new Color(0x8190B5)); g.drawRoundRect(2, 5, 4 * size + 5, 4 * size + 5, 7, 7);
            g.setFont(new Font("SansSerif", Font.BOLD, 9)); g.setColor(TEXT);
            g.drawString(theme.name(), 4 * size + 17, 24);
            g.setFont(new Font("SansSerif", Font.PLAIN, 8)); g.setColor(MUTED);
            g.drawString("LIVE PREVIEW", 4 * size + 17, 39);
            g.dispose();
        }
    }

    private void chooseAi() {
        AiDifficultyDialog.show(this).ifPresent(depth ->
                start(0, BoardTheme.ROYAL_GOLD, "AI", depth));
    }

    private void start(int minutes, BoardTheme modeTheme) {
        start(minutes, modeTheme, "LOCAL", 2);
    }

    private void start(int minutes, BoardTheme modeTheme, String mode, int aiDepth) {
        NewGameDialog.Settings settings = new NewGameDialog.Settings(
                safeName(whiteName.getText(), "White"),
                (mode.equals("AI") || mode.equals("RANKED")) ? "Chess_Team8 AI" : safeName(blackName.getText(), "Black"),
                modeTheme != null ? modeTheme : themeBox.getSelectedItem(),
                flipBox.isSelected(), soundBox.isSelected(), minutes, mode, aiDepth);
        onPlay.accept(settings);
    }

    private static String safeName(String value, String fallback) {
        String s = value == null ? "" : value.trim();
        return s.isEmpty() ? fallback : s;
    }

    private void showNotice(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        g.setPaint(new GradientPaint(0, 0, new Color(0x070916), 0, h, new Color(0x1B0641)));
        g.fillRect(0, 0, w, h);

        g.setPaint(new RadialGradientPaint(new Point(w / 2, (int)(h * .53)),
                Math.max(200, (int)(Math.max(w, h) * .72)),
                new float[]{0f, .58f, 1f},
                new Color[]{rgba(0x493A9C, 85), rgba(0x21104F, 35), rgba(0x000000, 0)}));
        g.fillRect(0, 0, w, h);

        // Floating star field with slow twinkle and drift.
        for (Star star : stars) {
            double pulse = .45 + .55 * Math.sin(tick * star.speed + star.phase);
            int x = (int)(star.x * w + Math.sin(tick * .18 + star.phase) * 8);
            int y = (int)((star.y * h + tick * star.speed * 2) % Math.max(1, h));
            g.setColor(new Color(135, 190, 255, (int)(30 + pulse * 115)));
            int d = Math.max(1, (int)(star.size * (0.7 + pulse * .45)));
            g.fillOval(x, y, d, d);
        }

        // Large translucent angular shards at the edges.
        g.setStroke(new BasicStroke(1.2f));
        for (int i = 0; i < 6; i++) {
            int x = i % 2 == 0 ? 15 + i * 12 : w - 160 + i * 15;
            int y = 90 + i * 75;
            Polygon shard = new Polygon(new int[]{x, x + 65, x + 20, x - 18},
                    new int[]{y, y + 28, y + 125, y + 78}, 4);
            g.setColor(rgba(0x8B86D8, 23));
            g.fillPolygon(shard);
            g.setColor(rgba(0x9A9CEB, 34));
            g.drawPolygon(shard);
        }
        g.dispose();
    }

    private final class ModeCard extends JComponent {
        private final String title, description, number, tag;
        private final PieceType piece;
        private final Color accent;
        private final boolean available;
        private final Runnable action;
        private boolean hover;

        ModeCard(String title, String description, String number, PieceType piece, Color accent,
                 String tag, boolean available, Runnable action) {
            this.title = title; this.description = description; this.number = number;
            this.piece = piece; this.accent = accent; this.tag = tag;
            this.available = available; this.action = action;
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(available ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                @Override public void mouseClicked(MouseEvent e) {
                    if (available && e.getButton() == MouseEvent.BUTTON1) ModeCard.this.action.run();
                    else if (!available && e.getButton() == MouseEvent.BUTTON1)
                        showNotice(title, "Chế độ này chưa được triển khai trong phiên bản hiện tại.");
                }
            });
        }

        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            int inset = hover ? 1 : 4;
            if (hover && available) {
                g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 35));
                g.fillRoundRect(0, 0, w, h, 16, 16);
            }
            g.setPaint(new GradientPaint(0, 0, new Color(0x18213E), w, h, new Color(0x0D1028)));
            g.fillRoundRect(inset, inset, w - inset * 2, h - inset * 2, 15, 15);
            g.setStroke(new BasicStroke(hover ? 2.2f : 1.1f));
            g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(),
                    available ? (hover ? 235 : 130) : 65));
            g.drawRoundRect(inset, inset, w - inset * 2 - 1, h - inset * 2 - 1, 15, 15);
            g.setColor(rgba(0x5E6B9D, 65));
            g.drawRoundRect(inset + 7, inset + 7, w - inset * 2 - 15, h - inset * 2 - 15, 11, 11);

            // Top label and index.
            g.setFont(new Font("SansSerif", Font.BOLD, 9));
            g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 220));
            g.drawString(number, 17, 23);
            FontMetrics tagFm = g.getFontMetrics();
            int tagW = tagFm.stringWidth(tag) + 14;
            g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 28));
            g.fillRoundRect(w - tagW - 15, 12, tagW, 19, 8, 8);
            g.setColor(available ? accent : new Color(0xB8A9D5));
            g.drawString(tag, w - tagW - 8, 25);

            // Animated aura + floating vector piece.
            int centerY = (int)(h * .49 + Math.sin(tick * 1.7 + number.hashCode()) * 3.5);
            for (int r = 5; r >= 1; r--) {
                int alpha = (available ? 7 : 3) + (hover ? 5 : 0);
                g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), alpha));
                int diameter = r * 28;
                g.fillOval(w / 2 - diameter / 2, centerY - diameter / 2, diameter, diameter);
            }
            g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 80));
            g.setStroke(new BasicStroke(1f));
            int orbit = (int)(Math.sin(tick + number.hashCode()) * 5);
            g.drawOval(w/2 - 48 - orbit, centerY - 48, 96 + orbit*2, 96);
            renderer.draw(g, piece, PieceColor.WHITE, w / 2.0,
                    centerY + Math.sin(tick * 1.5 + number.hashCode()) * 2, Math.min(w * .52, h * .43));

            // Bottom text and animated energy line.
            g.setFont(new Font("SansSerif", Font.BOLD, Math.max(12, Math.min(16, w / 12))));
            g.setColor(available ? TEXT : new Color(0xB4B0C9));
            drawCentered(g, title, w / 2, h - 43);
            g.setFont(new Font("SansSerif", Font.PLAIN, 10));
            g.setColor(MUTED);
            drawCentered(g, description, w / 2, h - 25);
            int lineW = Math.min(w - 48, 92);
            g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 70));
            g.fillRoundRect(w/2 - lineW/2, h - 12, lineW, 2, 2, 2);
            if (available) {
                int travel = (int)((tick * 28) % Math.max(1, lineW));
                g.setColor(accent);
                g.fillRoundRect(w/2 - lineW/2 + travel, h - 13, 13, 4, 3, 3);
            } else {
                g.setColor(rgba(0x090B19, 90));
                g.fillRoundRect(inset, inset, w - inset*2, h - inset*2, 15, 15);
            }
            g.dispose();
        }
    }

    private static Color rgba(int rgb, int alpha) {
        return new Color((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255, alpha);
    }

    private static void drawCentered(Graphics2D g, String text, int cx, int y) {
        g.drawString(text, cx - g.getFontMetrics().stringWidth(text) / 2, y);
    }

    private static JLabel centered(String text, Font font, Color color) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(font); l.setForeground(color);
        return l;
    }

    private static JLabel formLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 11));
        l.setForeground(MUTED);
        return l;
    }

    private static JTextField textField(String value) {
        JTextField f = new JTextField(value);
        f.setFont(new Font("SansSerif", Font.PLAIN, 13));
        f.setBackground(new Color(0x171B36));
        f.setForeground(TEXT);
        f.setCaretColor(CYAN);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x5A5A82)),
                new EmptyBorder(7, 9, 7, 9)));
        return f;
    }

    private static JCheckBox toggle(String text, boolean selected) {
        JCheckBox box = new JCheckBox(text, selected);
        box.setOpaque(false);
        box.setForeground(TEXT);
        box.setFont(new Font("SansSerif", Font.PLAIN, 12));
        box.setFocusPainted(false);
        return box;
    }

    private static JPanel transparent(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }

    private static final class Star {
        final double x, y, size, speed, phase;
        Star(double x, double y, double size, double phase) {
            this.x = x; this.y = y; this.size = size;
            this.speed = .25 + size * .3; this.phase = phase;
        }
    }

    private static final class GlowButton extends JButton {
        private boolean hover;
        GlowButton(String text, Runnable action) {
            super(text);
            setFont(new Font("SansSerif", Font.BOLD, 11));
            setForeground(TEXT);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorder(new EmptyBorder(10, 18, 10, 18));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addActionListener(e -> action.run());
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(hover ? new Color(0x29345B) : new Color(0x151C37));
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g.setColor(hover ? CYAN : new Color(0x5A628B));
            g.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
            g.dispose();
            super.paintComponent(graphics);
        }
    }
}
