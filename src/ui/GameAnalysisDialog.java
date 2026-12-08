package ui;

import logic.MoveHistory;
import logic.MoveRecord;
import model.Move;
import model.MoveType;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Review of the recorded game. Labels are rule-based annotations, not engine evaluations. */
public final class GameAnalysisDialog {
    private GameAnalysisDialog() {}

    public static void show(Window owner, MoveHistory history) {
        JDialog dialog = new JDialog(owner, "Chess_Team8 · Game analysis", Dialog.ModalityType.APPLICATION_MODAL);
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(new Color(0x10152C));
        root.setBorder(new EmptyBorder(20, 22, 18, 22));
        JLabel title = new JLabel("GAME ANALYSIS  /  MOVE REVIEW");
        title.setForeground(new Color(0xF2D58B));
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        JLabel note = new JLabel("Move annotations are based on chess events; this build does not run a full analysis engine.");
        note.setForeground(new Color(0xB9B5D0));
        JPanel header = new JPanel(new GridLayout(0, 1, 0, 6)); header.setOpaque(false);
        header.add(title); header.add(note); root.add(header, BorderLayout.NORTH);

        String[] columns = {"#", "SIDE", "MOVE", "EVENT / NOTE"};
        Object[][] rows = new Object[history.getRecords().size()][4];
        int i = 0;
        for (MoveRecord record : history.getRecords()) {
            Move move = record.getMove();
            rows[i][0] = record.getMoveNumber();
            rows[i][1] = record.getColor().name();
            rows[i][2] = record.getSan();
            rows[i][3] = describe(move, record);
            i++;
        }
        JTable table = new JTable(rows, columns);
        table.setFillsViewportHeight(true); table.setRowHeight(27);
        table.setBackground(new Color(0x1B213B)); table.setForeground(new Color(0xF1F0FA));
        table.setGridColor(new Color(0x3D4261)); table.setSelectionBackground(new Color(0x514274));
        table.getTableHeader().setBackground(new Color(0x292342));
        table.getTableHeader().setForeground(new Color(0xF2D58B));
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(new Color(0x1B213B));
        root.add(scroll, BorderLayout.CENTER);

        JTextArea pgn = new JTextArea(history.toPgnMoveText(), 3, 40);
        pgn.setLineWrap(true); pgn.setWrapStyleWord(true); pgn.setEditable(false);
        pgn.setBackground(new Color(0x1B213B)); pgn.setForeground(new Color(0xDAD8EB));
        pgn.setBorder(new EmptyBorder(9, 10, 9, 10));
        JButton close = new JButton("CLOSE REVIEW");
        close.setBackground(new Color(0xD8B76C)); close.setForeground(new Color(0x201A2D));
        close.setFocusPainted(false); close.addActionListener(e -> dialog.dispose());
        JPanel footer = new JPanel(new BorderLayout(8, 8)); footer.setOpaque(false);
        footer.add(new JLabel("MOVE LIST (PGN NOTATION)"), BorderLayout.NORTH);
        footer.add(pgn, BorderLayout.CENTER); footer.add(close, BorderLayout.EAST);
        root.add(footer, BorderLayout.SOUTH);
        dialog.setContentPane(root); dialog.setSize(760, 540); dialog.setMinimumSize(new Dimension(650, 420));
        dialog.setLocationRelativeTo(owner); dialog.setVisible(true);
    }

    private static String describe(Move move, MoveRecord record) {
        if (record.getStatusAfter().isGameOver()) return "Game-ending move";
        if (record.getStatusAfter().isKingAttacked()) return "Check";
        if (move.isPromotion()) return "Promotion";
        if (move.isCapture()) return "Capture";
        if (move.getType() == MoveType.CASTLE_KINGSIDE || move.getType() == MoveType.CASTLE_QUEENSIDE) return "Castling";
        return "Quiet move · no tactical grade available";
    }
}
