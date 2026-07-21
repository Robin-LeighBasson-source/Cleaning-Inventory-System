package ui;

import dao.IssuanceDAO;
import dao.MaterialDAO;
import model.Material;
import model.StockIssuance;
import service.InventoryService;
import ui.components.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Landing screen showing key inventory metrics, trends and recent activity at a glance. */
public class DashboardPanel extends JPanel {

    private final MainFrame mainFrame;
    private final InventoryService inventoryService = new InventoryService();
    private final MaterialDAO materialDAO = new MaterialDAO();
    private final IssuanceDAO issuanceDAO = new IssuanceDAO();

    private StatCard cardMaterials, cardLowStock, cardCleaners, cardStockValue;
    private DefaultTableModel lowStockModel;
    private DefaultTableModel recentModel;
    private DonutChartPanel categoryChart;
    private JPanel legendHolder;
    private BarChartPanel trendChart;
    private JLabel greetingLabel;
    private JPanel pendingBanner;

    public DashboardPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(Theme.BG_LIGHT);
        buildUI();
    }

    private void buildUI() {
        JPanel scrollContent = new JPanel();
        scrollContent.setOpaque(false);
        scrollContent.setLayout(new BoxLayout(scrollContent, BoxLayout.Y_AXIS));
        scrollContent.setBorder(new EmptyBorder(24, 24, 24, 24));

        scrollContent.add(buildHeader());
        scrollContent.add(Box.createVerticalStrut(14));
        pendingBanner = buildPendingBanner();
        scrollContent.add(pendingBanner);
        scrollContent.add(Box.createVerticalStrut(18));
        scrollContent.add(buildStatCards());
        scrollContent.add(Box.createVerticalStrut(18));
        scrollContent.add(buildChartsRow());
        scrollContent.add(Box.createVerticalStrut(18));
        scrollContent.add(buildTablesRow());

        JScrollPane scrollPane = new JScrollPane(scrollContent);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getViewport().setBackground(Theme.BG_LIGHT);
        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel buildPendingBanner() {
        JPanel banner = new JPanel(new BorderLayout(12, 0));
        banner.setBackground(Theme.PENDING_BG);
        banner.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        banner.setAlignmentX(Component.LEFT_ALIGNMENT);
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        banner.setVisible(false);

        JLabel text = new JLabel();
        text.setFont(Theme.FONT_SUBHEAD);
        text.setForeground(Theme.PENDING);
        banner.add(text, BorderLayout.CENTER);
        banner.putClientProperty("textLabel", text);

        SecondaryButton reviewBtn = new SecondaryButton("Review Now");
        reviewBtn.addActionListener(e -> mainFrame.showCard("useraccess"));
        banner.add(reviewBtn, BorderLayout.EAST);

        return banner;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        greetingLabel = new JLabel(greetingText());
        greetingLabel.setFont(Theme.FONT_TITLE);
        greetingLabel.setForeground(Theme.TEXT_DARK);

        JLabel dateLabel = new JLabel(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy")));
        dateLabel.setFont(Theme.FONT_BODY);
        dateLabel.setForeground(Theme.TEXT_MUTED);

        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        greetingLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        dateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleBlock.add(greetingLabel);
        titleBlock.add(dateLabel);

        header.add(titleBlock, BorderLayout.WEST);
        return header;
    }

    private String greetingText() {
        int hour = java.time.LocalTime.now().getHour();
        String salutation = hour < 12 ? "Good morning" : hour < 17 ? "Good afternoon" : "Good evening";
        String name = utils.SessionManager.isLoggedIn()
                ? utils.SessionManager.getCurrentUser().getFullName().split(" ")[0] : "there";
        return salutation + ", " + name + " \uD83D\uDC4B";
    }

    private JPanel buildStatCards() {
        JPanel cards = new JPanel(new GridLayout(1, 4, 18, 0));
        cards.setOpaque(false);
        cards.setAlignmentX(Component.LEFT_ALIGNMENT);
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        cardMaterials = new StatCard("Total Materials", "0", Theme.ACCENT, "\uD83E\uDDF4");
        cardLowStock = new StatCard("Low Stock Items", "0", Theme.DANGER, "\u26A0\uFE0F");
        cardCleaners = new StatCard("Total Cleaners", "0", Theme.INFO, "\uD83E\uDD1D");
        cardStockValue = new StatCard("Stock Value", "R0", new Color(0x8B5CF6), "\uD83D\uDCB0");
        cards.add(cardMaterials);
        cards.add(cardLowStock);
        cards.add(cardCleaners);
        cards.add(cardStockValue);
        return cards;
    }

    private JPanel buildChartsRow() {
        JPanel row = new JPanel(new GridLayout(1, 2, 18, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 230));
        row.add(buildCategoryChartCard());
        row.add(buildTrendChartCard());
        return row;
    }

    private JPanel buildCategoryChartCard() {
        JPanel panel = card();
        JLabel title = new JLabel("\uD83E\uDDEE  Stock by Category");
        title.setFont(Theme.FONT_HEADING);
        panel.add(title, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(14, 0));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(10, 0, 0, 0));

        categoryChart = new DonutChartPanel();
        legendHolder = new JPanel(new BorderLayout());
        legendHolder.setOpaque(false);

        body.add(categoryChart, BorderLayout.WEST);
        body.add(legendHolder, BorderLayout.CENTER);
        panel.add(body, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildTrendChartCard() {
        JPanel panel = card();
        JLabel title = new JLabel("\uD83D\uDCC8  Issuance Trend (Last 7 Days)");
        title.setFont(Theme.FONT_HEADING);
        panel.add(title, BorderLayout.NORTH);

        trendChart = new BarChartPanel(Theme.ACCENT, Theme.PRIMARY_LIGHT);
        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(10, 0, 0, 0));
        body.add(trendChart, BorderLayout.CENTER);
        panel.add(body, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildTablesRow() {
        JPanel row = new JPanel(new GridLayout(1, 2, 18, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setPreferredSize(new Dimension(10, 260));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));
        row.add(buildLowStockPanel());
        row.add(buildRecentPanel());
        return row;
    }

    private JPanel card() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1, true), new EmptyBorder(16, 16, 16, 16)));
        return panel;
    }

    private JPanel buildLowStockPanel() {
        JPanel panel = card();
        JLabel title = new JLabel("\u26A0\uFE0F  Materials Needing Reorder");
        title.setFont(Theme.FONT_HEADING);
        panel.add(title, BorderLayout.NORTH);

        lowStockModel = new DefaultTableModel(new Object[]{"Material", "Qty", "Reorder Level"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(lowStockModel);
        TableStyler.style(table);
        JScrollPane sp = TableStyler.wrap(table);
        sp.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        panel.add(sp, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildRecentPanel() {
        JPanel panel = card();
        JLabel title = new JLabel("\uD83D\uDD52  Recent Stock Issuances");
        title.setFont(Theme.FONT_HEADING);
        panel.add(title, BorderLayout.NORTH);

        recentModel = new DefaultTableModel(new Object[]{"Material", "Cleaner", "Qty", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(recentModel);
        TableStyler.style(table);
        table.getColumnModel().getColumn(3).setCellRenderer(new StatusBadgeRenderer());
        JScrollPane sp = TableStyler.wrap(table);
        sp.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        panel.add(sp, BorderLayout.CENTER);
        return panel;
    }

    public void refresh() {
        greetingLabel.setText(greetingText());
        refreshPendingBanner();
        try {
            InventoryService.DashboardStats stats = inventoryService.getDashboardStats();
            cardMaterials.setValue(String.valueOf(stats.getTotalMaterials()));
            cardLowStock.setValue(String.valueOf(stats.getLowStockItems()));
            cardCleaners.setValue(String.valueOf(stats.getTotalCleaners()));

            java.math.BigDecimal totalValue = java.math.BigDecimal.ZERO;
            for (Material m : materialDAO.readAll()) totalValue = totalValue.add(m.getStockValue());
            cardStockValue.setValue("R" + totalValue.setScale(0, java.math.RoundingMode.HALF_UP));

            lowStockModel.setRowCount(0);
            List<Material> low = stats.getLowStockMaterials();
            for (Material m : low) {
                lowStockModel.addRow(new Object[]{m.getMaterialName(), m.getQuantity(), m.getReorderLevel()});
            }
            if (low.isEmpty()) {
                lowStockModel.addRow(new Object[]{"All materials are well stocked \u2705", "", ""});
            }

            recentModel.setRowCount(0);
            List<StockIssuance> recent = stats.getRecentIssuances();
            for (StockIssuance i : recent) {
                recentModel.addRow(new Object[]{i.getMaterialName(), i.getCleanerName(), i.getQuantityIssued(), i.getStatus()});
            }
            if (recent.isEmpty()) {
                recentModel.addRow(new Object[]{"No issuances recorded yet", "", "", ""});
            }

            // Category donut chart + matching legend
            Map<String, Integer> categoryTotals = new LinkedHashMap<>();
            for (Object[] row : materialDAO.getCategorySummary()) {
                categoryTotals.put((String) row[0], (Integer) row[1]);
            }
            categoryChart.setData(categoryTotals);
            legendHolder.removeAll();
            legendHolder.add(categoryChart.buildLegend(), BorderLayout.CENTER);
            legendHolder.revalidate();
            legendHolder.repaint();

            // 7-day issuance trend bar chart
            Map<String, Integer> trendData = new LinkedHashMap<>();
            DateTimeFormatter dayFmt = DateTimeFormatter.ofPattern("EEE");
            for (Map.Entry<LocalDate, Integer> entry : issuanceDAO.getDailyIssuanceTotals(7).entrySet()) {
                trendData.put(entry.getKey().format(dayFmt), entry.getValue());
            }
            trendChart.setData(trendData);

        } catch (Exception ex) {
            AppDialogs.error(this, "Database Error", "Could not load dashboard data:\n" + ex.getMessage());
        }
    }

    private void refreshPendingBanner() {
        if (!utils.SessionManager.isSupervisor()) {
            pendingBanner.setVisible(false);
            return;
        }
        try {
            int pending = new service.UserAdminService().getPendingCount();
            JLabel text = (JLabel) pendingBanner.getClientProperty("textLabel");
            if (pending > 0) {
                text.setText("\uD83D\uDD14  " + pending + (pending == 1 ? " account is" : " accounts are")
                        + " waiting for your approval.");
                pendingBanner.setVisible(true);
            } else {
                pendingBanner.setVisible(false);
            }
        } catch (Exception ignored) {
            pendingBanner.setVisible(false);
        }
    }
}
