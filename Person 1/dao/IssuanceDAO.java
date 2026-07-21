package dao;

import model.CRUDable;
import model.StockIssuance;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class IssuanceDAO implements CRUDable<StockIssuance> {

    private static final String BASE_SELECT =
            "SELECT i.*, m.material_name, (c.first_name || ' ' || c.last_name) AS cleaner_name, u.username AS issued_by_username "
          + "FROM stock_issuances i "
          + "LEFT JOIN materials m ON i.material_id = m.material_id "
          + "LEFT JOIN cleaners c ON i.cleaner_id = c.cleaner_id "
          + "LEFT JOIN users u ON i.user_id = u.user_id ";

    /** Used internally by the service layer inside a single stock-deduction transaction. */
    public StockIssuance createWithConnection(Connection conn, StockIssuance issuance) throws SQLException {
        String sql = "INSERT INTO stock_issuances (material_id, cleaner_id, user_id, quantity_issued, purpose, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, issuance.getMaterialId());
            ps.setInt(2, issuance.getCleanerId());
            ps.setInt(3, issuance.getUserId());
            ps.setInt(4, issuance.getQuantityIssued());
            ps.setString(5, issuance.getPurpose());
            ps.setString(6, "Issued");
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) issuance.setId(rs.getInt(1));
            }
            return issuance;
        }
    }

    @Override
    public StockIssuance create(StockIssuance issuance) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return createWithConnection(conn, issuance);
        }
    }

    @Override
    public StockIssuance read(int id) throws SQLException {
        String sql = BASE_SELECT + "WHERE i.issuance_id = ?";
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
    public List<StockIssuance> readAll() throws SQLException {
        List<StockIssuance> list = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY i.issuance_date DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapResultSet(rs));
        }
        return list;
    }

    @Override
    public boolean update(StockIssuance issuance) throws SQLException {
        String sql = "UPDATE stock_issuances SET status=? WHERE issuance_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, issuance.getStatus());
            ps.setInt(2, issuance.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateWithConnection(Connection conn, StockIssuance issuance) throws SQLException {
        String sql = "UPDATE stock_issuances SET status=? WHERE issuance_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, issuance.getStatus());
            ps.setInt(2, issuance.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        // Issuances are never hard-deleted - they are the audit trail.
        return false;
    }

    @Override
    public List<StockIssuance> search(String keyword) throws SQLException {
        List<StockIssuance> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE LOWER(m.material_name) LIKE LOWER(?) OR LOWER(c.first_name) LIKE LOWER(?) "
                + "OR LOWER(c.last_name) LIKE LOWER(?) OR LOWER(i.status) LIKE LOWER(?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapResultSet(rs));
            }
        }
        return list;
    }

    public List<StockIssuance> getRecentIssuances(int limit) throws SQLException {
        List<StockIssuance> list = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY i.issuance_date DESC LIMIT ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapResultSet(rs));
            }
        }
        return list;
    }

    /** Aggregated report: total quantity issued per material (Material Usage Report). */
    public List<Object[]> getMaterialUsageSummary() throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT m.material_name, COUNT(i.issuance_id) AS times_issued, "
                + "COALESCE(SUM(i.quantity_issued), 0) AS total_issued "
                + "FROM materials m LEFT JOIN stock_issuances i ON m.material_id = i.material_id "
                + "GROUP BY m.material_name ORDER BY total_issued DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                rows.add(new Object[]{
                        rs.getString("material_name"),
                        rs.getInt("times_issued"),
                        rs.getInt("total_issued")
                });
            }
        }
        return rows;
    }

    /**
     * Total quantity issued per day for the last N days (including days with zero
     * issuances) - powers the dashboard's "Issuance Trend" bar chart.
     */
    public java.util.LinkedHashMap<java.time.LocalDate, Integer> getDailyIssuanceTotals(int days) throws SQLException {
        java.util.LinkedHashMap<java.time.LocalDate, Integer> totals = new java.util.LinkedHashMap<>();
        java.time.LocalDate start = java.time.LocalDate.now().minusDays(days - 1);
        for (int i = 0; i < days; i++) totals.put(start.plusDays(i), 0);

        String sql = "SELECT CAST(issuance_date AS DATE) AS day, SUM(quantity_issued) AS total "
                + "FROM stock_issuances WHERE issuance_date >= ? GROUP BY day";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(start.atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    java.time.LocalDate day = rs.getDate("day").toLocalDate();
                    totals.put(day, rs.getInt("total"));
                }
            }
        }
        return totals;
    }

    private StockIssuance mapResultSet(ResultSet rs) throws SQLException {
        StockIssuance i = new StockIssuance();
        i.setId(rs.getInt("issuance_id"));
        i.setMaterialId(rs.getInt("material_id"));
        i.setCleanerId(rs.getInt("cleaner_id"));
        i.setUserId(rs.getInt("user_id"));
        i.setQuantityIssued(rs.getInt("quantity_issued"));
        Timestamp issued = rs.getTimestamp("issuance_date");
        if (issued != null) i.setIssuanceDate(issued.toLocalDateTime());
        i.setPurpose(rs.getString("purpose"));
        i.setStatus(rs.getString("status"));
        i.setMaterialName(rs.getString("material_name"));
        i.setCleanerName(rs.getString("cleaner_name"));
        i.setIssuedByUsername(rs.getString("issued_by_username"));
        return i;
    }
}
