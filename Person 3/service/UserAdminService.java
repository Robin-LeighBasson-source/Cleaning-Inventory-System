package service;

import dao.UserDAO;
import exception.ValidationException;
import model.AccountStatus;
import model.Role;
import model.User;

import java.sql.SQLException;
import java.util.List;

/**
 * Supervisor-only account administration: reviewing pending requests,
 * approving them with a chosen role, suspending/reactivating accounts,
 * and changing roles. Kept separate from AuthService (which only handles
 * the public login/register flow) because this is privileged, audited
 * behaviour with its own safety rules.
 */
public class UserAdminService {

    private final UserDAO userDAO = new UserDAO();

    public List<User> getAll() throws SQLException {
        return userDAO.readAll();
    }

    public List<User> search(String keyword) throws SQLException {
        return keyword == null || keyword.trim().isEmpty() ? getAll() : userDAO.search(keyword.trim());
    }

    public int getPendingCount() throws SQLException {
        return userDAO.countByStatus(AccountStatus.PENDING);
    }

    /** Approves a pending request and grants it the given role. */
    public void approve(int userId, Role role) throws SQLException, ValidationException {
        if (role == null) {
            throw new ValidationException("Please choose a role to grant this account.");
        }
        userDAO.approve(userId, role);
    }

    /** Suspends an account, blocking future logins. Cannot be used to lock out the last Supervisor. */
    public void suspend(int userId, User actingUser) throws SQLException, ValidationException {
        User target = userDAO.read(userId);
        if (target == null) {
            throw new ValidationException("Account not found.");
        }
        if (target.getId() == actingUser.getId()) {
            throw new ValidationException("You cannot suspend your own account while logged in.");
        }
        if (target.isSupervisor() && target.isActive() && userDAO.countActiveSupervisors() <= 1) {
            throw new ValidationException(
                    "This is the last active Supervisor account - suspending it would lock everyone "
                            + "out of account administration. Promote another account to Supervisor first.");
        }
        userDAO.setStatus(userId, AccountStatus.SUSPENDED);
    }

    public void reactivate(int userId) throws SQLException {
        userDAO.setStatus(userId, AccountStatus.ACTIVE);
    }

    /** Changes an already-active account's role. Guards against demoting the last Supervisor. */
    public void changeRole(int userId, Role newRole, User actingUser) throws SQLException, ValidationException {
        User target = userDAO.read(userId);
        if (target == null) {
            throw new ValidationException("Account not found.");
        }
        boolean demotingSelf = target.getId() == actingUser.getId() && newRole != Role.SUPERVISOR;
        boolean lastSupervisor = target.isSupervisor() && newRole != Role.SUPERVISOR
                && userDAO.countActiveSupervisors() <= 1;

        if (demotingSelf) {
            throw new ValidationException("You cannot remove your own Supervisor access while logged in.");
        }
        if (lastSupervisor) {
            throw new ValidationException(
                    "This is the last active Supervisor account - changing its role would leave nobody "
                            + "able to manage staff access. Promote another account first.");
        }
        userDAO.changeRole(userId, newRole);
    }
}
