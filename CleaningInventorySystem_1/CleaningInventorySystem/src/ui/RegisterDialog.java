package ui;

import exception.DuplicateEntryException;
import exception.ValidationException;
import model.Role;
import service.AuthService;
import ui.components.RoundedButton;
import ui.components.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Modal dialog for new staff registration, launched from the login screen. */
public class RegisterDialog extends JDialog {

    private JTextField txtUsername, txtFullName, txtEmail;
    private JPasswordField txtPassword, txtConfirm;
    private JComboBox<Role> cmbRole;
    private JLabel lblMessage;
    private final AuthService authService = new AuthService();

    public RegisterDialog(Frame owner) {
        super(owner, "Create Staff Account", true);
        setSize(420, 520);
        setLocationRelativeTo(owner);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {
        JPanel content = new JPanel();
        content.setBackground(Color.WHITE);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(28, 28, 24, 28));

        JLabel heading = new JLabel("Register New Staff Member");
        heading.setFont(Theme.FONT_HEADING);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Accounts are used to log stock issuances against staff members.");
        sub.setFont(Theme.FONT_SMALL);
        sub.setForeground(Theme.TEXT_MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setBorder(new EmptyBorder(2, 0, 18, 0));

        txtFullName = addField(content, "Full Name");
        txtUsername = addField(content, "Username");
        txtEmail = addField(content, "Email Address");
        txtPassword = (JPasswordField) addField(content, "Password", true);
        txtConfirm = (JPasswordField) addField(content, "Confirm Password", true);

        JLabel lblRole = new JLabel("Role");
        lblRole.setFont(Theme.FONT_SUBHEAD);
        lblRole.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblRole.setBorder(new EmptyBorder(12, 0, 4, 0));
        cmbRole = new JComboBox<>(Role.values());
        cmbRole.setAlignmentX(Component.LEFT_ALIGNMENT);
        cmbRole.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cmbRole.setFont(Theme.FONT_BODY);

        lblMessage = new JLabel(" ");
        lblMessage.setFont(Theme.FONT_SMALL);
        lblMessage.setForeground(Theme.DANGER);
        lblMessage.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblMessage.setBorder(new EmptyBorder(12, 0, 4, 0));

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 10, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnRow.setBorder(new EmptyBorder(10, 0, 0, 0));
        JButton btnCancel = new JButton("Cancel");
        btnCancel.setFocusPainted(false);
        btnCancel.addActionListener(e -> dispose());
        RoundedButton btnRegister = new RoundedButton("Register", Theme.ACCENT, Theme.ACCENT_HOVER, Color.WHITE);
        btnRegister.addActionListener(e -> doRegister());
        btnRow.add(btnCancel);
        btnRow.add(btnRegister);

        content.add(heading);
        content.add(sub);
        content.add(lblRole);
        content.add(cmbRole);
        content.add(lblMessage);
        content.add(btnRow);

        setContentPane(content);
    }

    private JTextField addField(JPanel parent, String label) {
        return addField(parent, label, false);
    }

    private JTextField addField(JPanel parent, String label, boolean password) {
        JLabel l = new JLabel(label);
        l.setFont(Theme.FONT_SUBHEAD);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setBorder(new EmptyBorder(8, 0, 4, 0));

        JTextField field = password ? new JPasswordField() : new JTextField();
        field.setFont(Theme.FONT_BODY);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1, true),
                new EmptyBorder(4, 8, 4, 8)));

        parent.add(l);
        parent.add(field);
        return field;
    }

    private void doRegister() {
        lblMessage.setText(" ");
        String password = new String(txtPassword.getPassword());
        String confirm = new String(txtConfirm.getPassword());

        if (!password.equals(confirm)) {
            lblMessage.setText("Passwords do not match.");
            return;
        }

        try {
            authService.register(
                    txtUsername.getText(),
                    txtFullName.getText(),
                    txtEmail.getText(),
                    password,
                    (Role) cmbRole.getSelectedItem());
            ui.components.AppDialogs.success(this,
                    "Registration Complete", "Account created successfully. You can now sign in.");
            dispose();
        } catch (ValidationException | DuplicateEntryException ex) {
            lblMessage.setText(ex.getMessage());
        } catch (Exception ex) {
            lblMessage.setText("Unexpected error: " + ex.getMessage());
        }
    }
}
