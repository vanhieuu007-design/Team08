package ui;

import profile.PlayerStats;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.Path2D;
import java.util.LinkedHashMap;
import java.util.Map;

/** Liên Quân-inspired local player dashboard, backed only by persisted game statistics. */
public final class PlayerProfileDialog {
    private static final Color BG = new Color(0x090D20);
    private static final Color PANEL = new Color(0x151C36);
    private static final Color PANEL_2 = new Color(0x1B2442);
    private static final Color BORDER = new Color(0x39466A);
    private static final Color TEXT = new Color(0xF4F2FF);
    private static final Color MUTED = new Color(0xA5AEC9);
    private static final Color CYAN = new Color(0x5CE4EC);
    private static final Color GOLD = new Color(0xF0C96B);
    private static final Color PURPLE = new Color(0xB78BFF);

    private PlayerProfileDialog() {}

    public static void show(Window owner, PlayerStats stats) {
        JDialog dialog = new JDialog(owner, "Chess_Team8 · Player profile", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        JPanel root = new GradientPanel();
        root.setLayout(new BorderLayout(0, 17));
        root.setBorder(new EmptyBorder(22, 25, 20, 25));
        root.add(buildHeader(stats), BorderLayout.NORTH);

        CardLayout contentLayout = new CardLayout();
        JPanel content = new JPanel(contentLayout);
        content.setOpaque(false);
        content.add(buildOverview(stats), "overview");
        content.add(buildRankJourney(stats), "rank");
        content.add(buildBattleStats(stats), "battle");
        content.add(buildAchievements(stats), "achievements");

        JPanel navigation = new JPanel();
        navigation.setOpaque(false);
        navigation.setLayout(new BoxLayout(navigation, BoxLayout.Y_AXIS));
        navigation.setPreferredSize(new Dimension(205, 0));
        navigation.setBorder(new EmptyBorder(0, 0, 0, 8));
        navigation.add(sectionCaption("PLAYER CENTER"));
        navigation.add(Box.createVerticalStrut(9));

        Map<String, String> pages = new LinkedHashMap<>();
        pages.put("OVERVIEW", "overview");
        pages.put("RANK JOURNEY", "rank");
        pages.put("BATTLE RECORD", "battle");
        pages.put("ACHIEVEMENTS", "achievements");
        ButtonGroup group = new ButtonGroup();
        for (Map.Entry<String, String> entry : pages.entrySet()) {
            JToggleButton tab = navButton(entry.getKey());
            group.add(tab);
            navigation.add(tab);
            navigation.add(Box.createVerticalStrut(7));
            tab.addActionListener(e -> contentLayout.show(content, entry.getValue()));
            if ("overview".equals(entry.getValue())) tab.setSelected(true);
        }
        navigation.add(Box.createVerticalGlue());
        JPanel localNote = new JPanel();
        localNote.setOpaque(true); localNote.setBackground(new Color(0x18203A));
        localNote.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER), new EmptyBorder(12, 12, 12, 12)));
        localNote.setLayout(new BoxLayout(localNote, BoxLayout.Y_AXIS));
        localNote.add(label("LOCAL PROFILE", 10, GOLD, Font.BOLD));
        localNote.add(Box.createVerticalStrut(5));
        localNote.add(label("No account required", 11, MUTED, Font.PLAIN));
        navigation.add(localNote);

        JPanel body = new JPanel(new BorderLayout(14, 0));
        body.setOpaque(false);
        body.add(navigation, BorderLayout.WEST);
        body.add(content, BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);

        JButton close = goldButton("RETURN TO CHESS_TEAM8");
        close.addActionListener(e -> dialog.dispose());
        JPanel footer = new JPanel(new BorderLayout()); footer.setOpaque(false);
        footer.add(label("✦  YOUR STORY. YOUR STRATEGY. YOUR LEGACY.  ✦", 10, MUTED, Font.BOLD), BorderLayout.WEST);
        footer.add(close, BorderLayout.EAST);
        root.add(footer, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.setSize(1120, 740);
        dialog.setMinimumSize(new Dimension(980, 660));
        dialog.setResizable(true);
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }

    private static JComponent buildHeader(PlayerStats stats) {
        JPanel header = new JPanel(new BorderLayout(20, 0));
        header.setOpaque(true);
        header.setBackground(new Color(0xB01A2544, true));
        header.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(0x6473A0)), new EmptyBorder(17, 20, 17, 20)));

        JPanel identity = new JPanel(new BorderLayout(17, 0)); identity.setOpaque(false);
        RankEmblem emblem = new RankEmblem(); emblem.setPreferredSize(new Dimension(112, 112));
        identity.add(emblem, BorderLayout.WEST);
        JPanel text = new JPanel(); text.setOpaque(false); text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(label("CHESS_TEAM8  /  PLAYER PROFILE", 10, CYAN, Font.BOLD));
        text.add(Box.createVerticalStrut(7));
        text.add(label("THE ROYAL TACTICIAN", 26, TEXT, Font.BOLD));
        text.add(Box.createVerticalStrut(5));
        text.add(label("Local player  ·  Fantasy Competitive Season 01", 12, MUTED, Font.PLAIN));
        text.add(Box.createVerticalStrut(10));
        JLabel status = label("✦  ACTIVE ADVENTURER", 10, GOLD, Font.BOLD);
        status.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(0x8A7548)), new EmptyBorder(5, 9, 5, 9)));
        status.setAlignmentX(Component.LEFT_ALIGNMENT); text.add(status);
        identity.add(text, BorderLayout.CENTER);

        JPanel rankBlock = new JPanel(); rankBlock.setOpaque(false); rankBlock.setLayout(new BoxLayout(rankBlock, BoxLayout.Y_AXIS));
        rankBlock.setPreferredSize(new Dimension(240, 100));
        rankBlock.add(label("CURRENT RANK", 10, MUTED, Font.BOLD));
        rankBlock.add(Box.createVerticalStrut(5));
        rankBlock.add(label("✦  " + stats.getRankName().toUpperCase(), 22, GOLD, Font.BOLD));
        rankBlock.add(Box.createVerticalStrut(4));
        rankBlock.add(label(stats.getRating() + " RP", 13, TEXT, Font.BOLD));
        JProgressBar rankProgress = progress(stats.getRankProgress());
        rankProgress.setString(stats.getRankProgress() + "% TO NEXT RANK");
        rankProgress.setPreferredSize(new Dimension(215, 22));
        rankBlock.add(Box.createVerticalStrut(8));
        rankBlock.add(rankProgress);
        JLabel season = label("SEASON 01  ·  LOCAL LADDER", 9, CYAN, Font.BOLD);
        season.setBorder(new EmptyBorder(5, 0, 0, 0));
        rankBlock.add(season);
        header.add(identity, BorderLayout.CENTER);
        header.add(rankBlock, BorderLayout.EAST);
        return header;
    }

    private static JComponent buildOverview(PlayerStats stats) {
        JPanel page = pagePanel();
        page.add(sectionCaption("ACCOUNT OVERVIEW"), BorderLayout.NORTH);
        JPanel main = new JPanel(new BorderLayout(0, 14)); main.setOpaque(false);

        JPanel cards = new JPanel(new GridLayout(1, 4, 12, 0)); cards.setOpaque(false);
        int wins = stats.getWhiteWins() + stats.getBlackWins();
        int winRate = stats.getGames() == 0 ? 0 : Math.round(100f * wins / stats.getGames());
        cards.add(statCard("RANKING POINTS", stats.getRating() + " RP", "✦", GOLD, "Current rating"));
        cards.add(statCard("MATCHES PLAYED", String.valueOf(stats.getGames()), "⚔", CYAN, "All recorded games"));
        cards.add(statCard("WIN RATE", stats.getGames() == 0 ? "—" : winRate + "%", "♛", PURPLE, "Wins across all games"));
        cards.add(statCard("PUZZLES SOLVED", String.valueOf(stats.getPuzzlesSolved()), "✧", new Color(0x83D99E), "Tactical training"));
        main.add(cards, BorderLayout.NORTH);

        JPanel lower = new JPanel(new GridLayout(1, 2, 12, 0)); lower.setOpaque(false);
        lower.add(rankSummary(stats));
        lower.add(performanceSummary(stats));
        main.add(lower, BorderLayout.CENTER);
        page.add(main, BorderLayout.CENTER);
        return page;
    }

    private static JComponent buildRankJourney(PlayerStats stats) {
        JPanel page = pagePanel();
        page.add(sectionCaption("RANK JOURNEY  /  CLIMB THE LADDER"), BorderLayout.NORTH);
        JPanel content = new JPanel(new BorderLayout(0, 14)); content.setOpaque(false);
        JPanel current = new JPanel(new BorderLayout(12, 0)); current.setBackground(new Color(0xB0262345, true));
        current.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(GOLD), new EmptyBorder(15, 17, 15, 17)));
        JPanel currentText = new JPanel(); currentText.setOpaque(false); currentText.setLayout(new BoxLayout(currentText, BoxLayout.Y_AXIS));
        currentText.add(label("YOUR CURRENT DIVISION", 10, MUTED, Font.BOLD));
        currentText.add(Box.createVerticalStrut(5));
        currentText.add(label("✦  " + stats.getRankName().toUpperCase(), 23, GOLD, Font.BOLD));
        currentText.add(Box.createVerticalStrut(4));
        currentText.add(label(stats.getRating() + " RP  ·  " + stats.getRankProgress() + "% progress", 12, TEXT, Font.PLAIN));
        current.add(currentText, BorderLayout.CENTER);
        JProgressBar progress = progress(stats.getRankProgress()); progress.setPreferredSize(new Dimension(250, 24));
        progress.setString(stats.getRankProgress() + "% TO NEXT DIVISION"); current.add(progress, BorderLayout.SOUTH);
        content.add(current, BorderLayout.NORTH);

        String[] ranks = {"Đồng", "Bạc", "Vàng", "Bạch Kim", "Kim Cương", "Tinh Anh", "Cao Thủ", "Chiến Tướng"};
        int[] thresholds = {800, 900, 1100, 1300, 1500, 1750, 2000, 2300};
        JPanel ladder = new JPanel(new GridLayout(2, 4, 10, 10)); ladder.setOpaque(false);
        for (int i = 0; i < ranks.length; i++) {
            boolean active = stats.getRankName().equals(ranks[i]);
            boolean passed = stats.getRating() >= (i == ranks.length - 1 ? 2300 : thresholds[i + 1]);
            JPanel card = new JPanel(new BorderLayout(0, 5));
            card.setBackground(active ? new Color(0x34304E) : PANEL);
            card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(active ? GOLD : BORDER, active ? 2 : 1), new EmptyBorder(12, 8, 10, 8)));
            JLabel icon = label(active ? "♛" : passed ? "✦" : "♙", 26, active ? GOLD : passed ? CYAN : MUTED, Font.BOLD);
            icon.setHorizontalAlignment(SwingConstants.CENTER);
            card.add(icon, BorderLayout.CENTER);
            JPanel foot = new JPanel(); foot.setOpaque(false); foot.setLayout(new BoxLayout(foot, BoxLayout.Y_AXIS));
            JLabel name = label(ranks[i].toUpperCase(), 11, active ? GOLD : TEXT, Font.BOLD); name.setAlignmentX(Component.CENTER_ALIGNMENT);
            JLabel point = label(i == ranks.length - 1 ? "2300+ RP" : thresholds[i] + "+ RP", 9, MUTED, Font.PLAIN); point.setAlignmentX(Component.CENTER_ALIGNMENT);
            foot.add(name); foot.add(Box.createVerticalStrut(4)); foot.add(point); card.add(foot, BorderLayout.SOUTH);
            ladder.add(card);
        }
        content.add(ladder, BorderLayout.CENTER);
        page.add(content, BorderLayout.CENTER);
        return page;
    }

    private static JComponent buildBattleStats(PlayerStats stats) {
        JPanel page = pagePanel(); page.add(sectionCaption("BATTLE RECORD  /  MATCH PERFORMANCE"), BorderLayout.NORTH);
        JPanel content = new JPanel(new BorderLayout(0, 13)); content.setOpaque(false);
        int wins = stats.getWhiteWins() + stats.getBlackWins();
        int losses = Math.max(0, stats.getGames() - wins - stats.getDraws());
        JPanel headline = new JPanel(new GridLayout(1, 3, 12, 0)); headline.setOpaque(false);
        headline.add(statCard("VICTORIES", String.valueOf(wins), "♛", new Color(0x7ED7A0), "Recorded wins"));
        headline.add(statCard("DEFEATS", String.valueOf(losses), "⚔", new Color(0xF08A9A), "Calculated from matches"));
        headline.add(statCard("DRAWS", String.valueOf(stats.getDraws()), "＝", GOLD, "Even battles"));
        content.add(headline, BorderLayout.NORTH);

        JPanel details = new JPanel(new GridLayout(1, 2, 12, 0)); details.setOpaque(false);
        details.add(detailCard("PLAY STYLE", new String[]{"Wins as White", "Wins as Black", "Games played"},
                new String[]{String.valueOf(stats.getWhiteWins()), String.valueOf(stats.getBlackWins()), String.valueOf(stats.getGames())}));
        details.add(detailCard("OPPONENT RECORD", new String[]{"Wins against AI", "Losses against AI", "Puzzle solutions"},
                new String[]{String.valueOf(stats.getHumanWins()), String.valueOf(stats.getAiWins()), String.valueOf(stats.getPuzzlesSolved())}));
        content.add(details, BorderLayout.CENTER); page.add(content, BorderLayout.CENTER); return page;
    }

    private static JComponent buildAchievements(PlayerStats stats) {
        JPanel page = pagePanel(); page.add(sectionCaption("ACHIEVEMENTS  /  MILESTONES"), BorderLayout.NORTH);
        JPanel grid = new JPanel(new GridLayout(2, 3, 12, 12)); grid.setOpaque(false);
        addAchievement(grid, "FIRST BLOOD", "Play your first match", stats.getGames() >= 1, "⚔");
        addAchievement(grid, "TACTICIAN", "Solve 5 chess puzzles", stats.getPuzzlesSolved() >= 5, "✧");
        addAchievement(grid, "VETERAN", "Complete 25 matches", stats.getGames() >= 25, "♜");
        addAchievement(grid, "RISING STAR", "Reach Silver division", stats.getRating() >= 900, "✦");
        addAchievement(grid, "GOLDEN MIND", "Reach Gold division", stats.getRating() >= 1100, "♛");
        addAchievement(grid, "ROYAL LEGEND", "Reach 2000 RP", stats.getRating() >= 2000, "♔");
        page.add(grid, BorderLayout.CENTER);
        return page;
    }

    private static JPanel pagePanel() {
        JPanel p = new JPanel(new BorderLayout(0, 15)); p.setOpaque(true); p.setBackground(new Color(0xA70F1730, true));
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER), new EmptyBorder(18, 18, 18, 18)));
        return p;
    }

    private static JPanel rankSummary(PlayerStats stats) {
        JPanel panel = boxPanel("RANK STATUS");
        panel.add(label("✦  " + stats.getRankName().toUpperCase(), 22, GOLD, Font.BOLD));
        panel.add(Box.createVerticalStrut(6));
        panel.add(label(stats.getRating() + " RANKING POINTS", 11, TEXT, Font.BOLD));
        panel.add(Box.createVerticalStrut(13));
        JProgressBar bar = progress(stats.getRankProgress()); panel.add(bar);
        panel.add(Box.createVerticalStrut(6));
        panel.add(label("Next division at " + stats.getNextRankThreshold() + " RP", 10, MUTED, Font.PLAIN));
        panel.add(Box.createVerticalGlue());
        return panel;
    }

    private static JPanel performanceSummary(PlayerStats stats) {
        JPanel panel = boxPanel("MATCH DISTRIBUTION");
        int wins = stats.getWhiteWins() + stats.getBlackWins();
        int losses = Math.max(0, stats.getGames() - wins - stats.getDraws());
        addBarLine(panel, "VICTORIES", wins, stats.getGames(), new Color(0x79D8A0));
        addBarLine(panel, "DEFEATS", losses, stats.getGames(), new Color(0xED8295));
        addBarLine(panel, "DRAWS", stats.getDraws(), stats.getGames(), GOLD);
        return panel;
    }

    private static void addBarLine(JPanel parent, String name, int value, int total, Color color) {
        JPanel row = new JPanel(new BorderLayout(8, 5)); row.setOpaque(false);
        JLabel title = label(name, 9, MUTED, Font.BOLD); row.add(title, BorderLayout.WEST);
        JLabel count = label(value + "", 10, TEXT, Font.BOLD); row.add(count, BorderLayout.EAST);
        JProgressBar bar = new JProgressBar(0, Math.max(1, total)); bar.setValue(value); bar.setBorderPainted(false);
        bar.setForeground(color); bar.setBackground(new Color(0x29324F)); bar.setPreferredSize(new Dimension(100, 9));
        row.add(bar, BorderLayout.SOUTH); parent.add(row); parent.add(Box.createVerticalStrut(11));
    }

    private static JPanel detailCard(String title, String[] labels, String[] values) {
        JPanel p = boxPanel(title);
        for (int i = 0; i < labels.length; i++) {
            JPanel row = new JPanel(new BorderLayout()); row.setOpaque(false);
            row.add(label(labels[i], 11, MUTED, Font.PLAIN), BorderLayout.WEST);
            row.add(label(values[i], 13, TEXT, Font.BOLD), BorderLayout.EAST);
            p.add(row); p.add(Box.createVerticalStrut(15));
        }
        return p;
    }

    private static JPanel statCard(String name, String value, String icon, Color accent, String detail) {
        JPanel card = new JPanel(new BorderLayout(0, 9)); card.setBackground(PANEL_2);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER), new EmptyBorder(13, 14, 13, 14)));
        JPanel top = new JPanel(new BorderLayout()); top.setOpaque(false);
        top.add(label(icon, 21, accent, Font.BOLD), BorderLayout.WEST);
        card.add(top, BorderLayout.NORTH);
        JPanel values = new JPanel(); values.setOpaque(false); values.setLayout(new BoxLayout(values, BoxLayout.Y_AXIS));
        values.add(label(value, 25, TEXT, Font.BOLD)); values.add(Box.createVerticalStrut(3));
        values.add(label(name, 9, accent, Font.BOLD)); values.add(Box.createVerticalStrut(4));
        values.add(label(detail, 9, MUTED, Font.PLAIN)); card.add(values, BorderLayout.CENTER);
        return card;
    }

    private static JPanel boxPanel(String title) {
        JPanel p = new JPanel(); p.setBackground(PANEL); p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER), new EmptyBorder(15, 15, 14, 15)));
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS)); p.add(label(title, 10, CYAN, Font.BOLD)); p.add(Box.createVerticalStrut(14)); return p;
    }

    private static void addAchievement(JPanel grid, String title, String detail, boolean unlocked, String icon) {
        JPanel card = new JPanel(); card.setBackground(unlocked ? new Color(0x242D4A) : new Color(0x141A30));
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(unlocked ? GOLD : BORDER), new EmptyBorder(13, 12, 12, 12)));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel emblem = label(unlocked ? icon : "🔒", 26, unlocked ? GOLD : MUTED, Font.BOLD); emblem.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel name = label(title, 11, unlocked ? TEXT : MUTED, Font.BOLD); name.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel desc = label(detail, 10, MUTED, Font.PLAIN); desc.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel state = label(unlocked ? "UNLOCKED" : "LOCKED", 9, unlocked ? new Color(0x86D9A2) : MUTED, Font.BOLD); state.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(emblem); card.add(Box.createVerticalStrut(9)); card.add(name); card.add(Box.createVerticalStrut(5)); card.add(desc); card.add(Box.createVerticalGlue()); card.add(state);
        grid.add(card);
    }


    private static JLabel sectionCaption(String text) { return label(text, 11, CYAN, Font.BOLD); }

    private static JToggleButton navButton(String text) {
        JToggleButton b = new JToggleButton(text) {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean selected = isSelected();
                g.setColor(selected ? new Color(0x302949) : PANEL);
                g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 9, 9);
                g.setStroke(new BasicStroke(selected ? 1.5f : 1f));
                g.setColor(selected ? GOLD : BORDER);
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 9, 9);
                g.dispose();
                super.paintComponent(graphics);
            }
        };
        b.setHorizontalAlignment(SwingConstants.LEFT); b.setFont(new Font("SansSerif", Font.BOLD, 11));
        b.setForeground(MUTED); b.setOpaque(false); b.setContentAreaFilled(false); b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(13, 13, 13, 10));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 47)); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addChangeListener(e -> b.setForeground(b.isSelected() ? GOLD : MUTED));
        return b;
    }

    private static JProgressBar progress(int value) {
        JProgressBar p = new JProgressBar(0, 100); p.setValue(value); p.setStringPainted(true); p.setString(value + "% TO NEXT RANK");
        p.setForeground(GOLD); p.setBackground(new Color(0x303654)); p.setBorder(BorderFactory.createLineBorder(new Color(0x625982)));
        p.setFont(new Font("SansSerif", Font.BOLD, 9)); return p;
    }

    private static JButton goldButton(String text) {
        JButton b = new JButton(text); b.setForeground(new Color(0x1D1B2C)); b.setBackground(GOLD); b.setFont(new Font("SansSerif", Font.BOLD, 11));
        b.setFocusPainted(false); b.setBorder(new EmptyBorder(11, 17, 11, 17)); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); return b;
    }

    private static JLabel label(String text, int size, Color color, int style) {
        JLabel l = new JLabel(text); l.setForeground(color); l.setFont(new Font("SansSerif", style, size)); return l;
    }

    private static final class GradientPanel extends JPanel {
        GradientPanel() { setOpaque(false); }
        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics); Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setPaint(new GradientPaint(0, 0, BG, getWidth(), getHeight(), new Color(0x251443))); g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(new Color(81, 71, 160, 28)); g.fillOval(getWidth() - 430, -150, 510, 510);
            g.setColor(new Color(46, 188, 209, 15)); g.fillOval(-180, getHeight() - 300, 400, 400); g.dispose();
        }
    }

    private static final class RankEmblem extends JComponent {
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create(); g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g.setColor(new Color(0x604F2B)); g.fillOval(5, 5, w - 10, h - 10);
            g.setColor(new Color(0xE8C56A)); g.setStroke(new BasicStroke(2.2f)); g.drawOval(9, 9, w - 18, h - 18);
            Path2D shield = new Path2D.Float(); shield.moveTo(w * .5, h * .14); shield.lineTo(w * .82, h * .29); shield.lineTo(w * .75, h * .67); shield.lineTo(w * .5, h * .88); shield.lineTo(w * .25, h * .67); shield.lineTo(w * .18, h * .29); shield.closePath();
            g.setPaint(new GradientPaint(0, 10, new Color(0xF4D986), 0, h, new Color(0x8C5D24))); g.fill(shield); g.setColor(new Color(0xFFF0B0)); g.draw(shield);
            g.setFont(new Font("Serif", Font.BOLD, 47)); g.setColor(new Color(0x3C2440)); FontMetrics fm = g.getFontMetrics(); String crest = "♔"; g.drawString(crest, (w - fm.stringWidth(crest)) / 2, (h + fm.getAscent() - fm.getDescent()) / 2 + 4); g.dispose();
        }
    }

}
