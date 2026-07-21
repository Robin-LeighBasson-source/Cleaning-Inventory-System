package ui;

import exception.DuplicateEntryException;
import exception.ValidationException;
import service.AuthService;
import ui.components.RoundedButton;
import ui.components.SecondaryButton;
import ui.components.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Modal dialog for public staff-account requests, launched from the login
 * screen. Anyone can submit a request here, but it does NOT grant any
 * system access by itself - the account is created in "Pending Approval"
 * status and a Supervisor must review it (assigning a role) from the
 * User Access screen before it can be used to log in.
 */
public class RegisterDialog extends JDialog {

    private JTextField txtUsername, txtFullName, txtEmail;
    private JPasswordField txtPassword, txtConfirm;
    private JLabel lblMessage;
    private final AuthService authService = new AuthService();

    public RegisterDialog(Frame owner) {
        super(owner, "Request Staff Account", true);
        setSize(420, 560);
        setLocationRelativeTo(owner);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {
        JPanel content = new JPanel();
        content.setBackground(Color.WHITE);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(28, 28, 24, 28));

        JLabel heading = new JLabel("Request an Account");
        heading.setFont(Theme.FONT_HEADING);
        heading.setForeground(Theme.TEXT_DARK);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel noticeBox = new JPanel(new BorderLayout(10, 0));
        noticeBox.setBackground(Theme.PENDING_BG);
        noticeBox.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        noticeBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        noticeBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));
        JLabel noticeIcon = new JLabel("\uD83D\uDD12");
        JLabel noticeText = new JLabel("<html><div style='width:280px'><b>Approval required.</b> "
                + "Your account will be created but locked until a Supervisor reviews it "
                + "and grants you access.</div></html>");
        noticeText.setFont(Theme.FONT_SMALL);
        noticeText.setForeground(Theme.PENDING);
        noticeBox.add(noticeIcon, BorderLayout.WEST);
        noticeBox.add(noticeText, BorderLayout.CENTER);

        content.add(heading);
        content.add(Box.createVerticalStrut(10));
        content.add(noticeBox);
        content.add(Box.createVerticalStrut(6));

        txtFullName = addField(content, "Full Name");
        txtUsername = addField(content, "Username");
        txtEmail = addField(content, "Email Address");
        txtPassword = (JPasswordField) addField(content, "Password", true);
        txtConfirm = (JPasswordField) addField(content, "Confirm Password", true);

        lblMessage = new JLabel(" ");
        lblMessage.setFont(Theme.FONT_SMALL);
        lblMessage.setForeground(Theme.DANGER);
        lblMessage.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblMessage.setBorder(new EmptyBorder(8, 0, 4, 0));
        content.add(lblMessage);

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 10, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnRow.setBorder(new EmptyBorder(10, 0, 0, 0));
        SecondaryButton btnCancel = new SecondaryButton("Cancel");
        btnCancel.addActionListener(e -> dispose());
        RoundedButton btnRegister = new RoundedButton("Submit Request", Theme.ACCENT, Theme.ACCENT_HOVER, Color.WHITE);
        btnRegister.addActionListener(e -> doRegister());
        btnRow.add(btnCancel);
        btnRow.add(btnRegister);
        content.add(btnRow);

        setContentPane(content);
    }

    private JTextField addField(JPanel parent, String label) {
        return addField(parent, label, false);
    }

    private JTextField addField(JPanel parent, String label, boolean password) {
        JLabel l = new JLabel(label);
        l.setFont(Theme.FONT_SUBHEAD);
        l.setForeground(Theme.TEXT_DARK);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setBorder(new EmptyBorder(8, 0, 4, 0));

        JTextField field = password ? new JPasswordField() : new JTextField();
        field.setFont(Theme.FONT_BODY);
        field.setForeground(Theme.TEXT_DARK);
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
                    password);
            ui.components.AppDialogs.success(this, "Request Submitted",
                    "Your account request has been created. A Supervisor needs to review "
                            + "and approve it before you can sign in - check back soon.");
            dispose();
        } catch (ValidationException | DuplicateEntryException ex) {
            lblMessage.setText(ex.getMessage());
        } catch (Exception ex) {
            lblMessage.setText("Unexpected error: " + ex.getMessage());
        }
    }
}
