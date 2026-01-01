package com.erpsystem.javafx.dao;

import com.erpsystem.javafx.model.Invoice;
import com.erpsystem.javafx.util.DatabaseConnectionPool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class InvoiceDAO {
    private static final Logger logger = LoggerFactory.getLogger(InvoiceDAO.class);

    public void save(Invoice invoice) throws SQLException {
        String sql = "INSERT INTO invoices (invoice_number, customer_id, customer_name, invoice_date, due_date, subtotal, tax_amount, total, status, notes, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, invoice.getInvoiceNumber());
            ps.setInt(2, invoice.getCustomerId());
            ps.setString(3, invoice.getCustomerName());
            ps.setTimestamp(4, Timestamp.valueOf(invoice.getInvoiceDate()));
            ps.setTimestamp(5, invoice.getDueDate() != null ? Timestamp.valueOf(invoice.getDueDate()) : null);
            ps.setDouble(6, invoice.getSubtotal());
            ps.setDouble(7, invoice.getTaxAmount());
            ps.setDouble(8, invoice.getTotal());
            ps.setString(9, invoice.getStatus());
            ps.setString(10, invoice.getNotes());
            ps.setTimestamp(11, Timestamp.valueOf(invoice.getCreatedAt()));
            ps.setTimestamp(12, Timestamp.valueOf(invoice.getUpdatedAt()));
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    invoice.setId(rs.getInt(1));
                }
            }
            logger.info("Invoice saved: {}", invoice.getInvoiceNumber());
        }
    }

    public void update(Invoice invoice) throws SQLException {
        String sql = "UPDATE invoices SET invoice_number=?, customer_id=?, customer_name=?, invoice_date=?, due_date=?, subtotal=?, tax_amount=?, total=?, status=?, notes=?, updated_at=? WHERE id=?";
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, invoice.getInvoiceNumber());
            ps.setInt(2, invoice.getCustomerId());
            ps.setString(3, invoice.getCustomerName());
            ps.setTimestamp(4, Timestamp.valueOf(invoice.getInvoiceDate()));
            ps.setTimestamp(5, invoice.getDueDate() != null ? Timestamp.valueOf(invoice.getDueDate()) : null);
            ps.setDouble(6, invoice.getSubtotal());
            ps.setDouble(7, invoice.getTaxAmount());
            ps.setDouble(8, invoice.getTotal());
            ps.setString(9, invoice.getStatus());
            ps.setString(10, invoice.getNotes());
            ps.setTimestamp(11, Timestamp.valueOf(LocalDateTime.now()));
            ps.setInt(12, invoice.getId());
            ps.executeUpdate();
            logger.info("Invoice updated: {}", invoice.getInvoiceNumber());
        }
    }

    public Invoice findById(int id) throws SQLException {
        String sql = "SELECT * FROM invoices WHERE id=?";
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

    public List<Invoice> findAll() throws SQLException {
        String sql = "SELECT * FROM invoices ORDER BY invoice_date DESC";
        List<Invoice> invoices = new ArrayList<>();
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                invoices.add(mapResultSet(rs));
            }
        }
        return invoices;
    }

    public List<Invoice> findByStatus(String status) throws SQLException {
        String sql = "SELECT * FROM invoices WHERE status=? ORDER BY invoice_date DESC";
        List<Invoice> invoices = new ArrayList<>();
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    invoices.add(mapResultSet(rs));
                }
            }
        }
        return invoices;
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM invoices WHERE id=?";
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            logger.info("Invoice deleted: {}", id);
        }
    }

    private Invoice mapResultSet(ResultSet rs) throws SQLException {
        Invoice invoice = new Invoice();
        invoice.setId(rs.getInt("id"));
        invoice.setInvoiceNumber(rs.getString("invoice_number"));
        invoice.setCustomerId(rs.getInt("customer_id"));
        invoice.setCustomerName(rs.getString("customer_name"));
        invoice.setInvoiceDate(rs.getTimestamp("invoice_date").toLocalDateTime());
        Timestamp dueDate = rs.getTimestamp("due_date");
        if (dueDate != null) {
            invoice.setDueDate(dueDate.toLocalDateTime());
        }
        invoice.setSubtotal(rs.getDouble("subtotal"));
        invoice.setTaxAmount(rs.getDouble("tax_amount"));
        invoice.setTotal(rs.getDouble("total"));
        invoice.setStatus(rs.getString("status"));
        invoice.setNotes(rs.getString("notes"));
        invoice.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        invoice.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return invoice;
    }
}
