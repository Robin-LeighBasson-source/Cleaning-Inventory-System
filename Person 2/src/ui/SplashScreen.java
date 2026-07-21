package ui;

import ui.components.AppLogo;
import ui.components.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * A short branded loading screen shown while the app performs its initial
 * checks (database reachability, etc). Small touch, but it's the first
 * thing anyone sees, and a blank white JFrame flashing into existence
 * reads as unfinished - this doesn't.
 */
public class SplashScreen extends JWindow {

    private final JProgressBar progressBar;
    private final JLabel statusLabel;

    public SplashScreen() {
        setSize(460, 280);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, Theme.PRIMARY_DARK, getWidth(), getHeight(), Theme.PRIMARY_LIGHT);
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 18, 18));

                // Decorative soft circles for a bit of visual texture
                g2.setColor(new Color(255, 255, 255, 18));
                g2.fillOval(getWidth() - 120, -40, 200, 200);
                g2.fillOval(-60, getHeight() - 100, 160, 160);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBounds(0, 0, 460, 280);

        AppLogo.Badge icon = new AppLogo.Badge(58);
        icon.setBounds(30, 28, 58, 58);

        JLabel title = new JLabel("<html><b>CampusClean</b><br><span style='font-weight:normal;font-size:11px'>University Cleaning Inventory &amp; Issuance System</span></html>");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        title.setBounds(30, 95, 400, 55);

        statusLabel = new JLabel("Starting up...");
        statusLabel.setFont(Theme.FONT_SMALL);
        statusLabel.setForeground(new Color(0xDDEDE4));
        statusLabel.setBounds(30, 200, 400, 20);

        progressBar = new JProgressBar();
        progressBar.setBounds(30, 225, 400, 6);
        progressBar.setIndeterminate(false);
        progressBar.setBorderPainted(false);
        progressBar.setForeground(Theme.ACCENT);
        progressBar.setBackground(new Color(255, 255, 255, 40));

        panel.add(icon);
        panel.add(title);
        panel.add(statusLabel);
        panel.add(progressBar);

        setContentPane(panel);
    }

    public void updateStatus(String text, int percent) {
        SwingUtilities.invokeLater(() -> {
            statusLabel.setText(text);
            progressBar.setValue(percent);
        });
    }
}
