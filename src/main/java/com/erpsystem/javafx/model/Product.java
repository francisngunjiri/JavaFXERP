package com.erpsystem.javafx.model;

import java.time.LocalDateTime;

public class Product {
    private int id;
    private String name;
    private String sku;
    private String category;
    private double price;
    private int currentStock;
    private int minStock;
    private int maxStock;
    private String status;
    private int supplierId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Product() {
    }

    public Product(String name, String sku, String category, double price, int minStock, int maxStock) {
        this.name = name;
        this.sku = sku;
        this.category = category;
        this.price = price;
        this.minStock = minStock;
        this.maxStock = maxStock;
        this.currentStock = 0;
        this.status = "in-stock";
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getCurrentStock() { return currentStock; }
    public void setCurrentStock(int currentStock) { 
        this.currentStock = currentStock;
        updateStatus();
    }

    public int getMinStock() { return minStock; }
    public void setMinStock(int minStock) { this.minStock = minStock; }

    public int getMaxStock() { return maxStock; }
    public void setMaxStock(int maxStock) { this.maxStock = maxStock; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getSupplierId() { return supplierId; }
    public void setSupplierId(int supplierId) { this.supplierId = supplierId; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    private void updateStatus() {
        if (currentStock == 0) {
            this.status = "out-of-stock";
        } else if (currentStock <= minStock) {
            this.status = "low-stock";
        } else {
            this.status = "in-stock";
        }
    }

    public double getStockPercentage() {
        return maxStock > 0 ? (currentStock * 100.0 / maxStock) : 0;
    }
}
