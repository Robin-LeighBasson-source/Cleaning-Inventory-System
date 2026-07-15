package service;

import dao.UserDAO;
import exception.AuthenticationException;
import exception.DuplicateEntryException;
import exception.ValidationException;
import model.Role;
import model.User;
import utils.PasswordHasher;
import utils.ValidationUtils;

import java.sql.SQLException;

/**
 * Handles registration and login. Kept separate from InventoryService
 * because authentication is a distinct concern with its own rules
 * (password hashing, duplicate checks, account activation).
 */
public class AuthService {

    private final UserDAO userDAO = new UserDAO();

    public User register(String username, String fullName, String email, String password, Role role)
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
        user.setRole(role);
        user.setActive(true);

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
        if (!user.isActive()) {
            throw new AuthenticationException("This account has been deactivated. Contact a supervisor.");
        }
        if (!PasswordHasher.verify(password, user.getSalt(), user.getPasswordHash())) {
            throw new AuthenticationException("Incorrect password.");
        }
        return user;
    }
}
