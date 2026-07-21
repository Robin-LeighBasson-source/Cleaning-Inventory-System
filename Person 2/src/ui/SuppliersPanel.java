package ui;

import exception.ValidationException;
import model.Supplier;
import service.SupplierService;
import ui.components.AppDialogs;
import ui.components.TableStyler;
import ui.components.Toast;
import ui.components.SecondaryButton;
import ui.components.Theme;
import utils.CsvExporter;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

/** Suppliers Management screen - full CRUD with search. */
public class SuppliersPanel extends JPanel implements SearchableModule {

    private final SupplierService supplierService = new SupplierService();
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField txtSearch;

    public SuppliersPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG_LIGHT);
        setBorder(new EmptyBorder(24, 24, 24, 24));
        buildUI();
    }

    private void buildUI() {
        add(PanelHeaderFactory.build(
                "Suppliers Management",
                "Maintain supplier contact details used across materials.",
                f -> txtSearch = f,
                this::doSearch,
                "+ Add Supplier",
                this::openAddDialog
        ), BorderLayout.NORTH);

        String[] columns = {"ID", "Supplier Name", "Contact Person", "Phone", "Email", "Address"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        TableStyler.style(table);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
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
        SecondaryButton edit = new SecondaryButton("✏  Edit Selected");
        SecondaryButton delete = new SecondaryButton("✕  Delete Selected", true);
        SecondaryButton exportCsv = new SecondaryButton("⬇  Export to CSV");
        edit.addActionListener(e -> editSelected());
        delete.addActionListener(e -> deleteSelected());
        exportCsv.addActionListener(e -> exportToCsv());

        // Role-based permission: only Supervisors may permanently delete records.
        if (!utils.SessionManager.isSupervisor()) {
            delete.setEnabled(false);
            delete.setToolTipText("Only Supervisors can delete suppliers.");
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
            List<Supplier> list = supplierService.search(keyword);
            tableModel.setRowCount(0);
            for (Supplier s : list) {
                tableModel.addRow(new Object[]{s.getId(), s.getSupplierName(), s.getContactPerson(),
                        s.getPhone(), s.getEmail(), s.getAddress()});
            }
        } catch (Exception ex) {
            AppDialogs.error(this, "Database Error", "Could not load suppliers:\n" + ex.getMessage());
        }
    }

    private void openAddDialog() {
        SupplierDialog dialog = new SupplierDialog((Frame) SwingUtilities.getWindowAncestor(this), null);
        dialog.setVisible(true);
        if (dialog.isSaved()) refresh();
    }

    private int selectedId() {
        int row = table.getSelectedRow();
        if (row < 0) return -1;
        return (int) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
    }

    private void editSelected() {
        int id = selectedId();
        if (id < 0) {
            AppDialogs.warning(this, "No Selection", "Please select a supplier to edit.");
            return;
        }
        try {
            Supplier supplier = new dao.SupplierDAO().read(id);
            SupplierDialog dialog = new SupplierDialog((Frame) SwingUtilities.getWindowAncestor(this), supplier);
            dialog.setVisible(true);
            if (dialog.isSaved()) refresh();
        } catch (Exception ex) {
            AppDialogs.error(this, "Error", "Error loading supplier: " + ex.getMessage());
        }
    }

    private void deleteSelected() {
        int id = selectedId();
        if (id < 0) {
            AppDialogs.warning(this, "No Selection", "Please select a supplier to delete.");
            return;
        }
        boolean confirmed = AppDialogs.confirm(this,
                "Confirm Delete", "Delete this supplier? This cannot be undone.", "Delete");
        if (!confirmed) return;

        try {
            supplierService.delete(id);
            refresh();
        } catch (ValidationException ex) {
            AppDialogs.warning(this, "Cannot Delete", ex.getMessage());
        } catch (Exception ex) {
            AppDialogs.error(this, "Database Error", "Error deleting supplier: " + ex.getMessage());
        }
    }

    private void exportToCsv() {
        try {
            List<Supplier> list = supplierService.getAll();
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File("suppliers_report.csv"));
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
