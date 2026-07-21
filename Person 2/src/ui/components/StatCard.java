package ui.components;

import javax.swing.*;
import java.awt.*;

/** A rounded summary card used on the dashboard (Total Materials, Low Stock, etc). */
public class StatCard extends JPanel {

    private final JLabel valueLabel;

    public StatCard(String title, String initialValue, Color accent, String icon) {
        setLayout(new BorderLayout());
        setBackground(Theme.CARD_BG);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        JPanel stripe = new JPanel();
        stripe.setPreferredSize(new Dimension(10, 10));
        stripe.setBackground(accent);
        top.add(iconLabel, BorderLayout.WEST);
        top.add(stripe, BorderLayout.EAST);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.FONT_SUBHEAD);
        titleLabel.setForeground(Theme.TEXT_MUTED);

        valueLabel = new JLabel(initialValue);
        valueLabel.setFont(Theme.FONT_STAT);
        valueLabel.setForeground(Theme.TEXT_DARK);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        center.add(titleLabel);
        center.add(Box.createVerticalStrut(4));
        center.add(valueLabel);

        add(top, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }
}
