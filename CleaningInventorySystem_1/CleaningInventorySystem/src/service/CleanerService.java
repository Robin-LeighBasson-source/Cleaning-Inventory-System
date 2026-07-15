package service;

import dao.CleanerDAO;
import exception.DuplicateEntryException;
import exception.ValidationException;
import model.Cleaner;
import utils.ValidationUtils;

import java.sql.SQLException;
import java.util.List;

/** Validates and persists Cleaner (university staff) records. */
public class CleanerService {

    private final CleanerDAO cleanerDAO = new CleanerDAO();

    public Cleaner save(Cleaner cleaner, boolean isNew) throws ValidationException, DuplicateEntryException, SQLException {
        validate(cleaner);
        if (cleanerDAO.isEmployeeIdTaken(cleaner.getEmployeeId(), isNew ? -1 : cleaner.getId())) {
            throw new DuplicateEntryException("Employee ID \"" + cleaner.getEmployeeId() + "\" is already in use.");
        }
        return isNew ? cleanerDAO.create(cleaner) : updateExisting(cleaner);
    }

    private Cleaner updateExisting(Cleaner cleaner) throws SQLException {
        cleanerDAO.update(cleaner);
        return cleaner;
    }

    public void delete(int cleanerId) throws ValidationException, SQLException {
        if (cleanerDAO.isInUseByIssuances(cleanerId)) {
            throw new ValidationException(
                    "This cleaner has stock issuance history and cannot be deleted. "
                            + "Consider marking them inactive instead.");
        }
        cleanerDAO.delete(cleanerId);
    }

    public List<Cleaner> getAll() throws SQLException {
        return cleanerDAO.readAll();
    }

    public List<Cleaner> search(String keyword) throws SQLException {
        return keyword == null || keyword.trim().isEmpty() ? getAll() : cleanerDAO.search(keyword.trim());
    }

    private void validate(Cleaner c) throws ValidationException {
        if (ValidationUtils.isBlank(c.getFirstName()) || ValidationUtils.isBlank(c.getLastName())) {
            throw new ValidationException("First and last name are required.");
        }
        if (ValidationUtils.isBlank(c.getEmployeeId())) {
            throw new ValidationException("Employee ID is required.");
        }
        if (!ValidationUtils.isBlank(c.getEmail()) && !ValidationUtils.isValidEmail(c.getEmail())) {
            throw new ValidationException("Please enter a valid email address.");
        }
        if (!ValidationUtils.isBlank(c.getPhone()) && !ValidationUtils.isValidPhone(c.getPhone())) {
            throw new ValidationException("Please enter a valid phone number.");
        }
    }
}
