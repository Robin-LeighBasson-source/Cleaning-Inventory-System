package ui;

import exception.ValidationException;
import model.AccountStatus;
import model.Role;
import model.User;
import service.UserAdminService;
import ui.components.RoundedButton;
import ui.components.SecondaryButton;
import ui.components.Theme;
import utils.SessionManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Supervisor-only dialog for reviewing a single account: approve a pending
 * request (choosing its role), change an active account's role, or
 * suspend/reactivate it. This is the one place in the system where role
 * access is actually granted - nobody can give themselves permissions
 * through the public registration form.
 */
public class UserReviewDialog extends JDialog {

    private final User target;
    private boolean changed = false;
    private JComboBox<Role> cmbRole;
    private JLabel lblMessage;
    private final UserAdminService adminService = new UserAdminService();

    public UserReviewDialog(Frame owner, User target) {
        super(owner, "Manage Account", true);
        this.target = target;
        setSize(420, target.isPending() ? 400 : 460);
        setLocationRelativeTo(owner);
        setResizable(false);
        buildUI();
    }

    public boolean isChanged() { return changed; }

    private void buildUI() {
        JPanel content = new JPanel();
        content.setBackground(Color.WHITE);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(26, 26, 22, 26));

        JLabel heading = new JLabel(target.getFullName());
        heading.setFont(Theme.FONT_HEADING);
        heading.setForeground(Theme.TEXT_DARK);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel meta = new JLabel(target.getUsername() + "  \u2022  " + target.getEmail());
        meta.setFont(Theme.FONT_SMALL);
        meta.setForeground(Theme.TEXT_MUTED);
        meta.setAlignmentX(Component.LEFT_ALIGNMENT);
        meta.setBorder(new EmptyBorder(2, 0, 16, 0));

        JPanel statusChip = new JPanel();
        statusChip.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        statusChip.setOpaque(false);
        statusChip.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel chip = new JLabel("  " + target.getStatus().getLabel() + "  ");
        chip.setOpaque(true);
        chip.setFont(Theme.FONT_SUBHEAD);
        Color[] colors = statusColors(target.getStatus());
        chip.setBackground(colors[0]);
        chip.setForeground(colors[1]);
        chip.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        statusChip.add(chip);
        statusChip.setBorder(new EmptyBorder(0, 0, 18, 0));

        content.add(heading);
        content.add(meta);
        content.add(statusChip);

        JLabel roleLabel = new JLabel(target.isPending() ? "Grant this account access as:" : "Role");
        roleLabel.setFont(Theme.FONT_SUBHEAD);
        roleLabel.setForeground(Theme.TEXT_DARK);
        roleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        roleLabel.setBorder(new EmptyBorder(0, 0, 4, 0));

        cmbRole = new JComboBox<>(Role.values());
        cmbRole.setSelectedItem(target.getRole() == null ? Role.STOREKEEPER : target.getRole());
        cmbRole.setAlignmentX(Component.LEFT_ALIGNMENT);
        cmbRole.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cmbRole.setFont(Theme.FONT_BODY);

        content.add(roleLabel);
        content.add(cmbRole);

        lblMessage = new JLabel(" ");
        lblMessage.setFont(Theme.FONT_SMALL);
        lblMessage.setForeground(Theme.DANGER);
        lblMessage.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblMessage.setBorder(new EmptyBorder(12, 0, 4, 0));
        content.add(lblMessage);

        content.add(Box.createVerticalGlue());

        if (target.isPending()) {
            content.add(buildPendingActions());
        } else {
            content.add(buildActiveActions());
        }

