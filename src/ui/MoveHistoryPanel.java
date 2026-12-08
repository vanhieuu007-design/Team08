package ui;

import graphics.UiFonts;
import logic.MoveRecord;
import model.PieceColor;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

/**
 * Bảng lịch sử nước đi dạng "1. e4 e5 / 2. Nf3 Nc6 ...", tự cuộn tới nước mới nhất
 * và tô sáng nước vừa đi.
 */
public class MoveHistoryPanel extends JPanel {

    private final HistoryModel model = new HistoryModel();
    private final JTable table = new JTable(model);
    private final JScrollPane scroll;

    public MoveHistoryPanel() {
        super(new BorderLayout());
        setOpaque(false);

        JLabel title = new JLabel("MOVES");
        title.setFont(UiFonts.sans(Font.BOLD, 11.5f));
        title.setForeground(UiColors.TEXT_MUTED);
        title.setBorder(BorderFactory.createEmptyBorder(0, 4, 6, 0));
        add(title, BorderLayout.NORTH);

        table.setFont(UiFonts.sans(Font.PLAIN, 14f));
        table.setRowHeight(28);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setBackground(UiColors.CARD);
        table.setForeground(UiColors.TEXT);
        table.setFocusable(false);
        table.setRowSelectionAllowed(false);
        table.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setDefaultRenderer(Object.class, new CellRenderer());
        table.getColumnModel().getColumn(0).setMaxWidth(52);
        table.getColumnModel().getColumn(0).setPreferredWidth(46);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setResizingAllowed(false);
        header.setPreferredSize(new Dimension(10, 0)); // ẩn header
        header.setVisible(false);

        scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UiColors.BORDER));
        scroll.getViewport().setBackground(UiColors.CARD);
        scroll.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        scroll.setColumnHeaderView(null);
        add(scroll, BorderLayout.CENTER);
    }

    public void setRecords(List<MoveRecord> records) {
        model.setRecords(records);
        SwingUtilities.invokeLater(() -> {
            int rows = model.getRowCount();
            if (rows > 0) {
                Rectangle r = table.getCellRect(rows - 1, 0, true);
                table.scrollRectToVisible(r);
            }
        });
    }

    // ------------------------------------------------------------------ model

    private static final class HistoryModel extends AbstractTableModel {
        private final List<String[]> rows = new ArrayList<>();
        private int lastRow = -1;
        private int lastCol = -1;

        void setRecords(List<MoveRecord> records) {
            rows.clear();
            String[] current = null;
            for (MoveRecord r : records) {
                if (r.getColor() == PieceColor.WHITE || current == null) {
                    current = new String[]{r.getMoveNumber() + ".", "", ""};
                    rows.add(current);
                    if (r.getColor() == PieceColor.BLACK) {
                        current[1] = "…";
                    }
                }
                current[r.getColor() == PieceColor.WHITE ? 1 : 2] = r.getSan();
            }
            if (records.isEmpty()) {
                lastRow = -1;
                lastCol = -1;
            } else {
                MoveRecord last = records.get(records.size() - 1);
                lastRow = rows.size() - 1;
                lastCol = last.getColor() == PieceColor.WHITE ? 1 : 2;
            }
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return rows.size();
        }

        @Override
        public int getColumnCount() {
            return 3;
        }

        @Override
        public Object getValueAt(int row, int col) {
            return rows.get(row)[col];
        }

        @Override
        public String getColumnName(int column) {
            return column == 0 ? "#" : (column == 1 ? "White" : "Black");
        }

        boolean isLast(int row, int col) {
            return row == lastRow && col == lastCol;
        }
    }

    // ------------------------------------------------------------------ renderer

    private final class CellRenderer extends DefaultTableCellRenderer {
        private boolean highlight;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean sel, boolean focus,
                                                       int row, int col) {
            super.getTableCellRendererComponent(t, value, false, false, row, col);
            highlight = model.isLast(row, col);
            setOpaque(true);
            setBorder(BorderFactory.createEmptyBorder(0, col == 0 ? 12 : 10, 0, 6));
            setHorizontalAlignment(SwingConstants.LEFT);
            Color rowBg = row % 2 == 0 ? UiColors.CARD : new Color(0x201C18);
            setBackground(rowBg);
            if (col == 0) {
                setForeground(UiColors.TEXT_MUTED);
                setFont(UiFonts.sans(Font.PLAIN, 13f));
            } else {
                setForeground(highlight ? new Color(0x1C150B) : UiColors.TEXT);
                setFont(UiFonts.sans(highlight ? Font.BOLD : Font.PLAIN, 14f));
            }
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (highlight) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(UiColors.GOLD);
                g2.fillRoundRect(4, 4, getWidth() - 10, getHeight() - 8, 8, 8);
                g2.dispose();
                setOpaque(false);
                super.paintComponent(g);
                setOpaque(true);
            } else {
                super.paintComponent(g);
            }
        }
    }
}
