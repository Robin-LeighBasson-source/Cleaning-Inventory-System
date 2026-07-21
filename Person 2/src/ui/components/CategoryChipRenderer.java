package ui.components;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

/**
 * Renders the Materials table's "Category" column as a small coloured dot
 * plus text instead of plain text. Colours are assigned deterministically
 * from the category name (same palette as the dashboard's category donut
 * chart) so "Cleaning Agent" is always the same colour everywhere in the
 * app - a small consistency touch that makes categories easy to scan.
 */
public class CategoryChipRenderer extends DefaultTableCellRenderer {

    private static final Color[] PALETTE = {
            Theme.ACCENT, new Color(0x0EA5E9), new Color(0xF59E0B),
            new Color(0x8B5CF6), new Color(0xEC4899), new Color(0x14B8A6)
    };

    private final Integer tintStatusColumn;
    private final String tintKeyword;
    private final Color tintColor;

    /** Plain category chip, no row tinting. */
    public CategoryChipRenderer() {
        this(null, null, null);
    }

    /** Category chip that also tints its background when the row matches a status keyword (e.g. low stock). */
    public CategoryChipRenderer(Integer tintStatusColumn, String tintKeyword, Color tintColor) {
        this.tintStatusColumn = tintStatusColumn;
        this.tintKeyword = tintKeyword == null ? null : tintKeyword.toUpperCase();
        this.tintColor = tintColor;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                     boolean hasFocus, int row, int column) {
        JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        String text = value == null || value.toString().isBlank() ? "Uncategorised" : value.toString();

        Color dotColor = PALETTE[Math.floorMod(text.hashCode(), PALETTE.length)];
        label.setIcon(new DotIcon(dotColor, 9));
        label.setIconTextGap(8);
        label.setText(text);

        if (tintStatusColumn != null) {
            Object statusValue = table.getValueAt(row, tintStatusColumn);
            boolean matches = statusValue != null && statusValue.toString().toUpperCase().contains(tintKeyword);
            if (isSelected) {
                label.setBackground(table.getSelectionBackground());
            } else if (matches) {
                label.setBackground(tintColor);
            } else {
                label.setBackground(Color.WHITE);
            }
        }
        return label;
    }

    /** A tiny filled-circle icon drawn with Java2D - no image asset needed. */
    private static class DotIcon implements Icon {
        private final Color color;
        private final int size;

        DotIcon(Color color, int size) {
            this.color = color;
            this.size = size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(x, y + 3, size, size);
            g2.dispose();
        }

        @Override public int getIconWidth() { return size; }
        @Override public int getIconHeight() { return size; }
    }
}
