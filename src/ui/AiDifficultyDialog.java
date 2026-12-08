package ui;

import graphics.UiFonts;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.Optional;

/** A visual difficulty picker for the computer opponent. */
public final class AiDifficultyDialog extends JDialog {
    private static final String[] NAMES = {"BEGINNER", "EASY", "MEDIUM", "HARD", "EXPERT"};
    private static final String[] TAGS = {"Learn the basics", "A relaxed match", "A fair challenge", "Think ahead", "Test your limits"};
    private static final String[] DETAILS = {
            "The computer searches one ply ahead. A friendly place to learn and experiment.",
            "The computer searches two plies ahead. Good for casual games and practice.",
            "The computer searches three plies ahead. Expect stronger replies and tactics.",
            "The computer searches four plies ahead. Plan carefully before committing.",
            "The computer searches five plies ahead. The toughest setting in this version."
    };
    private static final String[] ICONS = {"♙", "♘", "♗", "♜", "♛"};
    private static final Color[] ACCENTS = {
            new Color(0x69C7A2), new Color(0x69B9E8), new Color(0xB18AE8),
            new Color(0xE7A45D), new Color(0xF07878)
    };

    private int selected = 1;
    private Integer result;
    private final DifficultyCard[] cards = new DifficultyCard[5];
    private final JLabel detailTitle = new JLabel();
    private final JLabel detailText = new JLabel();
    private final JPanel detailPanel = new JPanel(new BorderLayout(8, 5));

    private AiDifficultyDialog(Window owner) {
        super(owner, "Choose your opponent", ModalityType.APPLICATION_MODAL);
        JPanel root = new JPanel(new BorderLayout(0, 18)) {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setPaint(new GradientPaint(0, 0, new Color(0x101326), 0, getHeight(), new Color(0x24143A)));
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setPaint(new RadialGradientPaint(new Point(getWidth() / 2, 100), Math.max(180, getWidth() * .65f),
                        new float[]{0f, 1f}, new Color[]{new Color(85, 65, 138, 90), new Color(85, 65, 138, 0)}));
                g.fillRect(0, 0, getWidth(), getHeight());
                g.dispose();
            }
        };
        root.setOpaque(false);
        root.setBorder(new EmptyBorder(25, 28, 22, 28));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel eyebrow = label("CHESS_TEAM8  /  COMPUTER OPPONENT", 10, Font.BOLD, new Color(0x76DCE5));
        JLabel title = label("CHOOSE YOUR CHALLENGE", 25, Font.BOLD, new Color(0xF7F1FF));
        JLabel subtitle = label("Select the strength of your rival before the match begins.", 12, Font.PLAIN, new Color(0xB6B2CD));
        eyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(eyebrow);
        header.add(Box.createVerticalStrut(7));
        header.add(title);
        header.add(Box.createVerticalStrut(5));
        header.add(subtitle);
        root.add(header, BorderLayout.NORTH);

