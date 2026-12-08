package ui;

import graphics.BoardTheme;
import graphics.UiFonts;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Optional;

/**
 * Hộp thoại "New Game": tên người chơi, theme bàn cờ, hướng bàn cờ và âm thanh.
 */
public class NewGameDialog extends JDialog {

    /** Thiết lập ván mới (bất biến). */
    public static final class Settings {
        public final String whiteName;
        public final String blackName;
        public final BoardTheme theme;
        public final boolean blackAtBottom;
        public final boolean sound;
        /** 0 = thường, 10 = nhanh, 3 = chớp. */
        public final int timeMinutes;
        /** LOCAL, AI hoặc PUZZLE. */
        public final String mode;
        /** Độ sâu tìm kiếm của AI (1..4). */
        public final int aiDepth;

        public Settings(String whiteName, String blackName, BoardTheme theme, boolean blackAtBottom, boolean sound, int timeMinutes) {
            this(whiteName, blackName, theme, blackAtBottom, sound, timeMinutes, "LOCAL", 2);
        }

        public Settings(String whiteName, String blackName, BoardTheme theme, boolean blackAtBottom,
                        boolean sound, int timeMinutes, String mode, int aiDepth) {
            this.whiteName = whiteName;
            this.blackName = blackName;
            this.theme = theme;
            this.blackAtBottom = blackAtBottom;
            this.sound = sound;
            this.timeMinutes = timeMinutes;
            this.mode = mode == null ? "LOCAL" : mode;
            this.aiDepth = Math.max(1, Math.min(5, aiDepth));
        }
    }

    private Settings result;

    private NewGameDialog(JFrame owner, Settings current) {
        super(owner, "New Game", true);
        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(UiColors.PANEL);
        root.setBorder(BorderFactory.createEmptyBorder(22, 24, 20, 24));

        JLabel title = new JLabel("New Game");
        title.setFont(UiFonts.serif(Font.BOLD, 24f));
        title.setForeground(UiColors.GOLD_LIGHT);
        root.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JTextField whiteField = textField(current.whiteName);
        JTextField blackField = textField(current.blackName);
        JComboBox<BoardTheme> themeBox = new JComboBox<>(BoardTheme.PRESETS.toArray(new BoardTheme[0]));
        themeBox.setSelectedItem(current.theme);
        themeBox.setFont(UiFonts.sans(Font.PLAIN, 14f));

        JRadioButton whiteBottom = radio("White at bottom", !current.blackAtBottom);
        JRadioButton blackBottom = radio("Black at bottom", current.blackAtBottom);
        ButtonGroup group = new ButtonGroup();
        group.add(whiteBottom);
        group.add(blackBottom);
        JPanel orientation = new JPanel(new GridLayout(1, 2, 8, 0));
        orientation.setOpaque(false);
        orientation.add(whiteBottom);
        orientation.add(blackBottom);

        JRadioButton normalMode = radio("Thường", current.timeMinutes == 0);
        JRadioButton rapidMode = radio("Nhanh (10 phút)", current.timeMinutes == 10);
        JRadioButton blitzMode = radio("Chớp (3 phút)", current.timeMinutes == 3);
        ButtonGroup timeGroup = new ButtonGroup();
        timeGroup.add(normalMode);
        timeGroup.add(rapidMode);
        timeGroup.add(blitzMode);
        JPanel timeModes = new JPanel(new GridLayout(1, 3, 6, 0));
        timeModes.setOpaque(false);
        timeModes.add(normalMode);
        timeModes.add(rapidMode);
        timeModes.add(blitzMode);

        JCheckBox sound = new JCheckBox("Sound effects", current.sound);
        styleToggle(sound);

        form.add(row("White player", whiteField));
        form.add(Box.createVerticalStrut(10));
        form.add(row("Black player", blackField));
        form.add(Box.createVerticalStrut(10));
        form.add(row("Board theme", themeBox));
        form.add(Box.createVerticalStrut(10));
        form.add(row("Orientation", orientation));
        form.add(Box.createVerticalStrut(10));
        form.add(row("Chế độ chơi", timeModes));
        form.add(Box.createVerticalStrut(10));
        form.add(row("", sound));
        root.add(form, BorderLayout.CENTER);

        ModernButton start = new ModernButton("Start", ModernButton.Style.PRIMARY);
        ModernButton cancel = new ModernButton("Cancel", ModernButton.Style.SECONDARY);
        start.addActionListener(e -> {
            result = new Settings(whiteField.getText().trim(), blackField.getText().trim(),
                    (BoardTheme) themeBox.getSelectedItem(), blackBottom.isSelected(), sound.isSelected(),
                    rapidMode.isSelected() ? 10 : blitzMode.isSelected() ? 3 : 0);
            dispose();
        });
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(cancel);
        buttons.add(start);
        root.add(buttons, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(start);
        setContentPane(root);
        pack();
        setMinimumSize(new Dimension(560, getHeight()));
        setSize(new Dimension(560, getHeight()));
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    /** Hiển thị hộp thoại; trả về Optional.empty() nếu người dùng bấm Cancel. */
    public static Optional<Settings> show(JFrame owner, Settings current) {
        NewGameDialog dialog = new NewGameDialog(owner, current);
        dialog.setVisible(true);
        return Optional.ofNullable(dialog.result);
    }

    private static JPanel row(String label, JComponent field) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setPreferredSize(new Dimension(110, 30));
        l.setFont(UiFonts.sans(Font.PLAIN, 13f));
        l.setForeground(UiColors.TEXT_MUTED);
        row.add(l, BorderLayout.WEST);
        row.add(field, BorderLayout.CENTER);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        return row;
    }

    private static JTextField textField(String text) {
        JTextField f = new JTextField(text, 16);
        f.setFont(UiFonts.sans(Font.PLAIN, 14f));
        f.setBackground(UiColors.CARD);
        f.setForeground(UiColors.TEXT);
        f.setCaretColor(UiColors.GOLD_LIGHT);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiColors.BORDER),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        return f;
    }

    private static JRadioButton radio(String text, boolean selected) {
        JRadioButton r = new JRadioButton(text, selected);
        styleToggle(r);
        return r;
    }

    private static void styleToggle(javax.swing.AbstractButton b) {
        b.setOpaque(false);
        b.setForeground(UiColors.TEXT);
        b.setFont(UiFonts.sans(Font.PLAIN, 13f));
        b.setFocusPainted(false);
    }
}
