package dao;

import model.CRUDable;
import model.Material;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MaterialDAO implements CRUDable<Material> {

    private static final String BASE_SELECT =
            "SELECT m.*, s.supplier_name FROM materials m LEFT JOIN suppliers s ON m.supplier_id = s.supplier_id ";

    @Override
    public Material create(Material material) throws SQLException {
        String sql = "INSERT INTO materials (material_name, description, category, quantity, reorder_level, unit, unit_cost, supplier_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, material);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) material.setId(rs.getInt(1));
            }
            return material;
        }
    }

    @Override
    public Material read(int id) throws SQLException {
        String sql = BASE_SELECT + "WHERE m.material_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSet(rs);
            }
        }
        return null;
    }

    @Override
    public List<Material> readAll() throws SQLException {
        List<Material> list = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY m.material_name";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapResultSet(rs));
        }
        return list;
    }

    @Override
    public boolean update(Material material) throws SQLException {
        String sql = "UPDATE materials SET material_name=?, description=?, category=?, quantity=?, reorder_level=?, unit=?, unit_cost=?, supplier_id=? WHERE material_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, material);
            ps.setInt(9, material.getId());
            return ps.executeUpdate() > 0;
        }
    }

    /** Atomically adjusts quantity by a delta (positive = add stock, negative = deduct). */
    public boolean adjustQuantity(Connection conn, int materialId, int delta) throws SQLException {
        String sql = "UPDATE materials SET quantity = quantity + ? WHERE material_id = ? AND quantity + ? >= 0";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, delta);
            ps.setInt(2, materialId);
            ps.setInt(3, delta);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM materials WHERE material_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<Material> search(String keyword) throws SQLException {
        List<Material> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE LOWER(m.material_name) LIKE LOWER(?) OR LOWER(m.category) LIKE LOWER(?) OR LOWER(s.supplier_name) LIKE LOWER(?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapResultSet(rs));
            }
        }
        return list;
    }

    public List<Material> getLowStockItems() throws SQLException {
        List<Material> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE m.quantity <= m.reorder_level ORDER BY m.quantity ASC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapResultSet(rs));
        }
        return list;
    }

    /** Total quantity in stock grouped by category - powers the dashboard category chart. */
    public List<Object[]> getCategorySummary() throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT COALESCE(NULLIF(TRIM(category), ''), 'Uncategorised') AS cat, "
                + "SUM(quantity) AS total_qty, COUNT(*) AS item_count "
                + "FROM materials GROUP BY cat ORDER BY total_qty DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                rows.add(new Object[]{rs.getString("cat"), rs.getInt("total_qty"), rs.getInt("item_count")});
            }
        }
        return rows;
    }

    public boolean isInUseByIssuances(int materialId) throws SQLException {
        String sql = "SELECT 1 FROM stock_issuances WHERE material_id = ? LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, materialId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private void bind(PreparedStatement ps, Material m) throws SQLException {
        ps.setString(1, m.getMaterialName());
        ps.setString(2, m.getDescription());
        ps.setString(3, m.getCategory());
        ps.setInt(4, m.getQuantity());
        ps.setInt(5, m.getReorderLevel());
        ps.setString(6, m.getUnit());
        ps.setBigDecimal(7, m.getUnitCost());
        ps.setInt(8, m.getSupplierId());
    }

    private Material mapResultSet(ResultSet rs) throws SQLException {
        Material m = new Material();
        m.setId(rs.getInt("material_id"));
        m.setMaterialName(rs.getString("material_name"));
        m.setDescription(rs.getString("description"));
        m.setCategory(rs.getString("category"));
        m.setQuantity(rs.getInt("quantity"));
        m.setReorderLevel(rs.getInt("reorder_level"));
        m.setUnit(rs.getString("unit"));
        BigDecimal cost = rs.getBigDecimal("unit_cost");
        m.setUnitCost(cost == null ? BigDecimal.ZERO : cost);
        m.setSupplierId(rs.getInt("supplier_id"));
        m.setSupplierName(rs.getString("supplier_name"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) m.setCreatedAt(ts.toLocalDateTime());
        return m;
    }
}
