package com.erpsystem.javafx.dao;

import com.erpsystem.javafx.model.LedgerEntry;
import com.erpsystem.javafx.util.DatabaseConnectionPool;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class LedgerEntryDAO {

    public void create(LedgerEntry entry) throws SQLException {
        String sql = "INSERT INTO ledger_entries (entry_number, entry_date, account, description, debit_amount, credit_amount, reference_document, document_type, document_id, status, created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, entry.getEntryNumber());
            stmt.setTimestamp(2, Timestamp.valueOf(entry.getEntryDate()));
            stmt.setString(3, entry.getAccount());
            stmt.setString(4, entry.getDescription());
            stmt.setDouble(5, entry.getDebitAmount());
            stmt.setDouble(6, entry.getCreditAmount());
            stmt.setString(7, entry.getReferenceDocument());
            stmt.setString(8, entry.getDocumentType());
            stmt.setInt(9, entry.getDocumentId());
            stmt.setString(10, entry.getStatus());
            stmt.setTimestamp(11, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setTimestamp(12, Timestamp.valueOf(LocalDateTime.now()));
            
            int result = stmt.executeUpdate();
            if (result > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        entry.setId(rs.getInt(1));
                    }
                }
            }
            System.out.println("[LedgerEntryDAO] Ledger entry created: " + entry.getEntryNumber());
        }
    }

    public LedgerEntry findById(int id) throws SQLException {
        String sql = "SELECT * FROM ledger_entries WHERE id = ?";
        
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return extractLedgerEntry(rs);
                }
            }
        }
        return null;
    }

    public List<LedgerEntry> findAll() throws SQLException {
        List<LedgerEntry> entries = new ArrayList<>();
        String sql = "SELECT * FROM ledger_entries ORDER BY entry_date DESC, id DESC";
        
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                entries.add(extractLedgerEntry(rs));
            }
        }
        return entries;
    }

    public List<LedgerEntry> findByAccount(String account) throws SQLException {
        List<LedgerEntry> entries = new ArrayList<>();
        String sql = "SELECT * FROM ledger_entries WHERE account = ? ORDER BY entry_date DESC";
        
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, account);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    entries.add(extractLedgerEntry(rs));
                }
            }
        }
        return entries;
    }

    public List<LedgerEntry> findByDateRange(LocalDateTime startDate, LocalDateTime endDate) throws SQLException {
        List<LedgerEntry> entries = new ArrayList<>();
        String sql = "SELECT * FROM ledger_entries WHERE entry_date BETWEEN ? AND ? ORDER BY entry_date DESC";
        
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setTimestamp(1, Timestamp.valueOf(startDate));
            stmt.setTimestamp(2, Timestamp.valueOf(endDate));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    entries.add(extractLedgerEntry(rs));
                }
            }
        }
        return entries;
    }

    public List<LedgerEntry> findByDocumentType(String documentType) throws SQLException {
        List<LedgerEntry> entries = new ArrayList<>();
        String sql = "SELECT * FROM ledger_entries WHERE document_type = ? ORDER BY entry_date DESC";
        
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, documentType);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    entries.add(extractLedgerEntry(rs));
                }
            }
        }
        return entries;
    }

    public void update(LedgerEntry entry) throws SQLException {
        String sql = "UPDATE ledger_entries SET account=?, description=?, debit_amount=?, credit_amount=?, reference_document=?, status=?, updated_at=? WHERE id=?";
        
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, entry.getAccount());
            stmt.setString(2, entry.getDescription());
            stmt.setDouble(3, entry.getDebitAmount());
            stmt.setDouble(4, entry.getCreditAmount());
            stmt.setString(5, entry.getReferenceDocument());
            stmt.setString(6, entry.getStatus());
            stmt.setTimestamp(7, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setInt(8, entry.getId());
            
            stmt.executeUpdate();
            System.out.println("[LedgerEntryDAO] Ledger entry updated: " + entry.getEntryNumber());
        }
    }

    public double getAccountBalance(String account) throws SQLException {
        String sql = "SELECT SUM(COALESCE(credit_amount, 0)) - SUM(COALESCE(debit_amount, 0)) as balance FROM ledger_entries WHERE account = ? AND status = 'posted'";
        
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, account);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("balance");
                }
            }
        }
        return 0;
    }

    private LedgerEntry extractLedgerEntry(ResultSet rs) throws SQLException {
        LedgerEntry entry = new LedgerEntry();
        entry.setId(rs.getInt("id"));
        entry.setEntryNumber(rs.getString("entry_number"));
        
        Timestamp entryDate = rs.getTimestamp("entry_date");
        if (entryDate != null) {
            entry.setEntryDate(entryDate.toLocalDateTime());
        }
        
        entry.setAccount(rs.getString("account"));
        entry.setDescription(rs.getString("description"));
        entry.setDebitAmount(rs.getDouble("debit_amount"));
        entry.setCreditAmount(rs.getDouble("credit_amount"));
        entry.setReferenceDocument(rs.getString("reference_document"));
        entry.setDocumentType(rs.getString("document_type"));
        entry.setDocumentId(rs.getInt("document_id"));
        entry.setStatus(rs.getString("status"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            entry.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            entry.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return entry;
    }
}
