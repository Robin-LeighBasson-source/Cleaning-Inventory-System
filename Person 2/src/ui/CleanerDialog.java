package ui;

import exception.DuplicateEntryException;
import exception.ValidationException;
import model.Cleaner;
import service.CleanerService;
import ui.components.RoundedButton;
import ui.components.SecondaryButton;
import ui.components.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;

/** Add/Edit dialog for a Cleaner (university cleaning staff member). */
public class CleanerDialog extends JDialog {

    private final Cleaner existing;
    private boolean saved = false;
    private JTextField txtFirstName, txtLastName, txtEmployeeId, txtDepartment, txtPhone, txtEmail;
    private JCheckBox chkActive;
    private JLabel lblMessage;
    private final CleanerService cleanerService = new CleanerService();

    public CleanerDialog(Frame owner, Cleaner existing) {
        super(owner, existing == null ? "Add Cleaner" : "Edit Cleaner", true);
        this.existing = existing;
        setSize(420, 560);
        setLocationRelativeTo(owner);
        setResizable(false);
        buildUI();
    }

    public boolean isSaved() { return saved; }

    private void buildUI() {
        JPanel content = new JPanel();
        content.setBackground(Color.WHITE);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(24, 26, 20, 26));

        JLabel heading = new JLabel(existing == null ? "Add New Cleaner" : "Edit Cleaner");
        heading.setFont(Theme.FONT_HEADING);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(heading);
        content.add(Box.createVerticalStrut(14));

        txtFirstName = addField(content, "First Name *");
        txtLastName = addField(content, "Last Name *");
        txtEmployeeId = addField(content, "Employee ID *");
        txtDepartment = addField(content, "Department (e.g. Housekeeping)");
        txtPhone = addField(content, "Phone Number");
        txtEmail = addField(content, "Email Address");

        chkActive = new JCheckBox("Active employee");
        chkActive.setSelected(true);
        chkActive.setOpaque(false);
        chkActive.setFont(Theme.FONT_BODY);
        chkActive.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(chkActive);

        lblMessage = new JLabel(" ");
        lblMessage.setFont(Theme.FONT_SMALL);
        lblMessage.setForeground(Theme.DANGER);
        lblMessage.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblMessage.setBorder(new EmptyBorder(10, 0, 4, 0));
        content.add(lblMessage);

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 10, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnRow.setBorder(new EmptyBorder(6, 0, 0, 0));
        SecondaryButton btnCancel = new SecondaryButton("Cancel");
        btnCancel.setFocusPainted(false);
        btnCancel.addActionListener(e -> dispose());
        RoundedButton btnSave = new RoundedButton("Save Cleaner", Theme.ACCENT, Theme.ACCENT_HOVER, Color.WHITE);
        btnSave.addActionListener(e -> doSave());
        btnRow.add(btnCancel);
        btnRow.add(btnSave);
        content.add(btnRow);

        if (existing != null) populateFields();
        setContentPane(content);
    }

    private void populateFields() {
        txtFirstName.setText(existing.getFirstName());
        txtLastName.setText(existing.getLastName());
        txtEmployeeId.setText(existing.getEmployeeId());
        txtDepartment.setText(existing.getDepartment());
        txtPhone.setText(existing.getPhone());
        txtEmail.setText(existing.getEmail());
        chkActive.setSelected(existing.isActive());
    }

    private void doSave() {
        lblMessage.setText(" ");
        try {
            Cleaner c = existing == null ? new Cleaner() : existing;
            c.setFirstName(txtFirstName.getText().trim());
            c.setLastName(txtLastName.getText().trim());
            c.setEmployeeId(txtEmployeeId.getText().trim());
            c.setDepartment(txtDepartment.getText().trim());
            c.setPhone(txtPhone.getText().trim());
            c.setEmail(txtEmail.getText().trim());
            c.setActive(chkActive.isSelected());
            if (existing == null) c.setHireDate(LocalDate.now());

            cleanerService.save(c, existing == null);
            saved = true;
            dispose();
        } catch (ValidationException | DuplicateEntryException ex) {
            lblMessage.setText(ex.getMessage());
        } catch (Exception ex) {
            lblMessage.setText("Unexpected error: " + ex.getMessage());
        }
    }

    private JTextField addField(JPanel parent, String labelText) {
        JLabel l = new JLabel(labelText);
        l.setFont(Theme.FONT_SUBHEAD);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        parent.add(l);
        JTextField field = new JTextField();
        field.setFont(Theme.FONT_BODY);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1, true), new EmptyBorder(4, 8, 4, 8)));
        parent.add(field);
        parent.add(Box.createVerticalStrut(8));
        return field;
    }
}
