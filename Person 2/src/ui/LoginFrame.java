package ui;

import dao.DBConnection;
import exception.AuthenticationException;
import model.User;
import service.AuthService;
import ui.components.RoundedButton;
import ui.components.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/**
 * The application's entry screen. Splits the window into a branded green
 * panel and a clean white login form, and checks the database connection
 * up front so a mis-configured DBConnection fails with a clear message
 * instead of a confusing stack trace later.
 */
public class LoginFrame extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JLabel lblMessage;
    private final AuthService authService = new AuthService();

    public LoginFrame() {
        setTitle("University Cleaning Inventory & Issuance System - Login");
        setSize(920, 560);
        setMinimumSize(new Dimension(820, 520));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setIconImage(ui.components.AppLogo.getImage(64));

        add(buildBrandPanel(), BorderLayout.WEST);
        add(buildFormPanel(), BorderLayout.CENTER);

        getRootPane().setDefaultButton(null);
        checkDatabaseConnection();
    }

    private JPanel buildBrandPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, Theme.PRIMARY_DARK, 0, getHeight(), Theme.PRIMARY_LIGHT);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Decorative soft circles - purely cosmetic, gives the
                // brand panel some depth instead of a flat gradient.
                g2.setColor(new Color(255, 255, 255, 16));
                g2.fillOval(getWidth() - 140, -60, 260, 260);
                g2.fillOval(-80, getHeight() - 160, 220, 220);
                g2.setColor(new Color(255, 255, 255, 10));
                g2.fillOval(getWidth() / 2 - 40, getHeight() / 2 + 40, 160, 160);
            }
        };
        panel.setPreferredSize(new Dimension(360, 0));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(60, 40, 40, 40));

        ui.components.AppLogo.Badge icon = new ui.components.AppLogo.Badge(58);
        icon.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("<html>University<br>Cleaning Inventory<br>&amp; Issuance System</html>");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        title.setBorder(new EmptyBorder(20, 0, 16, 0));

        JLabel subtitle = new JLabel("<html>Manage cleaning materials, suppliers,<br>cleaners and stock issuance from<br>one secure dashboard.</html>");
        subtitle.setFont(Theme.FONT_BODY);
        subtitle.setForeground(new Color(0xDDEDE4));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(icon);
        panel.add(title);
        panel.add(subtitle);
        panel.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("Belgium Campus iTversity  |  PRG37(8)1");
        footer.setFont(Theme.FONT_SMALL);
        footer.setForeground(new Color(0xB9D6C6));
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(footer);

        return panel;
    }

    private JPanel buildFormPanel() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(Theme.BG_LIGHT);

        JPanel form = new JPanel();
        form.setBackground(Theme.BG_LIGHT);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(360, 400));

        JLabel heading = new JLabel("Welcome back");
        heading.setFont(Theme.FONT_TITLE);
        heading.setForeground(Theme.TEXT_DARK);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Sign in to continue");
        sub.setFont(Theme.FONT_BODY);
        sub.setForeground(Theme.TEXT_MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setBorder(new EmptyBorder(2, 0, 24, 0));

        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(Theme.FONT_SUBHEAD);
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtUsername = new JTextField();
        styleField(txtUsername);

        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(Theme.FONT_SUBHEAD);
        lblPass.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblPass.setBorder(new EmptyBorder(14, 0, 0, 0));
        txtPassword = new JPasswordField();
        styleField(txtPassword);
        txtPassword.setEchoChar('\u2022');

        JPanel passwordRow = new JPanel(new BorderLayout());
        passwordRow.setOpaque(false);
        passwordRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        JButton togglePassword = new JButton("Show");
        togglePassword.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        togglePassword.setFont(Theme.FONT_SMALL);
        togglePassword.setFocusPainted(false);
        togglePassword.setContentAreaFilled(false);
        togglePassword.setBorderPainted(false);
        togglePassword.setForeground(Theme.PRIMARY);
        togglePassword.setCursor(new Cursor(Cursor.HAND_CURSOR));
        togglePassword.addActionListener(e -> {
            boolean showing = txtPassword.getEchoChar() == 0;
            txtPassword.setEchoChar(showing ? '\u2022' : (char) 0);
            togglePassword.setText(showing ? "Show" : "Hide");
        });
        passwordRow.add(txtPassword, BorderLayout.CENTER);
        passwordRow.add(togglePassword, BorderLayout.EAST);

        lblMessage = new JLabel(" ");
        lblMessage.setFont(Theme.FONT_SMALL);
        lblMessage.setForeground(Theme.DANGER);
        lblMessage.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblMessage.setBorder(new EmptyBorder(10, 0, 6, 0));

        RoundedButton btnLogin = new RoundedButton("Sign In", Theme.ACCENT, Theme.ACCENT_HOVER, Color.WHITE);
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnLogin.addActionListener(e -> attemptLogin());

        JPanel registerRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        registerRow.setOpaque(false);
        registerRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        registerRow.setBorder(new EmptyBorder(16, 0, 0, 0));
        JLabel noAccount = new JLabel("Need access? ");
        noAccount.setFont(Theme.FONT_BODY);
        noAccount.setForeground(Theme.TEXT_MUTED);
        JButton linkRegister = new JButton("Request an account");
        linkRegister.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        linkRegister.setFont(Theme.FONT_SUBHEAD);
        linkRegister.setForeground(Theme.PRIMARY);
        linkRegister.setBorderPainted(false);
        linkRegister.setContentAreaFilled(false);
        linkRegister.setCursor(new Cursor(Cursor.HAND_CURSOR));
        linkRegister.addActionListener(e -> new RegisterDialog(this).setVisible(true));
        registerRow.add(noAccount);
        registerRow.add(linkRegister);

        JLabel hint = new JLabel("<html><i>Demo Supervisor login:</i> admin / Admin@123<br><i>Demo Storekeeper login:</i> store1 / Store@123</html>");
        hint.setFont(Theme.FONT_SMALL);
        hint.setForeground(Theme.TEXT_MUTED);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        hint.setBorder(new EmptyBorder(30, 0, 0, 0));

        KeyAdapter enterToSubmit = new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) attemptLogin();
            }
        };
        txtUsername.addKeyListener(enterToSubmit);
        txtPassword.addKeyListener(enterToSubmit);

        form.add(heading);
        form.add(sub);
        form.add(lblUser);
        form.add(Box.createVerticalStrut(6));
        form.add(txtUsername);
        form.add(lblPass);
        form.add(Box.createVerticalStrut(6));
        form.add(passwordRow);
        form.add(lblMessage);
        form.add(Box.createVerticalStrut(8));
        form.add(btnLogin);
        form.add(registerRow);
        form.add(hint);

        wrapper.add(form);
        return wrapper;
    }

    private void styleField(JTextField field) {
        field.setFont(Theme.FONT_BODY);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1, true),
                new EmptyBorder(6, 10, 6, 10)));
    }

    private void checkDatabaseConnection() {
        if (!DBConnection.testConnection()) {
            ui.components.AppDialogs.warning(this, "Database Connection",
                    "Could not connect to the PostgreSQL database.\n\n"
                            + "Please check that:\n"
                            + "1. PostgreSQL is running\n"
                            + "2. The 'cleaning_inventory' database exists (run sql/schema.sql)\n"
                            + "3. The credentials in dao/DBConnection.java are correct\n\n"
                            + "The application will still open, but no data will load until this is fixed.");
        }
    }

    private void attemptLogin() {
        lblMessage.setText(" ");
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());
        try {
            User user = authService.login(username, password);
            utils.SessionManager.login(user);
            new MainFrame().setVisible(true);
            dispose();
        } catch (AuthenticationException ex) {
            lblMessage.setText(ex.getMessage());
        } catch (Exception ex) {
            lblMessage.setText("Unexpected error: " + ex.getMessage());
        }
    }
}
