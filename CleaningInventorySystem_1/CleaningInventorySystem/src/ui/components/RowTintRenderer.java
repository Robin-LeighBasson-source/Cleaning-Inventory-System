package ui.components;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

/**
 * Tints an entire table row with a soft background colour when a given
 * status column contains a matching keyword (e.g. "LOW STOCK"). Applied to
 * every column except the status column itself (which already has its own
 * StatusBadgeRenderer), so a problem row is visible at a glance without
 * having to scan all the way over to the status column.
 */
public class RowTintRenderer extends DefaultTableCellRenderer {

    private final int statusColumnIndex;
    private final String matchKeyword;
    private final Color tintColor;

    public RowTintRenderer(int statusColumnIndex, String matchKeyword, Color tintColor) {
        this.statusColumnIndex = statusColumnIndex;
        this.matchKeyword = matchKeyword.toUpperCase();
        this.tintColor = tintColor;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                     boolean hasFocus, int row, int column) {
        Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        Object statusValue = table.getValueAt(row, statusColumnIndex);
        boolean matches = statusValue != null && statusValue.toString().toUpperCase().contains(matchKeyword);

        if (isSelected) {
            c.setBackground(table.getSelectionBackground());
        } else if (matches) {
            c.setBackground(tintColor);
        } else {
            c.setBackground(Color.WHITE);
        }
        return c;
    }
}
