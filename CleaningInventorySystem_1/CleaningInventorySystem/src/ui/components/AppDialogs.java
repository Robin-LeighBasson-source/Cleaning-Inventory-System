package ui.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Branded replacements for JOptionPane. Every dialog in the system routes
 * through here so success, warning, error and confirmation messages all
 * share the same rounded-icon-badge look instead of the jarring default
 * Swing beep-and-grey-box dialog.
 */
public final class AppDialogs {

    private AppDialogs() { }

    public static void success(Component parent, String title, String message) {
        show(parent, title, message, "\u2705", Theme.SUCCESS, Theme.SUCCESS_BG);
    }

    public static void error(Component parent, String title, String message) {
        show(parent, title, message, "\u26D4", Theme.DANGER, Theme.DANGER_BG);
    }

    public static void warning(Component parent, String title, String message) {
        show(parent, title, message, "\u26A0\uFE0F", Theme.WARNING, Theme.WARNING_BG);
    }

    public static void info(Component parent, String title, String message) {
        show(parent, title, message, "\u2139\uFE0F", Theme.INFO, Theme.INFO_BG);
    }

    /** Returns true if the user clicked the affirmative (Yes/Confirm) button. */
    public static boolean confirm(Component parent, String title, String message, String confirmLabel) {
        JPanel panel = buildPanel(message, "\u2753", Theme.PRIMARY, Theme.INFO_BG);

        Object[] options = {confirmLabel, "Cancel"};
        int result = JOptionPane.showOptionDialog(parent, panel, title,
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                null, options, options[1]);
        return result == 0;
    }

    private static void show(Component parent, String title, String message, String icon, Color accent, Color accentBg) {
        JPanel panel = buildPanel(message, icon, accent, accentBg);
        JOptionPane.showMessageDialog(parent, panel, title, JOptionPane.PLAIN_MESSAGE);
    }

    private static JPanel buildPanel(String message, String icon, Color accent, Color accentBg) {
        JPanel panel = new JPanel(new BorderLayout(16, 0));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(6, 6, 6, 6));

        JLabel badge = new JLabel(icon, SwingConstants.CENTER);
        badge.setOpaque(true);
        badge.setBackground(accentBg);
        badge.setForeground(accent);
        badge.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        badge.setPreferredSize(new Dimension(44, 44));
        badge.setBorder(BorderFactory.createEmptyBorder());

        JLabel text = new JLabel("<html><div style='width:260px'>" + escape(message) + "</div></html>");
        text.setFont(Theme.FONT_BODY);
        text.setForeground(Theme.TEXT_DARK);

        panel.add(roundedBadge(badge), BorderLayout.WEST);
        panel.add(text, BorderLayout.CENTER);
        return panel;
    }

    private static JPanel roundedBadge(JLabel badge) {
        JPanel wrapper = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(badge.getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        wrapper.setOpaque(false);
        wrapper.setPreferredSize(new Dimension(44, 44));
        badge.setOpaque(false);
        wrapper.add(badge, BorderLayout.CENTER);
        return wrapper;
    }

    private static String escape(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
    }
}