        JPanel choices = new JPanel(new GridLayout(1, 5, 10, 0));
        choices.setOpaque(false);
        for (int i = 0; i < cards.length; i++) {
            final int level = i;
            cards[i] = new DifficultyCard(i);
            cards[i].setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            cards[i].addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { select(level); }
                @Override public void mouseEntered(MouseEvent e) { cards[level].hover = true; cards[level].repaint(); }
                @Override public void mouseExited(MouseEvent e) { cards[level].hover = false; cards[level].repaint(); }
            });
            choices.add(cards[i]);
        }

        detailPanel.setOpaque(false);
        detailPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x66558B), 1, true),
                new EmptyBorder(12, 15, 12, 15)));
        detailTitle.setFont(UiFonts.sans(Font.BOLD, 13f));
        detailTitle.setForeground(new Color(0xF5D98A));
        detailText.setFont(UiFonts.sans(Font.PLAIN, 12f));
        detailText.setForeground(new Color(0xD0CBE0));
        detailPanel.add(detailTitle, BorderLayout.NORTH);
        detailPanel.add(detailText, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);
        center.add(choices, BorderLayout.CENTER);
        center.add(detailPanel, BorderLayout.SOUTH);
        root.add(center, BorderLayout.CENTER);

        JButton back = button("CANCEL", false);
        JButton start = button("START MATCH  →", true);
        back.addActionListener(e -> dispose());
        start.addActionListener(e -> { result = selected + 1; dispose(); });
        JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);
        JLabel note = label("AI strength is based on search depth in this build.", 10, Font.PLAIN, new Color(0x8F8BAA));
        actions.add(note, BorderLayout.WEST);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 9, 0));
        buttons.setOpaque(false);
        buttons.add(back);
        buttons.add(start);
        actions.add(buttons, BorderLayout.EAST);
        root.add(actions, BorderLayout.SOUTH);

        setContentPane(root);
        setSize(850, 475);
        setMinimumSize(new Dimension(790, 455));
        setResizable(false);
        setLocationRelativeTo(owner);
        select(selected);
    }

    public static Optional<Integer> show(Component parent) {
        Window owner = SwingUtilities.getWindowAncestor(parent);
        AiDifficultyDialog dialog = new AiDifficultyDialog(owner);
        dialog.setVisible(true);
        return Optional.ofNullable(dialog.result);
    }

    private void select(int index) {
        selected = index;
        for (int i = 0; i < cards.length; i++) {
            cards[i].selected = i == index;
            cards[i].repaint();
        }
        detailTitle.setText(NAMES[index] + "  ·  SEARCH DEPTH " + (index + 1));
        detailText.setText("<html><div style='width:650px'>" + DETAILS[index] + "</div></html>");
        detailPanel.repaint();
    }

    private static JLabel label(String text, int size, int style, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(UiFonts.sans(style, size));
        label.setForeground(color);
        return label;
    }

    private static JButton button(String text, boolean primary) {
        JButton b = new JButton(text);
        b.setFont(UiFonts.sans(Font.BOLD, 11f));
        b.setForeground(primary ? new Color(0x151323) : new Color(0xD8D3E8));
        b.setBackground(primary ? new Color(0xE8C66D) : new Color(0x302A49));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primary ? new Color(0xF7D989) : new Color(0x62577E), 1, true),
                new EmptyBorder(10, 17, 10, 17)));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private static final class DifficultyCard extends JPanel {
        private final int index;
        private boolean selected;
        private boolean hover;

        DifficultyCard(int index) {
            this.index = index;
            setOpaque(false);
            setPreferredSize(new Dimension(145, 205));
        }

        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            Color accent = ACCENTS[index];
            Color fill = selected ? new Color(0x39304F) : hover ? new Color(0x292641) : new Color(0x1D2038);
            g.setPaint(new GradientPaint(0, 0, fill, 0, h, new Color(0x17182C)));
            g.fill(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, 18, 18));
            g.setStroke(new BasicStroke(selected ? 2.2f : 1f));
            g.setColor(selected ? accent : new Color(0x55516E));
            g.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, 18, 18));
            if (selected) {
                g.setPaint(new RadialGradientPaint(new Point(w / 2, 58), 70,
                        new float[]{0f, 1f}, new Color[]{new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 75), new Color(0, 0, 0, 0)}));
                g.fill(new RoundRectangle2D.Float(2, 2, w - 4, h - 4, 17, 17));
            }
            g.setColor(accent);
            g.setFont(UiFonts.sans(Font.PLAIN, 36f));
            drawCentered(g, ICONS[index], w / 2, 65);
            g.setFont(UiFonts.sans(Font.BOLD, 12f));
            g.setColor(new Color(0xF5F1FF));
            drawCentered(g, NAMES[index], w / 2, 112);
            g.setFont(UiFonts.sans(Font.PLAIN, 10f));
            g.setColor(new Color(0xB3AEC9));
            drawCentered(g, TAGS[index], w / 2, 134);
            g.setColor(accent);
            g.setFont(UiFonts.sans(Font.BOLD, 11f));
            drawCentered(g, "✦ ".repeat(index + 1), w / 2, 165);
            g.setFont(UiFonts.sans(Font.PLAIN, 9f));
            g.setColor(new Color(0x8F8BAA));
            drawCentered(g, "DEPTH " + (index + 1), w / 2, 185);
            if (selected) {
                g.setColor(accent);
                g.fillOval(w - 24, 12, 9, 9);
            }
            g.dispose();
        }

        private static void drawCentered(Graphics2D g, String text, int centerX, int baselineY) {
            FontMetrics fm = g.getFontMetrics();
            g.drawString(text, centerX - fm.stringWidth(text) / 2, baselineY);
        }
    }
}
