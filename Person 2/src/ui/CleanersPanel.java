package ui;

import exception.ValidationException;
import model.Cleaner;
import service.CleanerService;
import ui.components.StatusBadgeRenderer;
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

/** Cleaners Management screen - full CRUD with search. */
public class CleanersPanel extends JPanel implements SearchableModule {

    private final CleanerService cleanerService = new CleanerService();
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField txtSearch;

    public CleanersPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG_LIGHT);
        setBorder(new EmptyBorder(24, 24, 24, 24));
        buildUI();
    }

    private void buildUI() {
        add(PanelHeaderFactory.build(
                "Cleaners Management",
                "Manage university cleaning staff and their departments.",
                f -> txtSearch = f,
                this::doSearch,
                "+ Add Cleaner",
                this::openAddDialog
        ), BorderLayout.NORTH);

        String[] columns = {"ID", "Employee ID", "Full Name", "Department", "Phone", "Email", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        TableStyler.style(table);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(6).setCellRenderer(new StatusBadgeRenderer());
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
            delete.setToolTipText("Only Supervisors can delete cleaners.");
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
            List<Cleaner> list = cleanerService.search(keyword);
            tableModel.setRowCount(0);
            for (Cleaner c : list) {
                tableModel.addRow(new Object[]{c.getId(), c.getEmployeeId(), c.getFullName(),
                        c.getDepartment(), c.getPhone(), c.getEmail(), c.isActive() ? "Active" : "Inactive"});
            }
        } catch (Exception ex) {
            AppDialogs.error(this, "Database Error", "Could not load cleaners:\n" + ex.getMessage());
        }
    }

    private void openAddDialog() {
        CleanerDialog dialog = new CleanerDialog((Frame) SwingUtilities.getWindowAncestor(this), null);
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
            AppDialogs.warning(this, "No Selection", "Please select a cleaner to edit.");
            return;
        }
        try {
            Cleaner cleaner = new dao.CleanerDAO().read(id);
            CleanerDialog dialog = new CleanerDialog((Frame) SwingUtilities.getWindowAncestor(this), cleaner);
            dialog.setVisible(true);
            if (dialog.isSaved()) refresh();
        } catch (Exception ex) {
            AppDialogs.error(this, "Error", "Error loading cleaner: " + ex.getMessage());
        }
    }

    private void deleteSelected() {
        int id = selectedId();
        if (id < 0) {
            AppDialogs.warning(this, "No Selection", "Please select a cleaner to delete.");
            return;
        }
        boolean confirmed = AppDialogs.confirm(this,
                "Confirm Delete", "Delete this cleaner? This cannot be undone.", "Delete");
        if (!confirmed) return;

        try {
            cleanerService.delete(id);
            refresh();
        } catch (ValidationException ex) {
            AppDialogs.warning(this, "Cannot Delete", ex.getMessage());
        } catch (Exception ex) {
            AppDialogs.error(this, "Database Error", "Error deleting cleaner: " + ex.getMessage());
        }
    }

    private void exportToCsv() {
        try {
            List<Cleaner> list = cleanerService.getAll();
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File("cleaners_report.csv"));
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
