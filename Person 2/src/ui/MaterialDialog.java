package ui;

import dao.SupplierDAO;
import exception.ValidationException;
import model.Material;
import model.Supplier;
import service.MaterialService;
import ui.components.RoundedButton;
import ui.components.SecondaryButton;
import ui.components.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

/** Add/Edit dialog for a Material. */
public class MaterialDialog extends JDialog {

    private final Material existing;
    private boolean saved = false;

    private JTextField txtName, txtCategory, txtQuantity, txtReorder, txtUnit, txtCost;
    private JTextArea txtDescription;
    private JComboBox<Supplier> cmbSupplier;
    private JLabel lblMessage;
    private final MaterialService materialService = new MaterialService();

    public MaterialDialog(Frame owner, Material existing) {
        super(owner, existing == null ? "Add Material" : "Edit Material", true);
        this.existing = existing;
        setSize(440, 620);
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

        JLabel heading = new JLabel(existing == null ? "Add New Material" : "Edit Material");
        heading.setFont(Theme.FONT_HEADING);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(heading);
        content.add(Box.createVerticalStrut(14));

        txtName = addField(content, "Material Name *");
        txtCategory = addField(content, "Category (e.g. Cleaning Agent)");

        JLabel lblDesc = smallLabel("Description");
        content.add(lblDesc);
        txtDescription = new JTextArea(3, 20);
        txtDescription.setFont(Theme.FONT_BODY);
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);
        txtDescription.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1, true), new EmptyBorder(6, 8, 6, 8)));
        JScrollPane descScroll = new JScrollPane(txtDescription);
        descScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        descScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        content.add(descScroll);
        content.add(Box.createVerticalStrut(8));

        JPanel row1 = new JPanel(new GridLayout(1, 2, 10, 0));
        row1.setOpaque(false);
        row1.setAlignmentX(Component.LEFT_ALIGNMENT);
        row1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        txtQuantity = new JTextField();
        txtReorder = new JTextField();
        styleInline(txtQuantity);
        styleInline(txtReorder);
        row1.add(txtQuantity);
        row1.add(txtReorder);
        content.add(labelRow("Quantity *", "Reorder Level *"));
        content.add(row1);
        content.add(Box.createVerticalStrut(8));

        JPanel row2 = new JPanel(new GridLayout(1, 2, 10, 0));
        row2.setOpaque(false);
        row2.setAlignmentX(Component.LEFT_ALIGNMENT);
        row2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        txtUnit = new JTextField();
        txtCost = new JTextField();
        styleInline(txtUnit);
        styleInline(txtCost);
        row2.add(txtUnit);
        row2.add(txtCost);
        content.add(labelRow("Unit (bottle, box...) *", "Unit Cost (R)"));
        content.add(row2);
        content.add(Box.createVerticalStrut(8));

        content.add(smallLabel("Supplier *"));
        cmbSupplier = new JComboBox<>();
        cmbSupplier.setAlignmentX(Component.LEFT_ALIGNMENT);
        cmbSupplier.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cmbSupplier.setFont(Theme.FONT_BODY);
        loadSuppliers();
        content.add(cmbSupplier);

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
        RoundedButton btnSave = new RoundedButton("Save Material", Theme.ACCENT, Theme.ACCENT_HOVER, Color.WHITE);
        btnSave.addActionListener(e -> doSave());
        btnRow.add(btnCancel);
        btnRow.add(btnSave);
        content.add(btnRow);

        if (existing != null) populateFields();

        setContentPane(content);
    }

    private void loadSuppliers() {
        try {
            List<Supplier> suppliers = new SupplierDAO().readAll();
            for (Supplier s : suppliers) cmbSupplier.addItem(s);
        } catch (Exception ex) {
            ui.components.AppDialogs.error(this, "Error", "Could not load suppliers: " + ex.getMessage());
        }
    }

    private void populateFields() {
        txtName.setText(existing.getMaterialName());
        txtCategory.setText(existing.getCategory());
        txtDescription.setText(existing.getDescription());
        txtQuantity.setText(String.valueOf(existing.getQuantity()));
        txtReorder.setText(String.valueOf(existing.getReorderLevel()));
        txtUnit.setText(existing.getUnit());
        txtCost.setText(existing.getUnitCost().toPlainString());
        for (int i = 0; i < cmbSupplier.getItemCount(); i++) {
            if (cmbSupplier.getItemAt(i).getId() == existing.getSupplierId()) {
                cmbSupplier.setSelectedIndex(i);
                break;
            }
        }
    }

    private void doSave() {
        lblMessage.setText(" ");
        try {
            Material m = existing == null ? new Material() : existing;
            m.setMaterialName(txtName.getText().trim());
            m.setCategory(txtCategory.getText().trim());
            m.setDescription(txtDescription.getText().trim());
            m.setQuantity(utils.ValidationUtils.parsePositiveInt(txtQuantity.getText(), "Quantity"));
            m.setReorderLevel(utils.ValidationUtils.parsePositiveInt(txtReorder.getText(), "Reorder level"));
            m.setUnit(txtUnit.getText().trim());

            String costText = txtCost.getText().trim();
            m.setUnitCost(costText.isEmpty() ? BigDecimal.ZERO : new BigDecimal(costText));

            Supplier sel = (Supplier) cmbSupplier.getSelectedItem();
            m.setSupplierId(sel == null ? 0 : sel.getId());

            materialService.save(m, existing == null);
            saved = true;
            dispose();
        } catch (NumberFormatException ex) {
            lblMessage.setText("Unit cost must be a valid number.");
        } catch (ValidationException ex) {
            lblMessage.setText(ex.getMessage());
        } catch (Exception ex) {
            lblMessage.setText("Unexpected error: " + ex.getMessage());
        }
    }

    private JTextField addField(JPanel parent, String label) {
        parent.add(smallLabel(label));
        JTextField field = new JTextField();
        styleInline(field);
        parent.add(field);
        parent.add(Box.createVerticalStrut(8));
        return field;
    }

    private JLabel smallLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.FONT_SUBHEAD);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JPanel labelRow(String a, String b) {
        JPanel row = new JPanel(new GridLayout(1, 2, 10, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        row.add(smallLabel(a));
        row.add(smallLabel(b));
        return row;
    }

    private void styleInline(JTextField field) {
        field.setFont(Theme.FONT_BODY);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1, true), new EmptyBorder(4, 8, 4, 8)));
    }
}
