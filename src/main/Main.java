package main;

import ui.ChessFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Điểm khởi chạy của game cờ vua "Chess_Team8".
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        // Bật khử răng cưa chữ và tăng tốc phần cứng (nếu có) trước khi tạo UI
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        System.setProperty("sun.java2d.uiScale.enabled", "true");

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // giữ Look & Feel mặc định nếu không đặt được
            }
            new ChessFrame().setVisible(true);
        });
    }
}
