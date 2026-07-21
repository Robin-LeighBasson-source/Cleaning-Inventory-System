package ui;

import dao.IssuanceDAO;
import exception.ValidationException;
import model.StockIssuance;
import service.InventoryService;
import ui.components.AppDialogs;
import ui.components.RoundedButton;
import ui.components.Toast;
import ui.components.StatusBadgeRenderer;
import ui.components.TableStyler;
import ui.components.SecondaryButton;
import ui.components.Theme;
import utils.CsvExporter;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

/** Stock Issuance Management screen - issue stock, view history, process returns. */
public class IssuancePanel extends JPanel implements SearchableModule {

    private final IssuanceDAO issuanceDAO = new IssuanceDAO();
    private final InventoryService inventoryService = new InventoryService();
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField txtSearch;

    public IssuancePanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG_LIGHT);
        setBorder(new EmptyBorder(24, 24, 24, 24));
        buildUI();
    }

    private void buildUI() {
        add(PanelHeaderFactory.build(
                "Stock Issuance",
                "Issue materials to cleaners and manage the issuance history.",
                f -> txtSearch = f,
                this::doSearch,
                "+ Issue Stock",
                this::openIssueDialog
        ), BorderLayout.NORTH);

        String[] columns = {"ID", "Material", "Cleaner", "Qty", "Date", "Purpose", "Issued By", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        TableStyler.style(table);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(7).setCellRenderer(new StatusBadgeRenderer());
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
        RoundedButton returnBtn = new RoundedButton("Mark as Returned", Theme.INFO, new Color(0x0369A1), Color.WHITE);
        returnBtn.addActionListener(e -> returnSelected());
        SecondaryButton exportCsv = new SecondaryButton("⬇  Export to CSV");
        exportCsv.addActionListener(e -> exportToCsv());
        bar.add(returnBtn);
        bar.add(exportCsv);
        return bar;
    }

    public void refresh() {
        doSearch(txtSearch == null ? "" : txtSearch.getText());
    }

    private void doSearch(String keyword) {
        try {
            List<StockIssuance> list = (keyword == null || keyword.trim().isEmpty())
                    ? issuanceDAO.readAll() : issuanceDAO.search(keyword.trim());
            tableModel.setRowCount(0);
            for (StockIssuance i : list) {
                tableModel.addRow(new Object[]{
                        i.getId(), i.getMaterialName(), i.getCleanerName(), i.getQuantityIssued(),
                        i.getIssuanceDate() == null ? "" : i.getIssuanceDate().toLocalDate(),
                        i.getPurpose(), i.getIssuedByUsername(), i.getStatus()
                });
            }
        } catch (Exception ex) {
            AppDialogs.error(this, "Database Error", "Could not load issuance history:\n" + ex.getMessage());
        }
    }

    private void openIssueDialog() {
        IssueStockDialog dialog = new IssueStockDialog((Frame) SwingUtilities.getWindowAncestor(this));
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            refresh();
            Toast.show(SwingUtilities.getWindowAncestor(this), "Stock issued successfully", Theme.ACCENT);
        }
    }

    private int selectedId() {
        int row = table.getSelectedRow();
        if (row < 0) return -1;
        return (int) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
    }

    private void returnSelected() {
        int id = selectedId();
        if (id < 0) {
            AppDialogs.warning(this, "No Selection", "Please select an issuance record.");
            return;
        }
        boolean confirmed = AppDialogs.confirm(this, "Confirm Return",
                "Mark this issuance as returned? The quantity will be added back to stock.", "Mark as Returned");
        if (!confirmed) return;

        try {
            inventoryService.returnMaterial(id);
            refresh();
            Toast.show(SwingUtilities.getWindowAncestor(this), "Marked as returned", Theme.INFO);
        } catch (ValidationException ex) {
            AppDialogs.warning(this, "Cannot Return", ex.getMessage());
        } catch (Exception ex) {
            AppDialogs.error(this, "Database Error", "Error processing return: " + ex.getMessage());
        }
    }

    private void exportToCsv() {
        try {
            List<StockIssuance> list = issuanceDAO.readAll();
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File("issuance_history.csv"));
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
