package ui;

import profile.PlayerStats;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Cinematic fantasy result screen for completed chess matches. */
public final class GameResultDialog {
    private GameResultDialog() {}

    public static void show(Window owner, String headline, String subtitle, boolean victory,
                            PlayerStats stats, Runnable rematch, Runnable backToMenu) {
        JDialog dialog = new JDialog(owner, "Chess_Team8 · Match result", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        Scene scene = new Scene(victory);
        scene.setLayout(new BorderLayout(0, 14));
        scene.setBorder(new EmptyBorder(28, 34, 25, 34));

        JPanel content = new JPanel(); content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        JLabel crest = label(victory ? "♛   ✦   ♚" : "♜   ✧   ♜", 42,
                victory ? new Color(0xFFE19A) : new Color(0xA8B5D4), Font.PLAIN);
        JLabel eyebrow = label(victory ? "VICTORY ACHIEVED" : "MATCH COMPLETE", 12,
                victory ? new Color(0x7CF5D0) : new Color(0xB8C7E8), Font.BOLD);
        JLabel title = label(headline, 30, Color.WHITE, Font.BOLD);
        JLabel detail = label(subtitle, 14, new Color(0xE8D7AE), Font.PLAIN);
        for (JLabel l : new JLabel[]{crest, eyebrow, title, detail}) {
            l.setAlignmentX(Component.CENTER_ALIGNMENT); content.add(l); content.add(Box.createVerticalStrut(9));
        }

        JPanel statsPanel = new JPanel(new GridLayout(2, 4, 8, 8));
        statsPanel.setOpaque(false);
        addStat(statsPanel, "MATCHES", stats.getGames());
        addStat(statsPanel, "DRAWS", stats.getDraws());
        addStat(statsPanel, "WHITE WINS", stats.getWhiteWins());
        addStat(statsPanel, "BLACK WINS", stats.getBlackWins());
        addStat(statsPanel, "HUMAN WINS", stats.getHumanWins());
        addStat(statsPanel, "AI WINS", stats.getAiWins());
        addStat(statsPanel, "PUZZLES", stats.getPuzzlesSolved());
        addStat(statsPanel, "PROFILE", "LOCAL");
        statsPanel.setMaximumSize(new Dimension(520, 116));
        content.add(Box.createVerticalStrut(14)); content.add(statsPanel); content.add(Box.createVerticalStrut(20));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0)); actions.setOpaque(false);
        JButton again = button("↻  PLAY AGAIN", new Color(0xF0CF79), new Color(0x1C1A2C));
        JButton menu = button("⌂  MAIN MENU", new Color(0x343B5D), Color.WHITE);
        again.addActionListener(e -> { dialog.dispose(); rematch.run(); });
        menu.addActionListener(e -> { dialog.dispose(); backToMenu.run(); });
        actions.add(menu); actions.add(again); content.add(actions);
        scene.add(content, BorderLayout.CENTER);
        dialog.setContentPane(scene); dialog.setSize(650, 500); dialog.setLocationRelativeTo(owner);
        Timer timer = new Timer(30, e -> scene.advance()); timer.start();
        dialog.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosed(java.awt.event.WindowEvent e) { timer.stop(); }
        });
        dialog.setVisible(true);
    }

    private static void addStat(JPanel panel, String name, Object value) {
        JPanel card = new JPanel(new GridLayout(2, 1, 0, 2));
        card.setOpaque(true); card.setBackground(new Color(0xB018203B, true));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x665D87), 1, true), new EmptyBorder(8, 5, 7, 5)));
        JLabel number = label(String.valueOf(value), 20, new Color(0xFFE3A1), Font.BOLD);
        JLabel caption = label(name, 9, new Color(0xC5CBE0), Font.BOLD);
        card.add(number); card.add(caption); panel.add(card);
    }

    private static JLabel label(String text, int size, Color color, int style) {
        JLabel l = new JLabel(text, SwingConstants.CENTER); l.setForeground(color);
        l.setFont(new Font("SansSerif", style, size)); return l;
    }
    private static JButton button(String text, Color bg, Color fg) {
        JButton b = new JButton(text); b.setFocusPainted(false); b.setBackground(bg); b.setForeground(fg);
        b.setFont(new Font("SansSerif", Font.BOLD, 12)); b.setBorder(new EmptyBorder(12, 20, 12, 20));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); return b;
    }

    private static final class Scene extends JPanel {
        private static final Color[] COLORS = {new Color(0xFFE09A), new Color(0x9A83FF), new Color(0x69E6D0), Color.WHITE};
        private final List<Particle> particles = new ArrayList<>();
        private final Random random = new Random();
        private final boolean victory;
        private double phase;
        Scene(boolean victory) {
            this.victory = victory; setOpaque(true);
            for (int i = 0; i < 125; i++) particles.add(new Particle(random.nextDouble(), random.nextDouble(),
                    (random.nextDouble() - .5) * .006, .001 + random.nextDouble() * .007, random.nextInt(COLORS.length)));
        }
        void advance() {
            phase += .045;
            for (Particle p : particles) { p.x += p.vx + Math.sin(phase + p.seed) * .001; p.y += p.vy;
                if (p.y > 1.05) { p.y = -.04; p.x = random.nextDouble(); } }
            repaint();
        }
        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics); Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g.setPaint(new GradientPaint(0, 0, new Color(0x10162F), w, h,
                    victory ? new Color(0x482B56) : new Color(0x202A48)));
            g.fillRect(0, 0, w, h);
            float pulse = (float) (.5 + .5 * Math.sin(phase));
            g.setColor(new Color(255, 205, 112, 24 + (int) (pulse * 38)));
            g.fill(new Ellipse2D.Double(w * .23, h * .02, w * .54, h * .45));
            for (Particle p : particles) {
                g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, .35f + (float) (.45 * (.5 + .5 * Math.sin(phase + p.seed)))));
                g.setColor(COLORS[p.color]); int x = (int) (p.x * w), y = (int) (p.y * h);
                g.fillOval(x, y, 3, 3);
            }
            g.setComposite(AlphaComposite.SrcOver); g.setColor(new Color(255, 224, 155, 95));
            g.setStroke(new BasicStroke(1.2f)); g.drawRoundRect(8, 8, w - 16, h - 16, 24, 24); g.dispose();
        }
    }
    private static final class Particle { double x, y, vx, vy, seed; int color;
        Particle(double x, double y, double vx, double vy, int color) {
            this.x=x; this.y=y; this.vx=vx; this.vy=vy; this.color=color; seed=Math.random()*Math.PI*2;
        }
    }
}
