package ui.components;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

/** Applies a consistent, modern look to every JTable in the application. */
public final class TableStyler {

    private TableStyler() { }

    public static void style(JTable table) {
        table.setRowHeight(30);
        table.setFont(Theme.FONT_BODY);
        table.setForeground(Theme.TEXT_DARK);
        table.setGridColor(Theme.BORDER);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setSelectionBackground(new Color(0xDCFCE7));
        table.setSelectionForeground(Theme.TEXT_DARK);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(Theme.FONT_SUBHEAD);
        header.setBackground(Theme.TABLE_HEADER_BG);
        header.setForeground(Theme.TEXT_ON_DARK);
        header.setPreferredSize(new Dimension(0, 38));
        header.setReorderingAllowed(false);

        // Nimbus (and some native L&Fs) paint their own header gradient
        // regardless of setBackground/setForeground, which can wash out
        // the header text. A fully explicit renderer guarantees the
        // dark-teal header with white text renders identically everywhere.
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                                                             boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                label.setOpaque(true);
                label.setBackground(Theme.TABLE_HEADER_BG);
                label.setForeground(Theme.TEXT_ON_DARK);
                label.setFont(Theme.FONT_SUBHEAD);
                label.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
                return label;
            }
        };
        header.setDefaultRenderer(headerRenderer);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
    }

    public static JScrollPane wrap(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }
}
