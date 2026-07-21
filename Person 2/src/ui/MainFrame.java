package ui;

import model.User;
import ui.components.RoundedButton;
import ui.components.Theme;
import utils.SessionManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The main application shell shown after login. Uses a fixed sidebar for
 * navigation and a CardLayout content area so every module (Dashboard,
 * Materials, Suppliers, Cleaners, Issuance, Reports, User Access) shares
 * one consistent window, header and look instead of popping up separate
 * frames.
 */
public class MainFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private String activeCard = "dashboard";

    private DashboardPanel dashboardPanel;
    private MaterialsPanel materialsPanel;
    private SuppliersPanel suppliersPanel;
    private CleanersPanel cleanersPanel;
    private IssuancePanel issuancePanel;
    private ReportsPanel reportsPanel;
    private UserManagementPanel userManagementPanel;

    private JLabel pendingBadge;

    public MainFrame() {
        User user = SessionManager.getCurrentUser();
        setTitle("CampusClean - University Cleaning Inventory & Issuance System - " + user.getFullName());
        setSize(1240, 780);
        setMinimumSize(new Dimension(1040, 640));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setIconImage(ui.components.AppLogo.getImage(64));
        setLayout(new BorderLayout());

        add(buildSidebar(), BorderLayout.WEST);
        add(buildTopBar(), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);

        showCard("dashboard");
        checkLowStockAlert();
        refreshPendingBadge();
        registerShortcuts();
    }

    /**
     * F5 refreshes whichever module is currently open, and Ctrl+F jumps
     * focus to that module's search box - small touches that make the
     * app feel responsive to power users instead of purely mouse-driven.
     */
    private void registerShortcuts() {
        JRootPane root = getRootPane();
        InputMap inputMap = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = root.getActionMap();

        inputMap.put(KeyStroke.getKeyStroke("F5"), "refreshActive");
        actionMap.put("refreshActive", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                refreshActivePanel(activeCard);
                refreshPendingBadge();
                ui.components.Toast.show(MainFrame.this, "Refreshed", Theme.ACCENT);
            }
        });

        inputMap.put(KeyStroke.getKeyStroke("control F"), "focusSearch");
        actionMap.put("focusSearch", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                Component active = getCardFor(activeCard);
                if (active instanceof SearchableModule) {
                    ((SearchableModule) active).focusSearchField();
                }
            }
        });
    }

    private Component getCardFor(String key) {
        switch (key) {
            case "materials": return materialsPanel;
            case "suppliers": return suppliersPanel;
            case "cleaners": return cleanersPanel;
            case "issuance": return issuancePanel;
            case "useraccess": return userManagementPanel;
            default: return null;
        }
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(Theme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(228, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(20, 0, 20, 0));

        JPanel brandRow = new JPanel();
        brandRow.setOpaque(false);
        brandRow.setLayout(new BoxLayout(brandRow, BoxLayout.X_AXIS));
        brandRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        brandRow.setBorder(new EmptyBorder(0, 16, 26, 0));
        brandRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        ui.components.AppLogo.Badge brandIcon = new ui.components.AppLogo.Badge(32);
        JLabel brand = new JLabel("  CampusClean");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 17));
        brand.setForeground(Color.WHITE);

        brandRow.add(brandIcon);
        brandRow.add(brand);
        sidebar.add(brandRow);

        JLabel sectionLabel = sectionLabel("MODULES");
        sidebar.add(sectionLabel);

        addNavButton(sidebar, "dashboard", "\uD83C\uDFE0  Dashboard", true);
        navButtons.get("dashboard").setToolTipText("Overview, charts and recent activity");
        addNavButton(sidebar, "materials", "\uD83E\uDDF4  Materials", true);
        navButtons.get("materials").setToolTipText("Manage cleaning stock and reorder levels");
        addNavButton(sidebar, "suppliers", "\uD83D\uDE9A  Suppliers", true);
        navButtons.get("suppliers").setToolTipText("Manage supplier contact details");
        addNavButton(sidebar, "cleaners", "\uD83E\uDDD1\u200D\uD83D\uDD27  Cleaners", true);
        navButtons.get("cleaners").setToolTipText("Manage university cleaning staff");
        addNavButton(sidebar, "issuance", "\uD83D\uDCE6  Stock Issuance", true);
        navButtons.get("issuance").setToolTipText("Issue stock to cleaners and process returns");
        addNavButton(sidebar, "reports", "\uD83D\uDCCA  Reports", true);
        navButtons.get("reports").setToolTipText("Inventory, low-stock, history and usage reports");

        boolean isSupervisor = SessionManager.isSupervisor();
        if (isSupervisor) {
            sidebar.add(sectionLabel("ADMINISTRATION"));
            addNavButtonWithBadge(sidebar, "useraccess", "\uD83D\uDD10  User Access");
            navButtons.get("useraccess").setToolTipText("Approve requests and manage staff roles");
        }

        sidebar.add(Box.createVerticalGlue());

        JButton logout = new JButton("\u21A9  Logout");
        logout.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);
        logout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        logout.setForeground(new Color(0xFCA5A5));
        logout.setBackground(Theme.SIDEBAR_BG);
        logout.setOpaque(true);
        logout.setBorder(new EmptyBorder(10, 20, 10, 12));
        logout.setContentAreaFilled(true);
        logout.setFocusPainted(false);
        logout.setBorderPainted(false);
        logout.setFont(Theme.FONT_SUBHEAD);
        logout.setHorizontalAlignment(SwingConstants.LEFT);
        logout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logout.addActionListener(e -> doLogout());
        sidebar.add(logout);

        return sidebar;
    }

    private JLabel sectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 10));
        label.setForeground(Theme.SIDEBAR_TEXT_DIM);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(new EmptyBorder(10, 20, 8, 0));
        return label;
    }

    private void addNavButton(JPanel sidebar, String key, String label, boolean visible) {
        JButton btn = buildNavButtonBase(key, label);
        btn.setVisible(visible);
        navButtons.put(key, btn);
        sidebar.add(btn);
    }

    /** Nav button with a small pending-count pill on the right - used for User Access. */
    private void addNavButtonWithBadge(JPanel sidebar, String key, String label) {
        JButton btn = buildNavButtonBase(key, label);

        pendingBadge = new JLabel("0");
        pendingBadge.setFont(new Font("Segoe UI", Font.BOLD, 10));
        pendingBadge.setForeground(Color.WHITE);
        pendingBadge.setOpaque(true);
        pendingBadge.setBackground(Theme.PENDING);
        pendingBadge.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        pendingBadge.setVisible(false);

        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        row.add(btn, BorderLayout.CENTER);

        JPanel badgeWrap = new JPanel(new GridBagLayout());
        badgeWrap.setOpaque(false);
        badgeWrap.add(pendingBadge);
        row.add(badgeWrap, BorderLayout.EAST);

        navButtons.put(key, btn);
        sidebar.add(row);
    }

    private JButton buildNavButtonBase(String key, String label) {
        JButton btn = new JButton(label);
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setForeground(Theme.SIDEBAR_TEXT);
        btn.setBackground(Theme.SIDEBAR_BG);
        btn.setOpaque(true);
        btn.setBorder(new EmptyBorder(10, 20, 10, 12));
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setFont(Theme.FONT_BODY);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> showCard(key));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                if (!key.equals(activeCard)) btn.setBackground(Theme.SIDEBAR_HOVER);
            }
            @Override public void mouseExited(MouseEvent e) {
                if (!key.equals(activeCard)) btn.setBackground(Theme.SIDEBAR_BG);
            }
        });
        return btn;
    }

    private JPanel buildTopBar() {
        User user = SessionManager.getCurrentUser();
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                new EmptyBorder(14, 24, 14, 24)));

        JLabel welcome = new JLabel("Welcome back, " + user.getFullName().split(" ")[0] + "!");
        welcome.setFont(Theme.FONT_HEADING);
        welcome.setForeground(Theme.TEXT_DARK);

        JLabel roleBadge = new JLabel("  " + user.getRole().getLabel() + "  ");
        roleBadge.setOpaque(true);
        roleBadge.setBackground(user.isSupervisor() ? Theme.INFO_BG : Theme.SUCCESS_BG);
        roleBadge.setForeground(user.isSupervisor() ? Theme.INFO : Theme.SUCCESS);
        roleBadge.setFont(Theme.FONT_SUBHEAD);
        roleBadge.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        right.add(roleBadge);

        JButton aboutBtn = new JButton("\u2139  About");
        aboutBtn.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        aboutBtn.setFont(Theme.FONT_SMALL);
        aboutBtn.setForeground(Theme.TEXT_MUTED);
        aboutBtn.setContentAreaFilled(false);
        aboutBtn.setBorderPainted(false);
        aboutBtn.setFocusPainted(false);
        aboutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        aboutBtn.addActionListener(e -> new AboutDialog(this).setVisible(true));
        right.add(aboutBtn);

        top.add(welcome, BorderLayout.WEST);
        top.add(right, BorderLayout.EAST);
        return top;
    }

    private JPanel buildContent() {
        contentPanel.setBackground(Theme.BG_LIGHT);

        dashboardPanel = new DashboardPanel(this);
        materialsPanel = new MaterialsPanel();
        suppliersPanel = new SuppliersPanel();
        cleanersPanel = new CleanersPanel();
        issuancePanel = new IssuancePanel();
        reportsPanel = new ReportsPanel();

        contentPanel.add(dashboardPanel, "dashboard");
        contentPanel.add(materialsPanel, "materials");
        contentPanel.add(suppliersPanel, "suppliers");
        contentPanel.add(cleanersPanel, "cleaners");
        contentPanel.add(issuancePanel, "issuance");
        contentPanel.add(reportsPanel, "reports");

        if (SessionManager.isSupervisor()) {
            userManagementPanel = new UserManagementPanel();
            contentPanel.add(userManagementPanel, "useraccess");
        }

        return contentPanel;
    }

    public void showCard(String key) {
        activeCard = key;
        cardLayout.show(contentPanel, key);
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(key);
            entry.getValue().setBackground(active ? Theme.SIDEBAR_ACTIVE : Theme.SIDEBAR_BG);
            entry.getValue().setForeground(active ? Theme.SIDEBAR_ON_ACTIVE : Theme.SIDEBAR_TEXT);
        }
        refreshActivePanel(key);
        if ("useraccess".equals(key)) refreshPendingBadge();
    }

    private void refreshActivePanel(String key) {
        switch (key) {
            case "dashboard": dashboardPanel.refresh(); break;
            case "materials": materialsPanel.refresh(); break;
            case "suppliers": suppliersPanel.refresh(); break;
            case "cleaners": cleanersPanel.refresh(); break;
            case "issuance": issuancePanel.refresh(); break;
            case "reports": reportsPanel.refresh(); break;
            case "useraccess": if (userManagementPanel != null) userManagementPanel.refresh(); break;
        }
    }

    private void refreshPendingBadge() {
        if (pendingBadge == null || !SessionManager.isSupervisor()) return;
        try {
            int pending = new service.UserAdminService().getPendingCount();
            pendingBadge.setText(String.valueOf(pending));
            pendingBadge.setVisible(pending > 0);
        } catch (Exception ignored) {
            pendingBadge.setVisible(false);
        }
    }

    private void checkLowStockAlert() {
        try {
            int lowStock = new service.MaterialService().getLowStock().size();
            if (lowStock > 0) {
                SwingUtilities.invokeLater(() -> ui.components.AppDialogs.warning(this, "Low Stock Alert",
                        lowStock + " material(s) are at or below their reorder level.\n"
                                + "Check the Dashboard or Materials screen for details."));
            }
        } catch (Exception ignored) {
            // Non-critical - dashboard will still show the same info once loaded.
        }
    }

    private void doLogout() {
        boolean confirmed = ui.components.AppDialogs.confirm(this, "Confirm Logout",
                "Are you sure you want to log out?", "Log Out");
        if (confirmed) {
            SessionManager.logout();
            new LoginFrame().setVisible(true);
            dispose();
        }
    }
}
