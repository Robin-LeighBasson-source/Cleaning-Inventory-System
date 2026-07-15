package dao;

import model.CRUDable;
import model.Cleaner;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CleanerDAO implements CRUDable<Cleaner> {

    @Override
    public Cleaner create(Cleaner cleaner) throws SQLException {
        String sql = "INSERT INTO cleaners (first_name, last_name, employee_id, department, phone, email, hire_date, active) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, cleaner);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) cleaner.setId(rs.getInt(1));
            }
            return cleaner;
        }
    }

    @Override
    public Cleaner read(int id) throws SQLException {
        String sql = "SELECT * FROM cleaners WHERE cleaner_id = ?";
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
    public List<Cleaner> readAll() throws SQLException {
        List<Cleaner> list = new ArrayList<>();
        String sql = "SELECT * FROM cleaners ORDER BY last_name, first_name";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapResultSet(rs));
        }
        return list;
    }

    @Override
    public boolean update(Cleaner cleaner) throws SQLException {
        String sql = "UPDATE cleaners SET first_name=?, last_name=?, employee_id=?, department=?, phone=?, email=?, hire_date=?, active=? WHERE cleaner_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, cleaner);
            ps.setInt(9, cleaner.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM cleaners WHERE cleaner_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<Cleaner> search(String keyword) throws SQLException {
        List<Cleaner> list = new ArrayList<>();
        String sql = "SELECT * FROM cleaners WHERE LOWER(first_name) LIKE LOWER(?) OR LOWER(last_name) LIKE LOWER(?) "
                + "OR LOWER(employee_id) LIKE LOWER(?) OR LOWER(department) LIKE LOWER(?)";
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

    public boolean isEmployeeIdTaken(String employeeId, int excludeId) throws SQLException {
        String sql = "SELECT 1 FROM cleaners WHERE LOWER(employee_id) = LOWER(?) AND cleaner_id <> ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, employeeId);
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean isInUseByIssuances(int cleanerId) throws SQLException {
        String sql = "SELECT 1 FROM stock_issuances WHERE cleaner_id = ? LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cleanerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private void bind(PreparedStatement ps, Cleaner c) throws SQLException {
        ps.setString(1, c.getFirstName());
        ps.setString(2, c.getLastName());
        ps.setString(3, c.getEmployeeId());
        ps.setString(4, c.getDepartment());
        ps.setString(5, c.getPhone());
        ps.setString(6, c.getEmail());
        ps.setDate(7, c.getHireDate() != null ? Date.valueOf(c.getHireDate()) : null);
        ps.setBoolean(8, c.isActive());
    }

    private Cleaner mapResultSet(ResultSet rs) throws SQLException {
        Cleaner c = new Cleaner();
        c.setId(rs.getInt("cleaner_id"));
        c.setFirstName(rs.getString("first_name"));
        c.setLastName(rs.getString("last_name"));
        c.setEmployeeId(rs.getString("employee_id"));
        c.setDepartment(rs.getString("department"));
        c.setPhone(rs.getString("phone"));
        c.setEmail(rs.getString("email"));
        Date d = rs.getDate("hire_date");
        if (d != null) c.setHireDate(d.toLocalDate());
        c.setActive(rs.getBoolean("active"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) c.setCreatedAt(ts.toLocalDateTime());
        return c;
    }
}
