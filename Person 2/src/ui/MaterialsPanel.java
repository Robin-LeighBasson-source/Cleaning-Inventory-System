package ui;

import exception.ValidationException;
import model.Material;
import service.MaterialService;
import ui.components.AppDialogs;
import ui.components.SecondaryButton;
import ui.components.StatusBadgeRenderer;
import ui.components.TableStyler;
import ui.components.Theme;
import ui.components.Toast;
import utils.CsvExporter;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

/** Materials Management screen - full CRUD with search and low-stock highlighting. */
public class MaterialsPanel extends JPanel implements SearchableModule {

    private final MaterialService materialService = new MaterialService();
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField txtSearch;

    public MaterialsPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG_LIGHT);
        setBorder(new EmptyBorder(24, 24, 24, 24));
        buildUI();
    }

    private void buildUI() {
        add(PanelHeaderFactory.build(
                "Materials Management",
                "Track cleaning materials, quantities and reorder levels.",
                txtSearchField -> { txtSearch = txtSearchField; },
                this::doSearch,
                "+ Add Material",
                this::openAddDialog
        ), BorderLayout.NORTH);

        String[] columns = {"ID", "Name", "Category", "Quantity", "Reorder Lvl", "Unit", "Supplier", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        TableStyler.style(table);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(7).setCellRenderer(new StatusBadgeRenderer());
        ui.components.RowTintRenderer lowStockTint =
                new ui.components.RowTintRenderer(7, "LOW STOCK", new Color(0xFEF2F2));
        for (int col = 0; col < 7; col++) {
            if (col == 2) continue; // Category column gets its own coloured-chip renderer below
            table.getColumnModel().getColumn(col).setCellRenderer(lowStockTint);
        }
        table.getColumnModel().getColumn(2).setCellRenderer(
                new ui.components.CategoryChipRenderer(7, "LOW STOCK", new Color(0xFEF2F2)));
        table.setAutoCreateRowSorter(true);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.setBorder(new EmptyBorder(16, 0, 0, 0));
        center.add(TableStyler.wrap(table), BorderLayout.CENTER);
        center.add(buildActionBar(), BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);
    }

    private JPanel buildActionBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 12));
        bar.setOpaque(false);
        SecondaryButton edit = new SecondaryButton("\u270F  Edit Selected");
        SecondaryButton delete = new SecondaryButton("\u2715  Delete Selected", true);
        SecondaryButton exportCsv = new SecondaryButton("\u2B07  Export to CSV");
        edit.addActionListener(e -> editSelected());
        delete.addActionListener(e -> deleteSelected());
        exportCsv.addActionListener(e -> exportToCsv());

        // Role-based permission: only Supervisors may permanently delete records.
        // Storekeepers can still add and edit stock, which covers daily operations.
        if (!utils.SessionManager.isSupervisor()) {
            delete.setEnabled(false);
            delete.setToolTipText("Only Supervisors can delete materials.");
        }

        bar.add(edit);
        bar.add(delete);
        bar.add(exportCsv);
        return bar;
    }

    public void refresh() {
        doSearch(txtSearch == null ? "" : txtSearch.getText());
    }

    private void doSearch(String keyword) {
        try {
            List<Material> list = materialService.search(keyword);
            tableModel.setRowCount(0);
            for (Material m : list) {
                tableModel.addRow(new Object[]{
                        m.getId(), m.getMaterialName(), m.getCategory(), m.getQuantity(),
                        m.getReorderLevel(), m.getUnit(), m.getSupplierName(),
                        m.isLowStock() ? "LOW STOCK" : "OK"
                });
            }
        } catch (Exception ex) {
            AppDialogs.error(this, "Database Error", "Could not load materials:\n" + ex.getMessage());
        }
    }

    private void openAddDialog() {
        MaterialDialog dialog = new MaterialDialog((Frame) SwingUtilities.getWindowAncestor(this), null);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            refresh();
            Toast.show(SwingUtilities.getWindowAncestor(this), "Material saved", Theme.ACCENT);
        }
    }

    private int selectedMaterialId() {
        int row = table.getSelectedRow();
        if (row < 0) return -1;
        return (int) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
    }

    private void editSelected() {
        int id = selectedMaterialId();
        if (id < 0) {
            AppDialogs.warning(this, "No Selection", "Please select a material to edit.");
            return;
        }
        try {
            Material material = new dao.MaterialDAO().read(id);
            MaterialDialog dialog = new MaterialDialog((Frame) SwingUtilities.getWindowAncestor(this), material);
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                refresh();
                Toast.show(SwingUtilities.getWindowAncestor(this), "Material updated", Theme.ACCENT);
            }
        } catch (Exception ex) {
            AppDialogs.error(this, "Error", "Error loading material: " + ex.getMessage());
        }
    }

    private void deleteSelected() {
        int id = selectedMaterialId();
        if (id < 0) {
            AppDialogs.warning(this, "No Selection", "Please select a material to delete.");
            return;
        }
        boolean confirmed = AppDialogs.confirm(this,
                "Confirm Delete", "Delete this material? This cannot be undone.", "Delete");
        if (!confirmed) return;

        try {
            materialService.delete(id);
            refresh();
            Toast.show(SwingUtilities.getWindowAncestor(this), "Material deleted", Theme.DANGER);
        } catch (ValidationException ex) {
            AppDialogs.warning(this, "Cannot Delete", ex.getMessage());
        } catch (Exception ex) {
            AppDialogs.error(this, "Database Error", "Error deleting material: " + ex.getMessage());
        }
    }

    private void exportToCsv() {
        try {
            List<Material> list = materialService.getAll();
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File("materials_report.csv"));
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                CsvExporter.export(list, chooser.getSelectedFile().getAbsolutePath());
                Toast.show(SwingUtilities.getWindowAncestor(this), "Exported successfully", Theme.ACCENT);
            }
        } catch (Exception ex) {
            AppDialogs.error(this, "Export Failed", "Export failed: " + ex.getMessage());
        }
    }

    @Override
    public void focusSearchField() {
        if (txtSearch != null) {
            txtSearch.requestFocusInWindow();
            txtSearch.selectAll();
        }
    }
}
