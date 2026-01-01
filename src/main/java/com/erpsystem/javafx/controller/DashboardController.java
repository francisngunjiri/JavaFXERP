package com.erpsystem.javafx.controller;

import com.erpsystem.javafx.dao.CustomerDAO;
import com.erpsystem.javafx.dao.InvoiceDAO;
import com.erpsystem.javafx.dao.ProductDAO;
import com.erpsystem.javafx.model.Customer;
import com.erpsystem.javafx.model.Invoice;
import com.erpsystem.javafx.model.Product;
import com.erpsystem.javafx.util.CurrencyFormatter;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.time.YearMonth;
import java.util.List;

public class DashboardController {
    @FXML
    private Label revenueLabel;
    @FXML
    private Label customersLabel;
    @FXML
    private Label inventoryLabel;
    @FXML
    private Label invoicesLabel;
    @FXML
    private Label revenueChangeLabel;
    @FXML
    private VBox activityListVBox;

    private CustomerDAO customerDAO = new CustomerDAO();
    private ProductDAO productDAO = new ProductDAO();
    private InvoiceDAO invoiceDAO = new InvoiceDAO();

    @FXML
    public void initialize() {
        System.out.println("[Dashboard] Initializing Dashboard Controller");
        loadDashboardData();
    }

    // Load all dashboard data from DAOs
    private void loadDashboardData() {
        try {
            // Load invoice data
            List<Invoice> allInvoices = invoiceDAO.findAll();
            double totalRevenue = 0;
            int pendingCount = 0;

            for (Invoice inv : allInvoices) {
                totalRevenue += inv.getTotal();
                if ("pending".equalsIgnoreCase(inv.getStatus())) {
                    pendingCount++;
                }
            }

            // Load customer data
            List<Customer> customers = customerDAO.findAll();
            int customerCount = customers.size();

            // Load product data
            List<Product> products = productDAO.findAll();
            int productCount = products.size();

            // Update KPI cards
            revenueLabel.setText(CurrencyFormatter.format(totalRevenue));
            customersLabel.setText(String.valueOf(customerCount));
            inventoryLabel.setText(String.valueOf(productCount));
            invoicesLabel.setText(String.valueOf(pendingCount));

            // Calculate revenue growth
            double revenueGrowth = calculateRevenueGrowth(allInvoices);
            revenueChangeLabel.setText(String.format("%+.1f%%", revenueGrowth));
            revenueChangeLabel.setStyle(revenueGrowth >= 0 ? "-fx-text-fill: #27ae60; -fx-font-size: 10;" : "-fx-text-fill: #e74c3c; -fx-font-size: 10;");

            // Load recent activity
            loadRecentActivity(allInvoices, customers, products);

            System.out.println("[Dashboard] Data loaded successfully");
        } catch (SQLException e) {
            System.err.println("[Dashboard] Error loading dashboard data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private double calculateRevenueGrowth(List<Invoice> invoices) {
        if (invoices.isEmpty()) return 0;

        YearMonth currentMonth = YearMonth.now();
        YearMonth previousMonth = currentMonth.minusMonths(1);

        double currentMonthTotal = 0;
        double previousMonthTotal = 0;

        for (Invoice inv : invoices) {
            if (inv.getInvoiceDate() != null) {
                YearMonth invMonth = YearMonth.from(inv.getInvoiceDate());
                if (invMonth.equals(currentMonth)) {
                    currentMonthTotal += inv.getTotal();
                } else if (invMonth.equals(previousMonth)) {
                    previousMonthTotal += inv.getInvoiceDate() != null ? inv.getTotal() : 0;
                }
            }
        }

        if (previousMonthTotal == 0) return currentMonthTotal > 0 ? 100 : 0;
        return ((currentMonthTotal - previousMonthTotal) / previousMonthTotal) * 100;
    }

    private void loadRecentActivity(List<Invoice> invoices, List<Customer> customers, List<Product> products) {
        activityListVBox.getChildren().clear();

        // Build activity entries
        int count = 0;
        
        // Recent invoices
        for (int i = Math.min(invoices.size() - 1, 2); i >= 0 && count < 5; i--) {
            Invoice inv = invoices.get(i);
            String activity = "Invoice #" + inv.getInvoiceNumber() + " - " + CurrencyFormatter.format(inv.getTotal());
            addActivityRow(activity, "Recent");
            count++;
        }

        // Customer summary
        if (customers.size() > 0) {
            addActivityRow("Total Customers: " + customers.size(), "Customers");
            count++;
        }

        // Inventory summary
        if (products.size() > 0) {
            int lowStockCount = 0;
            for (Product p : products) {
                if (p.getCurrentStock() < 10) {
                    lowStockCount++;
                }
            }
            if (lowStockCount > 0) {
                addActivityRow("⚠️ Low stock alert: " + lowStockCount + " products", "Inventory");
                count++;
            }
        }

        // Add placeholder if no activities
        if (activityListVBox.getChildren().isEmpty()) {
            addActivityRow("No recent activity", "System");
        }
    }

    private void addActivityRow(String text, String type) {
        HBox row = new HBox(10);
        row.setStyle("-fx-padding: 8; -fx-background-color: #f9f9f9; -fx-border-radius: 4;");
        row.setAlignment(Pos.CENTER_LEFT);

        Label iconLabel = new Label(getActivityIcon(type));
        iconLabel.setStyle("-fx-font-size: 12;");

        Label contentLabel = new Label(text);
        contentLabel.setStyle("-fx-font-size: 11;");
        contentLabel.setWrapText(true);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label typeLabel = new Label(type);
        typeLabel.setStyle("-fx-font-size: 9; -fx-text-fill: #95a5a6;");

        row.getChildren().addAll(iconLabel, contentLabel, spacer, typeLabel);
        activityListVBox.getChildren().add(row);
    }

    private String getActivityIcon(String type) {
        return switch (type) {
            case "Recent" -> "📄";
            case "Customers" -> "👥";
            case "Inventory" -> "📦";
            default -> "•";
        };
    }

    // Button handlers for quick actions
    @FXML
    public void handleQuickInvoice() {
        System.out.println("[Dashboard] Quick Invoice clicked");
    }

    @FXML
    public void handleQuickBilling() {
        System.out.println("[Dashboard] Quick Billing clicked");
    }

    @FXML
    public void handleTaxCalculator() {
        System.out.println("[Dashboard] Tax Calculator clicked");
    }

    @FXML
    public void handlePayment() {
        System.out.println("[Dashboard] Payment clicked");
    }
}