        setContentPane(content);
    }

    private JPanel buildPendingActions() {
        JPanel row = new JPanel(new GridLayout(1, 2, 10, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setBorder(new EmptyBorder(6, 0, 0, 0));

        SecondaryButton reject = new SecondaryButton("Reject Request", true);
        reject.addActionListener(e -> doReject());

        RoundedButton approve = new RoundedButton("Approve & Grant Access", Theme.ACCENT, Theme.ACCENT_HOVER, Color.WHITE);
        approve.addActionListener(e -> doApprove());

        row.add(reject);
        row.add(approve);
        return row;
    }

    private JPanel buildActiveActions() {
        JPanel wrapper = new JPanel();
        wrapper.setOpaque(false);
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundedButton saveRole = new RoundedButton("Save Role Change", Theme.ACCENT, Theme.ACCENT_HOVER, Color.WHITE);
        saveRole.setAlignmentX(Component.LEFT_ALIGNMENT);
        saveRole.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        saveRole.addActionListener(e -> doChangeRole());

        JPanel statusRow = new JPanel(new GridLayout(1, 1));
        statusRow.setOpaque(false);
        statusRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        statusRow.setBorder(new EmptyBorder(8, 0, 0, 0));

        if (target.getStatus() == AccountStatus.SUSPENDED) {
            SecondaryButton reactivate = new SecondaryButton("Reactivate Account");
            reactivate.setAlignmentX(Component.LEFT_ALIGNMENT);
            reactivate.addActionListener(e -> doReactivate());
            statusRow.add(reactivate);
        } else {
            SecondaryButton suspend = new SecondaryButton("Suspend Account", true);
            suspend.setAlignmentX(Component.LEFT_ALIGNMENT);
            suspend.addActionListener(e -> doSuspend());
            statusRow.add(suspend);
        }

        wrapper.add(saveRole);
        wrapper.add(statusRow);
        return wrapper;
    }

    private void doApprove() {
        try {
            adminService.approve(target.getId(), (Role) cmbRole.getSelectedItem());
            changed = true;
            dispose();
        } catch (Exception ex) {
            lblMessage.setText(ex.getMessage());
        }
    }

    private void doReject() {
        boolean confirmed = ui.components.AppDialogs.confirm(this, "Reject Request",
                "Reject and suspend this account request? They will not be able to log in.", "Reject");
        if (!confirmed) return;
        try {
            adminService.suspend(target.getId(), SessionManager.getCurrentUser());
            changed = true;
            dispose();
        } catch (ValidationException ex) {
            lblMessage.setText(ex.getMessage());
        } catch (Exception ex) {
            lblMessage.setText("Unexpected error: " + ex.getMessage());
        }
    }

    private void doChangeRole() {
        try {
            adminService.changeRole(target.getId(), (Role) cmbRole.getSelectedItem(), SessionManager.getCurrentUser());
            changed = true;
            dispose();
        } catch (ValidationException ex) {
            lblMessage.setText(ex.getMessage());
        } catch (Exception ex) {
            lblMessage.setText("Unexpected error: " + ex.getMessage());
        }
    }

    private void doSuspend() {
        boolean confirmed = ui.components.AppDialogs.confirm(this, "Suspend Account",
                "Suspend " + target.getFullName() + "? They will immediately lose access.", "Suspend");
        if (!confirmed) return;
        try {
            adminService.suspend(target.getId(), SessionManager.getCurrentUser());
            changed = true;
            dispose();
        } catch (ValidationException ex) {
            lblMessage.setText(ex.getMessage());
        } catch (Exception ex) {
            lblMessage.setText("Unexpected error: " + ex.getMessage());
        }
    }

    private void doReactivate() {
        try {
            adminService.reactivate(target.getId());
            changed = true;
            dispose();
        } catch (Exception ex) {
            lblMessage.setText("Unexpected error: " + ex.getMessage());
        }
    }

    private Color[] statusColors(AccountStatus status) {
        switch (status) {
            case ACTIVE: return new Color[]{Theme.SUCCESS_BG, Theme.SUCCESS};
            case SUSPENDED: return new Color[]{Theme.DANGER_BG, Theme.DANGER};
            default: return new Color[]{Theme.PENDING_BG, Theme.PENDING};
        }
    }
}
