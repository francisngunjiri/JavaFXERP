package com.erpsystem.javafx.dao;

import com.erpsystem.javafx.model.Payment;
import com.erpsystem.javafx.util.DatabaseConnectionPool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PaymentDAO {
    private static final Logger logger = LoggerFactory.getLogger(PaymentDAO.class);

    public void save(Payment payment) throws SQLException {
        String sql = "INSERT INTO payments (invoice_id, amount, method, reference, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, payment.getInvoiceId());
            ps.setDouble(2, payment.getAmount());
            ps.setString(3, payment.getMethod());
            ps.setString(4, payment.getReference());
            ps.setTimestamp(5, Timestamp.valueOf(payment.getCreatedAt()));
            ps.setTimestamp(6, Timestamp.valueOf(payment.getUpdatedAt()));
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) payment.setId(rs.getInt(1));
            }
            logger.info("Payment saved for invoice {}: {}", payment.getInvoiceId(), payment.getAmount());
        }
    }

    public List<Payment> findByInvoiceId(int invoiceId) throws SQLException {
        String sql = "SELECT * FROM payments WHERE invoice_id=? ORDER BY created_at DESC";
        List<Payment> payments = new ArrayList<>();
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, invoiceId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    payments.add(mapResultSet(rs));
                }
            }
        }
        return payments;
    }

    private Payment mapResultSet(ResultSet rs) throws SQLException {
        Payment p = new Payment();
        p.setId(rs.getInt("id"));
        p.setInvoiceId(rs.getInt("invoice_id"));
        p.setAmount(rs.getDouble("amount"));
        p.setMethod(rs.getString("method"));
        p.setReference(rs.getString("reference"));
        Timestamp created = rs.getTimestamp("created_at");
        Timestamp updated = rs.getTimestamp("updated_at");
        if (created != null) p.setCreatedAt(created.toLocalDateTime());
        if (updated != null) p.setUpdatedAt(updated.toLocalDateTime());
        return p;
    }
}
