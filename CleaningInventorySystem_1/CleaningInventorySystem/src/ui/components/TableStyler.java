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
        header.setBackground(Theme.PRIMARY_DARK);
        header.setForeground(Theme.TEXT_ON_DARK);
        header.setPreferredSize(new Dimension(0, 36));
        header.setReorderingAllowed(false);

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
