package service;

import dao.*;
import exception.InsufficientStockException;
import exception.ValidationException;
import model.*;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Encapsulates all inventory business rules (stock deduction, returns,
 * dashboard aggregation) so that the UI layer never talks to the database
 * directly and never has to remember the rules itself.
 */
public class InventoryService {

    private final MaterialDAO materialDAO = new MaterialDAO();
    private final IssuanceDAO issuanceDAO = new IssuanceDAO();
    private final CleanerDAO cleanerDAO = new CleanerDAO();

    /**
     * Issues stock to a cleaner. Runs as a single database transaction so the
     * quantity deduction and the issuance record either both succeed or both
     * roll back - the inventory can never be left in an inconsistent state.
     */
    public StockIssuance issueMaterial(StockIssuance issuance) throws ValidationException, InsufficientStockException, SQLException {
        if (issuance.getQuantityIssued() <= 0) {
            throw new ValidationException("Quantity issued must be greater than zero.");
        }
        if (issuance.getMaterialId() <= 0) {
            throw new ValidationException("Please select a material.");
        }
        if (issuance.getCleanerId() <= 0) {
            throw new ValidationException("Please select a cleaner.");
        }

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Material material = materialDAO.read(issuance.getMaterialId());
                if (material == null) {
                    throw new ValidationException("Selected material no longer exists.");
                }
                if (material.getQuantity() < issuance.getQuantityIssued()) {
                    throw new InsufficientStockException(
                            "Insufficient stock for \"" + material.getMaterialName() + "\". "
                                    + "Available: " + material.getQuantity() + " " + material.getUnit()
                                    + ", requested: " + issuance.getQuantityIssued() + ".");
                }

                boolean deducted = materialDAO.adjustQuantity(conn, issuance.getMaterialId(), -issuance.getQuantityIssued());
                if (!deducted) {
                    throw new InsufficientStockException("Stock changed concurrently - please refresh and try again.");
                }

                StockIssuance saved = issuanceDAO.createWithConnection(conn, issuance);
                conn.commit();
                return saved;
            } catch (ValidationException | InsufficientStockException biz) {
                conn.rollback();
                throw biz;
            } catch (SQLException sql) {
                conn.rollback();
                throw sql;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /** Returns previously issued stock back into inventory, in one transaction. */
    public boolean returnMaterial(int issuanceId) throws ValidationException, SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                StockIssuance issuance = issuanceDAO.read(issuanceId);
                if (issuance == null) {
                    throw new ValidationException("Issuance record not found.");
                }
                if ("Returned".equalsIgnoreCase(issuance.getStatus())) {
                    throw new ValidationException("This stock has already been returned.");
                }

                materialDAO.adjustQuantity(conn, issuance.getMaterialId(), issuance.getQuantityIssued());
                issuance.setStatus("Returned");
                boolean updated = issuanceDAO.updateWithConnection(conn, issuance);
                conn.commit();
                return updated;
            } catch (ValidationException biz) {
                conn.rollback();
                throw biz;
            } catch (SQLException sql) {
                conn.rollback();
                throw sql;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public DashboardStats getDashboardStats() throws SQLException {
        DashboardStats stats = new DashboardStats();
        List<Material> allMaterials = materialDAO.readAll();
        List<Material> lowStock = materialDAO.getLowStockItems();
        stats.setTotalMaterials(allMaterials.size());
        stats.setLowStockItems(lowStock.size());
        stats.setLowStockMaterials(lowStock);
        stats.setTotalCleaners(cleanerDAO.readAll().size());
        stats.setRecentIssuances(issuanceDAO.getRecentIssuances(6));
        return stats;
    }

    public static class DashboardStats {
        private int totalMaterials;
        private int lowStockItems;
        private int totalCleaners;
        private List<StockIssuance> recentIssuances;
        private List<Material> lowStockMaterials;

        public int getTotalMaterials() { return totalMaterials; }
        public void setTotalMaterials(int totalMaterials) { this.totalMaterials = totalMaterials; }

        public int getLowStockItems() { return lowStockItems; }
        public void setLowStockItems(int lowStockItems) { this.lowStockItems = lowStockItems; }

        public int getTotalCleaners() { return totalCleaners; }
        public void setTotalCleaners(int totalCleaners) { this.totalCleaners = totalCleaners; }

        public List<StockIssuance> getRecentIssuances() { return recentIssuances; }
        public void setRecentIssuances(List<StockIssuance> recentIssuances) { this.recentIssuances = recentIssuances; }

        public List<Material> getLowStockMaterials() { return lowStockMaterials; }
        public void setLowStockMaterials(List<Material> lowStockMaterials) { this.lowStockMaterials = lowStockMaterials; }
    }
}
