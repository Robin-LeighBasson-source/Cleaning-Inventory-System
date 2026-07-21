package ui;

import model.Role;
import model.User;
import service.UserAdminService;
import ui.components.*;
import utils.CsvExporter;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

/**
 * Supervisor-only screen: "User Access". Lists every account in the
 * system - pending, active and suspended - in one place, and is the only
 * place role access is granted or changed. This directly implements the
 * "admin approves and assigns role access, and can see all account types"
 * requirement: nobody can self-assign a role through registration.
 */
public class UserManagementPanel extends JPanel implements SearchableModule {

    private final UserAdminService adminService = new UserAdminService();
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField txtSearch;
    private JLabel pendingBanner;

    public UserManagementPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG_LIGHT);
        setBorder(new EmptyBorder(24, 24, 24, 24));
        buildUI();
    }

    private void buildUI() {
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        top.add(PanelHeaderFactory.build(
                "User Access",
                "Review account requests and manage who can access the system.",
                f -> txtSearch = f,
                this::doSearch,
                "Refresh",
                this::refresh
        ));

        pendingBanner = new JLabel();
        pendingBanner.setOpaque(true);
        pendingBanner.setFont(Theme.FONT_SUBHEAD);
        pendingBanner.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        pendingBanner.setAlignmentX(Component.LEFT_ALIGNMENT);
        pendingBanner.setVisible(false);
        JPanel bannerWrap = new JPanel(new BorderLayout());
        bannerWrap.setOpaque(false);
        bannerWrap.setBorder(new EmptyBorder(14, 0, 0, 0));
        bannerWrap.add(pendingBanner, BorderLayout.CENTER);
        top.add(bannerWrap);

        add(top, BorderLayout.NORTH);

        String[] columns = {"ID", "Full Name", "Username", "Email", "Role", "Status", "Joined"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        TableStyler.style(table);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(5).setCellRenderer(new StatusBadgeRenderer());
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
        RoundedButton review = new RoundedButton("Manage Selected Account", Theme.ACCENT, Theme.ACCENT_HOVER, Color.WHITE);
        review.addActionListener(e -> manageSelected());
        SecondaryButton exportCsv = new SecondaryButton("\u2B07  Export to CSV");
        exportCsv.addActionListener(e -> exportToCsv());
        bar.add(review);
        bar.add(exportCsv);
        return bar;
    }

    public void refresh() {
        doSearch(txtSearch == null ? "" : txtSearch.getText());
    }

    private void doSearch(String keyword) {
        try {
            List<User> list = adminService.search(keyword);
            tableModel.setRowCount(0);
            int pending = 0;
            for (User u : list) {
                if (u.isPending()) pending++;
                tableModel.addRow(new Object[]{
                        u.getId(), u.getFullName(), u.getUsername(), u.getEmail(),
                        u.getRole() == null ? "-" : u.getRole().getLabel(),
                        u.getStatus().getLabel(), u.getCreatedAtDisplay()
                });
            }
            updateBanner(pending);
        } catch (Exception ex) {
            AppDialogs.error(this, "Database Error", "Could not load accounts:\n" + ex.getMessage());
        }
    }

    private void updateBanner(int pendingCount) {
        if (pendingCount > 0) {
            pendingBanner.setVisible(true);
            pendingBanner.setBackground(Theme.PENDING_BG);
            pendingBanner.setForeground(Theme.PENDING);
            pendingBanner.setText("\uD83D\uDD14  " + pendingCount
                    + (pendingCount == 1 ? " account is" : " accounts are")
                    + " waiting for approval - select a row below and click \"Manage Selected Account\".");
        } else {
            pendingBanner.setVisible(false);
        }
    }

    private int selectedId() {
        int row = table.getSelectedRow();
        if (row < 0) return -1;
        return (int) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
    }

    private void manageSelected() {
        int id = selectedId();
        if (id < 0) {
            AppDialogs.warning(this, "No Selection", "Please select an account to manage.");
            return;
        }
        try {
            User target = new dao.UserDAO().read(id);
            if (target == null) {
                AppDialogs.error(this, "Not Found", "That account no longer exists.");
                return;
            }
            UserReviewDialog dialog = new UserReviewDialog((Frame) SwingUtilities.getWindowAncestor(this), target);
            dialog.setVisible(true);
            if (dialog.isChanged()) {
                refresh();
                Toast.show(SwingUtilities.getWindowAncestor(this), "Account updated", Theme.ACCENT);
            }
        } catch (Exception ex) {
            AppDialogs.error(this, "Error", "Could not open account: " + ex.getMessage());
        }
    }

    private void exportToCsv() {
        try {
            List<User> list = adminService.getAll();
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File("user_accounts.csv"));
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
