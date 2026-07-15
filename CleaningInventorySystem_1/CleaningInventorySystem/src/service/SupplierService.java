package service;

import dao.SupplierDAO;
import exception.ValidationException;
import model.Supplier;
import utils.ValidationUtils;

import java.sql.SQLException;
import java.util.List;

/** Validates and persists Supplier records. */
public class SupplierService {

    private final SupplierDAO supplierDAO = new SupplierDAO();

    public Supplier save(Supplier supplier, boolean isNew) throws ValidationException, SQLException {
        validate(supplier);
        return isNew ? supplierDAO.create(supplier) : updateExisting(supplier);
    }

    private Supplier updateExisting(Supplier supplier) throws SQLException {
        supplierDAO.update(supplier);
        return supplier;
    }

    public void delete(int supplierId) throws ValidationException, SQLException {
        if (supplierDAO.isInUseByMaterials(supplierId)) {
            throw new ValidationException(
                    "This supplier still supplies one or more materials and cannot be deleted. "
                            + "Reassign those materials to another supplier first.");
        }
        supplierDAO.delete(supplierId);
    }

    public List<Supplier> getAll() throws SQLException {
        return supplierDAO.readAll();
    }

    public List<Supplier> search(String keyword) throws SQLException {
        return keyword == null || keyword.trim().isEmpty() ? getAll() : supplierDAO.search(keyword.trim());
    }

    private void validate(Supplier s) throws ValidationException {
        if (ValidationUtils.isBlank(s.getSupplierName())) {
            throw new ValidationException("Supplier name is required.");
        }
        if (ValidationUtils.isBlank(s.getContactPerson())) {
            throw new ValidationException("Contact person is required.");
        }
        if (!ValidationUtils.isBlank(s.getEmail()) && !ValidationUtils.isValidEmail(s.getEmail())) {
            throw new ValidationException("Please enter a valid supplier email address.");
        }
        if (!ValidationUtils.isBlank(s.getPhone()) && !ValidationUtils.isValidPhone(s.getPhone())) {
            throw new ValidationException("Please enter a valid phone number.");
        }
    }
}
