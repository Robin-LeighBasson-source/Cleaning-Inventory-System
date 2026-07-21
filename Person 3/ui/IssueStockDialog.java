package ui;

import dao.CleanerDAO;
import dao.MaterialDAO;
import exception.InsufficientStockException;
import exception.ValidationException;
import model.Cleaner;
import model.Material;
import model.StockIssuance;
import service.InventoryService;
import ui.components.RoundedButton;
import ui.components.SecondaryButton;
import ui.components.Theme;
import utils.SessionManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/** Dialog used to issue cleaning materials to a cleaner. */
public class IssueStockDialog extends JDialog {

    private boolean saved = false;
    private JComboBox<Material> cmbMaterial;
    private JComboBox<Cleaner> cmbCleaner;
    private JSpinner spnQuantity;
    private JTextField txtPurpose;
    private JLabel lblStock, lblMessage;
    private final InventoryService inventoryService = new InventoryService();

    public IssueStockDialog(Frame owner) {
        super(owner, "Issue Stock", true);
        setSize(420, 460);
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

        JLabel heading = new JLabel("Issue Cleaning Material");
        heading.setFont(Theme.FONT_HEADING);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(heading);
        content.add(Box.createVerticalStrut(4));
        JLabel sub = new JLabel("Stock is deducted automatically once confirmed.");
        sub.setFont(Theme.FONT_SMALL);
        sub.setForeground(Theme.TEXT_MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(sub);
        content.add(Box.createVerticalStrut(16));

        content.add(label("Material *"));
        cmbMaterial = new JComboBox<>();
        styleCombo(cmbMaterial);
        loadMaterials();
        cmbMaterial.addActionListener(e -> updateStockLabel());
        content.add(cmbMaterial);

        lblStock = new JLabel(" ");
        lblStock.setFont(Theme.FONT_SMALL);
        lblStock.setForeground(Theme.TEXT_MUTED);
        lblStock.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblStock.setBorder(new EmptyBorder(4, 0, 10, 0));
        content.add(lblStock);

        content.add(label("Issue To (Cleaner) *"));
        cmbCleaner = new JComboBox<>();
        styleCombo(cmbCleaner);
        loadCleaners();
        content.add(cmbCleaner);
        content.add(Box.createVerticalStrut(10));

        content.add(label("Quantity *"));
        spnQuantity = new JSpinner(new SpinnerNumberModel(1, 1, 100000, 1));
        spnQuantity.setAlignmentX(Component.LEFT_ALIGNMENT);
        spnQuantity.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        content.add(spnQuantity);
        content.add(Box.createVerticalStrut(10));

        content.add(label("Purpose / Notes"));
        txtPurpose = new JTextField();
        txtPurpose.setFont(Theme.FONT_BODY);
        txtPurpose.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtPurpose.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        txtPurpose.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1, true), new EmptyBorder(4, 8, 4, 8)));
        content.add(txtPurpose);

        lblMessage = new JLabel(" ");
        lblMessage.setFont(Theme.FONT_SMALL);
        lblMessage.setForeground(Theme.DANGER);
        lblMessage.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblMessage.setBorder(new EmptyBorder(12, 0, 4, 0));
        content.add(lblMessage);

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 10, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnRow.setBorder(new EmptyBorder(6, 0, 0, 0));
        SecondaryButton btnCancel = new SecondaryButton("Cancel");
        btnCancel.setFocusPainted(false);
        btnCancel.addActionListener(e -> dispose());
        RoundedButton btnIssue = new RoundedButton("Issue Stock", Theme.ACCENT, Theme.ACCENT_HOVER, Color.WHITE);
        btnIssue.addActionListener(e -> doIssue());
        btnRow.add(btnCancel);
        btnRow.add(btnIssue);
        content.add(btnRow);

        setContentPane(content);
        updateStockLabel();
    }

    private void loadMaterials() {
        try {
            List<Material> materials = new MaterialDAO().readAll();
            for (Material m : materials) cmbMaterial.addItem(m);
        } catch (Exception ex) {
            ui.components.AppDialogs.error(this, "Error", "Could not load materials: " + ex.getMessage());
        }
    }

    private void loadCleaners() {
        try {
            List<Cleaner> cleaners = new CleanerDAO().readAll();
            for (Cleaner c : cleaners) if (c.isActive()) cmbCleaner.addItem(c);
        } catch (Exception ex) {
            ui.components.AppDialogs.error(this, "Error", "Could not load cleaners: " + ex.getMessage());
        }
    }

    private void updateStockLabel() {
        Material m = (Material) cmbMaterial.getSelectedItem();
        if (m == null) {
            lblStock.setText(" ");
            return;
        }
        lblStock.setText("Available stock: " + m.getQuantity() + " " + m.getUnit()
                + (m.isLowStock() ? "  \u26A0 low stock" : ""));
        lblStock.setForeground(m.isLowStock() ? Theme.DANGER : Theme.TEXT_MUTED);
    }

    private void doIssue() {
        lblMessage.setText(" ");
        Material material = (Material) cmbMaterial.getSelectedItem();
        Cleaner cleaner = (Cleaner) cmbCleaner.getSelectedItem();

        if (material == null) { lblMessage.setText("No materials available. Add one first."); return; }
        if (cleaner == null) { lblMessage.setText("No active cleaners available. Add one first."); return; }

        StockIssuance issuance = new StockIssuance();
        issuance.setMaterialId(material.getId());
        issuance.setCleanerId(cleaner.getId());
        issuance.setUserId(SessionManager.getCurrentUser().getId());
        issuance.setQuantityIssued((Integer) spnQuantity.getValue());
        issuance.setPurpose(txtPurpose.getText().trim());

        try {
            inventoryService.issueMaterial(issuance);
            saved = true;
            dispose();
        } catch (ValidationException | InsufficientStockException ex) {
            lblMessage.setText(ex.getMessage());
        } catch (Exception ex) {
            lblMessage.setText("Unexpected error: " + ex.getMessage());
        }
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.FONT_SUBHEAD);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private void styleCombo(JComboBox<?> combo) {
        combo.setAlignmentX(Component.LEFT_ALIGNMENT);
        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        combo.setFont(Theme.FONT_BODY);
    }
}
