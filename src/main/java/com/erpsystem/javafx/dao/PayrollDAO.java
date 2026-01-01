package com.erpsystem.javafx.dao;

import com.erpsystem.javafx.model.Payroll;
import com.erpsystem.javafx.util.DatabaseConnectionPool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class PayrollDAO {
    private static final Logger logger = LoggerFactory.getLogger(PayrollDAO.class);

    public void save(Payroll payroll) throws SQLException {
        String sql = "INSERT INTO payroll (employee_id, employee_name, month, basic_salary, allowances, deductions, net_pay, status, created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, payroll.getEmployeeId());
            ps.setString(2, payroll.getEmployeeName());
            ps.setString(3, payroll.getMonth().toString());
            ps.setDouble(4, payroll.getBasicSalary());
            ps.setDouble(5, payroll.getAllowances());
            ps.setDouble(6, payroll.getDeductions());
            ps.setDouble(7, payroll.getNetPay());
            ps.setString(8, payroll.getStatus());
            ps.setTimestamp(9, Timestamp.valueOf(payroll.getCreatedAt()));
            ps.setTimestamp(10, Timestamp.valueOf(payroll.getUpdatedAt()));
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    payroll.setId(rs.getInt(1));
                }
            }
            logger.info("Payroll saved for employee {} (month: {})", payroll.getEmployeeName(), payroll.getMonth());
        }
    }

    public void update(Payroll payroll) throws SQLException {
        String sql = "UPDATE payroll SET basic_salary=?, allowances=?, deductions=?, net_pay=?, status=?, updated_at=? WHERE id=?";
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, payroll.getBasicSalary());
            ps.setDouble(2, payroll.getAllowances());
            ps.setDouble(3, payroll.getDeductions());
            ps.setDouble(4, payroll.getNetPay());
            ps.setString(5, payroll.getStatus());
            ps.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
            ps.setInt(7, payroll.getId());
            ps.executeUpdate();
            logger.info("Payroll updated for employee {} (id: {})", payroll.getEmployeeName(), payroll.getId());
        }
    }

    public Payroll findById(int id) throws SQLException {
        String sql = "SELECT * FROM payroll WHERE id=?";
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        }
        return null;
    }

    public List<Payroll> findByMonth(String month) throws SQLException {
        String sql = "SELECT * FROM payroll WHERE month=? ORDER BY employee_name";
        List<Payroll> payrolls = new ArrayList<>();
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, month);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    payrolls.add(mapResultSet(rs));
                }
            }
        }
        return payrolls;
    }

    public List<Payroll> findByEmployee(int employeeId) throws SQLException {
        String sql = "SELECT * FROM payroll WHERE employee_id=? ORDER BY month DESC";
        List<Payroll> payrolls = new ArrayList<>();
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, employeeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    payrolls.add(mapResultSet(rs));
                }
            }
        }
        return payrolls;
    }

    public List<Payroll> findAll() throws SQLException {
        String sql = "SELECT * FROM payroll ORDER BY month DESC, employee_name";
        List<Payroll> payrolls = new ArrayList<>();
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                payrolls.add(mapResultSet(rs));
            }
        }
        return payrolls;
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM payroll WHERE id=?";
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            logger.info("Payroll deleted: {}", id);
        }
    }

    private Payroll mapResultSet(ResultSet rs) throws SQLException {
        Payroll payroll = new Payroll();
        payroll.setId(rs.getInt("id"));
        payroll.setEmployeeId(rs.getInt("employee_id"));
        payroll.setEmployeeName(rs.getString("employee_name"));
        payroll.setMonth(YearMonth.parse(rs.getString("month")));
        payroll.setBasicSalary(rs.getDouble("basic_salary"));
        payroll.setAllowances(rs.getDouble("allowances"));
        payroll.setDeductions(rs.getDouble("deductions"));
        payroll.setNetPay(rs.getDouble("net_pay"));
        payroll.setStatus(rs.getString("status"));
        Timestamp created = rs.getTimestamp("created_at");
        Timestamp updated = rs.getTimestamp("updated_at");
        if (created != null) payroll.setCreatedAt(created.toLocalDateTime());
        if (updated != null) payroll.setUpdatedAt(updated.toLocalDateTime());
        return payroll;
    }
}
