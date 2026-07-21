package ui;

import dao.IssuanceDAO;
import model.Material;
import model.StockIssuance;
import service.MaterialService;
import ui.components.AppDialogs;
import ui.components.StatusBadgeRenderer;
import ui.components.Toast;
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

/**
 * Reports screen with four tabs, covering all required reports:
 * Inventory, Low-Stock, Issuance History and Material Usage.
 * Every tab can be exported to CSV for record-keeping.
 */
public class ReportsPanel extends JPanel {

    private final MaterialService materialService = new MaterialService();
    private final IssuanceDAO issuanceDAO = new IssuanceDAO();

    private DefaultTableModel inventoryModel, lowStockModel, historyModel, usageModel;

    public ReportsPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG_LIGHT);
        setBorder(new EmptyBorder(24, 24, 24, 24));
        buildUI();
    }

    private void buildUI() {
        JLabel title = new JLabel("Reports");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_DARK);
        JLabel sub = new JLabel("Inventory, low-stock, issuance history and usage insights.");
        sub.setFont(Theme.FONT_BODY);
        sub.setForeground(Theme.TEXT_MUTED);

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(title);
        header.add(sub);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));
        add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Theme.FONT_SUBHEAD);
        tabs.setBackground(Color.WHITE);

        tabs.addTab("\uD83D\uDCE6 Inventory Report", buildInventoryTab());
        tabs.addTab("\u26A0\uFE0F Low-Stock Report", buildLowStockTab());
        tabs.addTab("\uD83D\uDCCB Issuance History", buildHistoryTab());
        tabs.addTab("\uD83D\uDCC8 Material Usage", buildUsageTab());

        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildInventoryTab() {
        inventoryModel = new DefaultTableModel(
                new Object[]{"ID", "Material", "Category", "Qty", "Unit", "Unit Cost (R)", "Stock Value (R)", "Supplier", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(inventoryModel);
        TableStyler.style(table);
        table.getColumnModel().getColumn(8).setCellRenderer(new StatusBadgeRenderer());
        return wrapWithExport(table, () -> exportInventory());
    }

    private JPanel buildLowStockTab() {
        lowStockModel = new DefaultTableModel(
                new Object[]{"ID", "Material", "Qty", "Reorder Level", "Unit", "Supplier"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(lowStockModel);
        TableStyler.style(table);
        return wrapWithExport(table, () -> exportLowStock());
    }

    private JPanel buildHistoryTab() {
        historyModel = new DefaultTableModel(
                new Object[]{"ID", "Material", "Cleaner", "Qty", "Date", "Purpose", "Issued By", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(historyModel);
        TableStyler.style(table);
        table.getColumnModel().getColumn(7).setCellRenderer(new StatusBadgeRenderer());
        return wrapWithExport(table, () -> exportHistory());
    }

    private JPanel buildUsageTab() {
        usageModel = new DefaultTableModel(new Object[]{"Material", "Times Issued", "Total Quantity Issued"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(usageModel);
        TableStyler.style(table);
        return wrapWithExport(table, null);
    }

    private JPanel wrapWithExport(JTable table, Runnable exportAction) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(14, 0, 0, 0));
        panel.add(TableStyler.wrap(table), BorderLayout.CENTER);

        if (exportAction != null) {
            JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 10));
            bar.setOpaque(false);
            SecondaryButton exportBtn = new SecondaryButton("⬇  Export to CSV");
            exportBtn.addActionListener(e -> exportAction.run());
            bar.add(exportBtn);
            panel.add(bar, BorderLayout.SOUTH);
        }
        return panel;
    }

    public void refresh() {
        try {
            List<Material> allMaterials = materialService.getAll();
            inventoryModel.setRowCount(0);
            for (Material m : allMaterials) {
                inventoryModel.addRow(new Object[]{
                        m.getId(), m.getMaterialName(), m.getCategory(), m.getQuantity(), m.getUnit(),
                        m.getUnitCost().toPlainString(), m.getStockValue().toPlainString(),
                        m.getSupplierName(), m.isLowStock() ? "LOW STOCK" : "OK"
                });
            }

            List<Material> low = materialService.getLowStock();
            lowStockModel.setRowCount(0);
            for (Material m : low) {
                lowStockModel.addRow(new Object[]{m.getId(), m.getMaterialName(), m.getQuantity(),
                        m.getReorderLevel(), m.getUnit(), m.getSupplierName()});
            }

            List<StockIssuance> history = issuanceDAO.readAll();
            historyModel.setRowCount(0);
            for (StockIssuance i : history) {
                historyModel.addRow(new Object[]{i.getId(), i.getMaterialName(), i.getCleanerName(),
                        i.getQuantityIssued(), i.getIssuanceDate() == null ? "" : i.getIssuanceDate().toLocalDate(),
                        i.getPurpose(), i.getIssuedByUsername(), i.getStatus()});
            }

            List<Object[]> usage = issuanceDAO.getMaterialUsageSummary();
            usageModel.setRowCount(0);
            for (Object[] row : usage) usageModel.addRow(row);

        } catch (Exception ex) {
            AppDialogs.error(this, "Database Error", "Could not load reports:\n" + ex.getMessage());
        }
    }

    private void exportInventory() {
        exportCsv(() -> {
            try { return materialService.getAll(); } catch (Exception e) { throw new RuntimeException(e); }
        }, "inventory_report.csv");
    }

    private void exportLowStock() {
        exportCsv(() -> {
            try { return materialService.getLowStock(); } catch (Exception e) { throw new RuntimeException(e); }
        }, "low_stock_report.csv");
    }

    private void exportHistory() {
        exportCsv(() -> {
            try { return issuanceDAO.readAll(); } catch (Exception e) { throw new RuntimeException(e); }
        }, "issuance_history_report.csv");
    }

    private <T extends model.Exportable> void exportCsv(java.util.function.Supplier<List<T>> supplier, String defaultName) {
        try {
            List<T> list = supplier.get();
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File(defaultName));
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                CsvExporter.export(list, chooser.getSelectedFile().getAbsolutePath());
                Toast.show(SwingUtilities.getWindowAncestor(this), "Exported successfully", Theme.ACCENT);
            }
        } catch (Exception ex) {
            AppDialogs.error(this, "Export Failed", "Export failed: " + ex.getMessage());
        }
    }
}
