package com.erpsystem.javafx.dao;

import com.erpsystem.javafx.model.Attendance;
import com.erpsystem.javafx.util.DatabaseConnectionPool;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDAO {

    public void create(Attendance attendance) throws SQLException {
        String sql = "INSERT INTO attendance (employee_id, employee_name, attendance_date, status, time_in, time_out, hours_worked, remarks, created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, attendance.getEmployeeId());
            stmt.setString(2, attendance.getEmployeeName());
            stmt.setDate(3, Date.valueOf(attendance.getAttendanceDate()));
            stmt.setString(4, attendance.getStatus());
            stmt.setString(5, attendance.getTimeIn());
            stmt.setString(6, attendance.getTimeOut());
            stmt.setDouble(7, attendance.getHoursWorked());
            stmt.setString(8, attendance.getRemarks());
            stmt.setTimestamp(9, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setTimestamp(10, Timestamp.valueOf(LocalDateTime.now()));
            
            int result = stmt.executeUpdate();
            if (result > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        attendance.setId(rs.getInt(1));
                    }
                }
            }
            System.out.println("[AttendanceDAO] Attendance record created: " + attendance.getEmployeeName());
        }
    }

    public Attendance findById(int id) throws SQLException {
        String sql = "SELECT * FROM attendance WHERE id = ?";
        
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return extractAttendance(rs);
                }
            }
        }
        return null;
    }

    public List<Attendance> findByEmployeeId(int employeeId) throws SQLException {
        List<Attendance> records = new ArrayList<>();
        String sql = "SELECT * FROM attendance WHERE employee_id = ? ORDER BY attendance_date DESC";
        
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, employeeId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    records.add(extractAttendance(rs));
                }
            }
        }
        return records;
    }

    public List<Attendance> findByDate(LocalDate date) throws SQLException {
        List<Attendance> records = new ArrayList<>();
        String sql = "SELECT * FROM attendance WHERE attendance_date = ? ORDER BY employee_name ASC";
        
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, Date.valueOf(date));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    records.add(extractAttendance(rs));
                }
            }
        }
        return records;
    }

    public List<Attendance> findByDateRange(LocalDate startDate, LocalDate endDate) throws SQLException {
        List<Attendance> records = new ArrayList<>();
        String sql = "SELECT * FROM attendance WHERE attendance_date BETWEEN ? AND ? ORDER BY attendance_date DESC, employee_name ASC";
        
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, Date.valueOf(startDate));
            stmt.setDate(2, Date.valueOf(endDate));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    records.add(extractAttendance(rs));
                }
            }
        }
        return records;
    }

    public List<Attendance> findByEmployeeAndDateRange(int employeeId, LocalDate startDate, LocalDate endDate) throws SQLException {
        List<Attendance> records = new ArrayList<>();
        String sql = "SELECT * FROM attendance WHERE employee_id = ? AND attendance_date BETWEEN ? AND ? ORDER BY attendance_date DESC";
        
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, employeeId);
            stmt.setDate(2, Date.valueOf(startDate));
            stmt.setDate(3, Date.valueOf(endDate));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    records.add(extractAttendance(rs));
                }
            }
        }
        return records;
    }

    public List<Attendance> findAll() throws SQLException {
        List<Attendance> records = new ArrayList<>();
        String sql = "SELECT * FROM attendance ORDER BY attendance_date DESC, employee_name ASC";
        
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                records.add(extractAttendance(rs));
            }
        }
        return records;
    }

    public void update(Attendance attendance) throws SQLException {
        String sql = "UPDATE attendance SET status=?, time_in=?, time_out=?, hours_worked=?, remarks=?, updated_at=? WHERE id=?";
        
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, attendance.getStatus());
            stmt.setString(2, attendance.getTimeIn());
            stmt.setString(3, attendance.getTimeOut());
            stmt.setDouble(4, attendance.getHoursWorked());
            stmt.setString(5, attendance.getRemarks());
            stmt.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setInt(7, attendance.getId());
            
            stmt.executeUpdate();
            System.out.println("[AttendanceDAO] Attendance record updated: " + attendance.getEmployeeName());
        }
    }

    public int getAttendanceCount(int employeeId, LocalDate startDate, LocalDate endDate, String status) throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM attendance WHERE employee_id = ? AND attendance_date BETWEEN ? AND ? AND status = ?";
        
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, employeeId);
            stmt.setDate(2, Date.valueOf(startDate));
            stmt.setDate(3, Date.valueOf(endDate));
            stmt.setString(4, status);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("count");
                }
            }
        }
        return 0;
    }

    private Attendance extractAttendance(ResultSet rs) throws SQLException {
        Attendance attendance = new Attendance();
        attendance.setId(rs.getInt("id"));
        attendance.setEmployeeId(rs.getInt("employee_id"));
        attendance.setEmployeeName(rs.getString("employee_name"));
        
        Date attendanceDate = rs.getDate("attendance_date");
        if (attendanceDate != null) {
            attendance.setAttendanceDate(attendanceDate.toLocalDate());
        }
        
        attendance.setStatus(rs.getString("status"));
        attendance.setTimeIn(rs.getString("time_in"));
        attendance.setTimeOut(rs.getString("time_out"));
        attendance.setHoursWorked(rs.getDouble("hours_worked"));
        attendance.setRemarks(rs.getString("remarks"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            attendance.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            attendance.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return attendance;
    }
}
