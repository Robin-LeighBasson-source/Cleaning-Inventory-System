package service;

import dao.UserDAO;
import exception.AuthenticationException;
import exception.DuplicateEntryException;
import exception.ValidationException;
import model.AccountStatus;
import model.Role;
import model.User;
import utils.PasswordHasher;
import utils.ValidationUtils;

import java.sql.SQLException;

/**
 * Handles registration and login.
 *
 * Registration is open to anyone (this is the "general account" every
 * visitor can request), but new accounts start in PENDING status with no
 * working role - they cannot log in until a Supervisor reviews and
 * approves them via the User Access screen, assigning a role in the same
 * step. This keeps self-service sign-up without letting anyone grant
 * themselves system permissions.
 */
public class AuthService {

    private final UserDAO userDAO = new UserDAO();

    /** Public self-registration. Always creates a PENDING account awaiting admin approval. */
    public User register(String username, String fullName, String email, String password)
            throws ValidationException, DuplicateEntryException, SQLException {

        if (ValidationUtils.isBlank(username) || ValidationUtils.isBlank(fullName)
                || ValidationUtils.isBlank(email) || ValidationUtils.isBlank(password)) {
            throw new ValidationException("All fields are required.");
        }
        if (username.trim().length() < 3) {
            throw new ValidationException("Username must be at least 3 characters.");
        }
        if (!ValidationUtils.isValidEmail(email)) {
            throw new ValidationException("Please enter a valid email address.");
        }
        if (!ValidationUtils.isValidPassword(password)) {
            throw new ValidationException("Password must be at least 6 characters.");
        }
        if (userDAO.isUsernameTaken(username.trim())) {
            throw new DuplicateEntryException("That username is already taken.");
        }
        if (userDAO.isEmailTaken(email.trim())) {
            throw new DuplicateEntryException("That email address is already registered.");
        }

        String salt = PasswordHasher.generateSalt();
        String hash = PasswordHasher.hash(password, salt);

        User user = new User();
        user.setUsername(username.trim());
        user.setFullName(fullName.trim());
        user.setEmail(email.trim());
        user.setSalt(salt);
        user.setPasswordHash(hash);
        user.setRole(Role.STOREKEEPER);          // placeholder - a Supervisor sets the real role on approval
        user.setStatus(AccountStatus.PENDING);   // cannot log in until approved

        return userDAO.create(user);
    }

    public User login(String username, String password) throws AuthenticationException, SQLException {
        if (ValidationUtils.isBlank(username) || ValidationUtils.isBlank(password)) {
            throw new AuthenticationException("Please enter both username and password.");
        }
        User user = userDAO.findByUsername(username.trim());
        if (user == null) {
            throw new AuthenticationException("No account found with that username.");
        }
        if (user.getStatus() == AccountStatus.PENDING) {
            throw new AuthenticationException(
                    "Your account is awaiting approval from a Supervisor. Please check back later.");
        }
        if (user.getStatus() == AccountStatus.SUSPENDED) {
            throw new AuthenticationException("This account has been suspended. Contact a Supervisor.");
        }
        if (!PasswordHasher.verify(password, user.getSalt(), user.getPasswordHash())) {
            throw new AuthenticationException("Incorrect password.");
        }
        return user;
    }
}
