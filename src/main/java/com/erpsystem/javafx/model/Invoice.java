package com.erpsystem.javafx.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Invoice {
    private int id;
    private String invoiceNumber;
    private int customerId;
    private String customerName;
    private LocalDateTime invoiceDate;
    private LocalDateTime dueDate;
    private double subtotal;
    private double taxAmount;
    private double total;
    private String status;
    private String notes;
    private List<InvoiceItem> items;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Invoice() {
        this.items = new ArrayList<>();
        this.status = "draft";
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Invoice(String invoiceNumber, int customerId, String customerName) {
        this();
        this.invoiceNumber = invoiceNumber;
        this.customerId = customerId;
        this.customerName = customerName;
        this.invoiceDate = LocalDateTime.now();
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getInvoiceNumber() { return invoiceNumber; }
    public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public LocalDateTime getInvoiceDate() { return invoiceDate; }
    public void setInvoiceDate(LocalDateTime invoiceDate) { this.invoiceDate = invoiceDate; }

    public LocalDateTime getDueDate() { return dueDate; }
    public void setDueDate(LocalDateTime dueDate) { this.dueDate = dueDate; }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }

    public double getTaxAmount() { return taxAmount; }
    public void setTaxAmount(double taxAmount) { this.taxAmount = taxAmount; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public List<InvoiceItem> getItems() { return items; }
    public void setItems(List<InvoiceItem> items) { this.items = items; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public void addItem(InvoiceItem item) {
        this.items.add(item);
        recalculate();
    }

    public void removeItem(int index) {
        if (index >= 0 && index < items.size()) {
            this.items.remove(index);
            recalculate();
        }
    }

    public void recalculate() {
        this.subtotal = items.stream().mapToDouble(InvoiceItem::getAmount).sum();
        this.taxAmount = items.stream().mapToDouble(InvoiceItem::getTaxAmount).sum();
        this.total = subtotal + taxAmount;
    }

    public static class InvoiceItem {
        private int id;
        private int invoiceId;
        private String description;
        private int quantity;
        private double rate;
        private double taxRate;
        private double amount;

        public InvoiceItem() {
        }

        public InvoiceItem(String description, int quantity, double rate, double taxRate) {
            this.description = description;
            this.quantity = quantity;
            this.rate = rate;
            this.taxRate = taxRate;
            this.amount = quantity * rate;
        }

        public double getAmount() { return amount; }
        public void setAmount(double amount) { this.amount = amount; }

        public double getTaxAmount() { return amount * (taxRate / 100.0); }

        // Getters and Setters
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }

        public int getInvoiceId() { return invoiceId; }
        public void setInvoiceId(int invoiceId) { this.invoiceId = invoiceId; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; recalculate(); }

        public double getRate() { return rate; }
        public void setRate(double rate) { this.rate = rate; recalculate(); }

        public double getTaxRate() { return taxRate; }
        public void setTaxRate(double taxRate) { this.taxRate = taxRate; }

        private void recalculate() {
            this.amount = quantity * rate;
        }
    }
}
