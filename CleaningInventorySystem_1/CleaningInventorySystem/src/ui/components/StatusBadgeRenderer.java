package ui.components;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

/**
 * Renders a table cell as a coloured pill badge - used for the material
 * "Status" column (OK / LOW STOCK) and the issuance "Status" column
 * (Issued / Returned) so problem rows are instantly visible.
 */
public class StatusBadgeRenderer extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                     boolean hasFocus, int row, int column) {
        JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setFont(Theme.FONT_SUBHEAD);
        label.setOpaque(true);
        label.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));

        String text = value == null ? "" : value.toString();
        String upper = text.toUpperCase();

        if (upper.contains("LOW")) {
            label.setBackground(Theme.DANGER_BG);
            label.setForeground(Theme.DANGER);
        } else if (upper.contains("ISSUED")) {
            label.setBackground(Theme.WARNING_BG);
            label.setForeground(Theme.WARNING);
        } else if (upper.contains("RETURNED") || upper.equals("OK") || upper.contains("ACTIVE")) {
            label.setBackground(Theme.SUCCESS_BG);
            label.setForeground(Theme.SUCCESS);
        } else {
            label.setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
            label.setForeground(Theme.TEXT_DARK);
        }
        return label;
    }
}
