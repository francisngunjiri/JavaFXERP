package com.erpsystem.javafx.dao;

import com.erpsystem.javafx.model.Product;
import com.erpsystem.javafx.util.DatabaseConnectionPool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {
    private static final Logger logger = LoggerFactory.getLogger(ProductDAO.class);

    public void save(Product product) throws SQLException {
        String sql = "INSERT INTO products (name, sku, category, price, current_stock, min_stock, max_stock, status, supplier_id, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, product.getName());
            ps.setString(2, product.getSku());
            ps.setString(3, product.getCategory());
            ps.setDouble(4, product.getPrice());
            ps.setInt(5, product.getCurrentStock());
            ps.setInt(6, product.getMinStock());
            ps.setInt(7, product.getMaxStock());
            ps.setString(8, product.getStatus());
            ps.setInt(9, product.getSupplierId());
            ps.setTimestamp(10, Timestamp.valueOf(product.getCreatedAt()));
            ps.setTimestamp(11, Timestamp.valueOf(product.getUpdatedAt()));
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    product.setId(rs.getInt(1));
                }
            }
            logger.info("Product saved: {}", product.getName());
        }
    }

    public void update(Product product) throws SQLException {
        String sql = "UPDATE products SET name=?, sku=?, category=?, price=?, current_stock=?, min_stock=?, max_stock=?, status=?, supplier_id=?, updated_at=? WHERE id=?";
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, product.getName());
            ps.setString(2, product.getSku());
            ps.setString(3, product.getCategory());
            ps.setDouble(4, product.getPrice());
            ps.setInt(5, product.getCurrentStock());
            ps.setInt(6, product.getMinStock());
            ps.setInt(7, product.getMaxStock());
            ps.setString(8, product.getStatus());
            ps.setInt(9, product.getSupplierId());
            ps.setTimestamp(10, Timestamp.valueOf(LocalDateTime.now()));
            ps.setInt(11, product.getId());
            ps.executeUpdate();
            logger.info("Product updated: {}", product.getName());
        }
    }

    public Product findById(int id) throws SQLException {
        String sql = "SELECT * FROM products WHERE id=?";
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

    public List<Product> findAll() throws SQLException {
        String sql = "SELECT * FROM products ORDER BY name";
        List<Product> products = new ArrayList<>();
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                products.add(mapResultSet(rs));
            }
        }
        return products;
    }

    public List<Product> findByCategory(String category) throws SQLException {
        String sql = "SELECT * FROM products WHERE category=? ORDER BY name";
        List<Product> products = new ArrayList<>();
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, category);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapResultSet(rs));
                }
            }
        }
        return products;
    }

    public List<Product> findByStatus(String status) throws SQLException {
        String sql = "SELECT * FROM products WHERE status=? ORDER BY name";
        List<Product> products = new ArrayList<>();
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapResultSet(rs));
                }
            }
        }
        return products;
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM products WHERE id=?";
        try (Connection conn = DatabaseConnectionPool.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            logger.info("Product deleted: {}", id);
        }
    }

    private Product mapResultSet(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setId(rs.getInt("id"));
        product.setName(rs.getString("name"));
        product.setSku(rs.getString("sku"));
        product.setCategory(rs.getString("category"));
        product.setPrice(rs.getDouble("price"));
        product.setCurrentStock(rs.getInt("current_stock"));
        product.setMinStock(rs.getInt("min_stock"));
        product.setMaxStock(rs.getInt("max_stock"));
        product.setStatus(rs.getString("status"));
        product.setSupplierId(rs.getInt("supplier_id"));
        product.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        product.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return product;
    }
}
