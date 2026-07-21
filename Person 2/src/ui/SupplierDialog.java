package ui;

import exception.ValidationException;
import model.Supplier;
import service.SupplierService;
import ui.components.RoundedButton;
import ui.components.SecondaryButton;
import ui.components.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Add/Edit dialog for a Supplier. */
public class SupplierDialog extends JDialog {

    private final Supplier existing;
    private boolean saved = false;
    private JTextField txtName, txtContact, txtPhone, txtEmail;
    private JTextArea txtAddress;
    private JLabel lblMessage;
    private final SupplierService supplierService = new SupplierService();

    public SupplierDialog(Frame owner, Supplier existing) {
        super(owner, existing == null ? "Add Supplier" : "Edit Supplier", true);
        this.existing = existing;
        setSize(420, 480);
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

        JLabel heading = new JLabel(existing == null ? "Add New Supplier" : "Edit Supplier");
        heading.setFont(Theme.FONT_HEADING);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(heading);
        content.add(Box.createVerticalStrut(14));

        txtName = addField(content, "Supplier Name *");
        txtContact = addField(content, "Contact Person *");
        txtPhone = addField(content, "Phone Number");
        txtEmail = addField(content, "Email Address");

        content.add(label("Address"));
        txtAddress = new JTextArea(3, 20);
        txtAddress.setFont(Theme.FONT_BODY);
        txtAddress.setLineWrap(true);
        txtAddress.setWrapStyleWord(true);
        txtAddress.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1, true), new EmptyBorder(6, 8, 6, 8)));
        JScrollPane sp = new JScrollPane(txtAddress);
        sp.setAlignmentX(Component.LEFT_ALIGNMENT);
        sp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        content.add(sp);

        lblMessage = new JLabel(" ");
        lblMessage.setFont(Theme.FONT_SMALL);
        lblMessage.setForeground(Theme.DANGER);
        lblMessage.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblMessage.setBorder(new EmptyBorder(10, 0, 4, 0));
        content.add(lblMessage);

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 10, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnRow.setBorder(new EmptyBorder(8, 0, 0, 0));
        SecondaryButton btnCancel = new SecondaryButton("Cancel");
        btnCancel.setFocusPainted(false);
        btnCancel.addActionListener(e -> dispose());
        RoundedButton btnSave = new RoundedButton("Save Supplier", Theme.ACCENT, Theme.ACCENT_HOVER, Color.WHITE);
        btnSave.addActionListener(e -> doSave());
        btnRow.add(btnCancel);
        btnRow.add(btnSave);
        content.add(btnRow);

        if (existing != null) populateFields();
        setContentPane(content);
    }

    private void populateFields() {
        txtName.setText(existing.getSupplierName());
        txtContact.setText(existing.getContactPerson());
        txtPhone.setText(existing.getPhone());
        txtEmail.setText(existing.getEmail());
        txtAddress.setText(existing.getAddress());
    }

    private void doSave() {
        lblMessage.setText(" ");
        try {
            Supplier s = existing == null ? new Supplier() : existing;
            s.setSupplierName(txtName.getText().trim());
            s.setContactPerson(txtContact.getText().trim());
            s.setPhone(txtPhone.getText().trim());
            s.setEmail(txtEmail.getText().trim());
            s.setAddress(txtAddress.getText().trim());

            supplierService.save(s, existing == null);
            saved = true;
            dispose();
        } catch (ValidationException ex) {
            lblMessage.setText(ex.getMessage());
        } catch (Exception ex) {
            lblMessage.setText("Unexpected error: " + ex.getMessage());
        }
    }

    private JTextField addField(JPanel parent, String labelText) {
        parent.add(label(labelText));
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

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.FONT_SUBHEAD);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }
}
