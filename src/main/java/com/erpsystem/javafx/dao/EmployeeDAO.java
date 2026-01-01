package com.erpsystem.javafx.dao;

import com.erpsystem.javafx.model.Employee;
import com.erpsystem.javafx.util.DatabaseConnectionPool;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {

    public void create(Employee employee) throws SQLException {
        String sql = "INSERT INTO employees (name, employee_id, email, phone, department, designation, salary, bank_account, kra_pin, join_date, status, created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, employee.getName());
            stmt.setString(2, employee.getEmployeeId());
            stmt.setString(3, employee.getEmail());
            stmt.setString(4, employee.getPhone());
            stmt.setString(5, employee.getDepartment());
            stmt.setString(6, employee.getDesignation());
            stmt.setDouble(7, employee.getSalary());
            stmt.setString(8, employee.getBankAccount());
            stmt.setString(9, employee.getKraPin());
            stmt.setTimestamp(10, Timestamp.valueOf(employee.getJoinDate()));
            stmt.setString(11, employee.getStatus());
            stmt.setTimestamp(12, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setTimestamp(13, Timestamp.valueOf(LocalDateTime.now()));
            
            int result = stmt.executeUpdate();
            if (result > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        employee.setId(rs.getInt(1));
                    }
                }
            }
            System.out.println("[EmployeeDAO] Employee created: " + employee.getName());
        }
    }

    public Employee findById(int id) throws SQLException {
        String sql = "SELECT * FROM employees WHERE id = ?";
        
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return extractEmployee(rs);
                }
            }
        }
        return null;
    }

    public List<Employee> findAll() throws SQLException {
        List<Employee> employees = new ArrayList<>();
        String sql = "SELECT * FROM employees WHERE status = 'active' ORDER BY name ASC";
        
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                employees.add(extractEmployee(rs));
            }
        }
        return employees;
    }

    public List<Employee> findByDepartment(String department) throws SQLException {
        List<Employee> employees = new ArrayList<>();
        String sql = "SELECT * FROM employees WHERE department = ? AND status = 'active' ORDER BY name ASC";
        
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, department);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    employees.add(extractEmployee(rs));
                }
            }
        }
        return employees;
    }

    public void update(Employee employee) throws SQLException {
        String sql = "UPDATE employees SET name=?, email=?, phone=?, department=?, designation=?, salary=?, bank_account=?, kra_pin=?, updated_at=? WHERE id=?";
        
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, employee.getName());
            stmt.setString(2, employee.getEmail());
            stmt.setString(3, employee.getPhone());
            stmt.setString(4, employee.getDepartment());
            stmt.setString(5, employee.getDesignation());
            stmt.setDouble(6, employee.getSalary());
            stmt.setString(7, employee.getBankAccount());
            stmt.setString(8, employee.getKraPin());
            stmt.setTimestamp(9, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setInt(10, employee.getId());
            
            stmt.executeUpdate();
            System.out.println("[EmployeeDAO] Employee updated: " + employee.getName());
        }
    }

    public void updateStatus(int employeeId, String status) throws SQLException {
        String sql = "UPDATE employees SET status=?, updated_at=? WHERE id=?";
        
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            stmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setInt(3, employeeId);
            
            stmt.executeUpdate();
            System.out.println("[EmployeeDAO] Employee status updated to: " + status);
        }
    }

    public void delete(int employeeId) throws SQLException {
        String sql = "UPDATE employees SET status='inactive', updated_at=? WHERE id=?";
        
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setInt(2, employeeId);
            
            stmt.executeUpdate();
            System.out.println("[EmployeeDAO] Employee deactivated (soft delete)");
        }
    }

    private Employee extractEmployee(ResultSet rs) throws SQLException {
        Employee employee = new Employee();
        employee.setId(rs.getInt("id"));
        employee.setName(rs.getString("name"));
        employee.setEmployeeId(rs.getString("employee_id"));
        employee.setEmail(rs.getString("email"));
        employee.setPhone(rs.getString("phone"));
        employee.setDepartment(rs.getString("department"));
        employee.setDesignation(rs.getString("designation"));
        employee.setSalary(rs.getDouble("salary"));
        employee.setBankAccount(rs.getString("bank_account"));
        employee.setKraPin(rs.getString("kra_pin"));
        
        Timestamp joinDate = rs.getTimestamp("join_date");
        if (joinDate != null) {
            employee.setJoinDate(joinDate.toLocalDateTime());
        }
        
        employee.setStatus(rs.getString("status"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            employee.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            employee.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return employee;
    }
}
