package ui;

import ui.components.SecondaryButton;
import ui.components.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Simple branded "About" dialog - shown from the top bar help icon. */
public class AboutDialog extends JDialog {

    public AboutDialog(Frame owner) {
        super(owner, "About", true);
        setSize(400, 360);
        setLocationRelativeTo(owner);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {
        JPanel content = new JPanel();
        content.setBackground(Color.WHITE);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(30, 28, 24, 28));

        ui.components.AppLogo.Badge icon = new ui.components.AppLogo.Badge(52);
        icon.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("CampusClean");
        title.setFont(Theme.FONT_TITLE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        title.setBorder(new EmptyBorder(10, 0, 2, 0));

        JLabel subtitle = new JLabel("University Cleaning Inventory & Issuance System");
        subtitle.setFont(Theme.FONT_BODY);
        subtitle.setForeground(Theme.TEXT_MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel version = new JLabel("Version 3.0  \u2022  Track B (Java Swing)");
        version.setFont(Theme.FONT_SMALL);
        version.setForeground(Theme.TEXT_MUTED);
        version.setAlignmentX(Component.LEFT_ALIGNMENT);
        version.setBorder(new EmptyBorder(12, 0, 16, 0));

        JLabel body = new JLabel("<html><div style='width:300px'>"
                + "Built with Core Java, Swing and JDBC/PostgreSQL for "
                + "Belgium Campus iTversity's Programming 37(8)1 project. "
                + "Manages cleaning materials, suppliers, cleaners and stock "
                + "issuance with admin-approved role-based access, transactional "
                + "stock control, live dashboard analytics and full CRUD across "
                + "every module."
                + "</div></html>");
        body.setFont(Theme.FONT_BODY);
        body.setForeground(Theme.TEXT_DARK);
        body.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel tech = new JLabel("<html><br><b>Tech stack:</b> Java 17+, Swing, JDBC, PostgreSQL</html>");
        tech.setFont(Theme.FONT_SMALL);
        tech.setForeground(Theme.TEXT_MUTED);
        tech.setAlignmentX(Component.LEFT_ALIGNMENT);
        tech.setBorder(new EmptyBorder(6, 0, 0, 0));

        SecondaryButton close = new SecondaryButton("Close");
        close.setAlignmentX(Component.LEFT_ALIGNMENT);
        close.setFocusPainted(false);
        close.addActionListener(e -> dispose());
        close.setBorder(new EmptyBorder(10, 0, 0, 0));

        content.add(icon);
        content.add(title);
        content.add(subtitle);
        content.add(version);
        content.add(body);
        content.add(tech);
        content.add(Box.createVerticalGlue());
        content.add(close);

        setContentPane(content);
    }
}
