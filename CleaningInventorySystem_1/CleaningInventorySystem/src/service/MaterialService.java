package service;

import dao.MaterialDAO;
import exception.ValidationException;
import model.Material;
import utils.ValidationUtils;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/** Validates and persists Material records. */
public class MaterialService {

    private final MaterialDAO materialDAO = new MaterialDAO();

    public Material save(Material material, boolean isNew) throws ValidationException, SQLException {
        validate(material);
        return isNew ? materialDAO.create(material) : updateExisting(material);
    }

    private Material updateExisting(Material material) throws SQLException {
        materialDAO.update(material);
        return material;
    }

    public void delete(int materialId) throws ValidationException, SQLException {
        if (materialDAO.isInUseByIssuances(materialId)) {
            throw new ValidationException(
                    "This material has issuance history and cannot be deleted. "
                            + "It is kept for audit purposes.");
        }
        materialDAO.delete(materialId);
    }

    public List<Material> getAll() throws SQLException {
        return materialDAO.readAll();
    }

    public List<Material> search(String keyword) throws SQLException {
        return keyword == null || keyword.trim().isEmpty() ? getAll() : materialDAO.search(keyword.trim());
    }

    public List<Material> getLowStock() throws SQLException {
        return materialDAO.getLowStockItems();
    }

    private void validate(Material m) throws ValidationException {
        if (ValidationUtils.isBlank(m.getMaterialName())) {
            throw new ValidationException("Material name is required.");
        }
        if (ValidationUtils.isBlank(m.getUnit())) {
            throw new ValidationException("Unit (e.g. bottle, box, roll) is required.");
        }
        if (m.getQuantity() < 0) {
            throw new ValidationException("Quantity cannot be negative.");
        }
        if (m.getReorderLevel() < 0) {
            throw new ValidationException("Reorder level cannot be negative.");
        }
        if (m.getUnitCost() != null && m.getUnitCost().compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("Unit cost cannot be negative.");
        }
        if (m.getSupplierId() <= 0) {
            throw new ValidationException("Please select a supplier.");
        }
    }
}
