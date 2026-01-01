package com.erpsystem.javafx.controller;

import com.erpsystem.javafx.model.Invoice;
import com.erpsystem.javafx.dao.InvoiceDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.Region;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class QuickInvoiceController {

    @FXML private TabPane invoiceTabPane;
    
    // Dashboard Tab
    @FXML private Label totalInvoicesLabel;
    @FXML private Label outstandingLabel;
    @FXML private Label revenueTodayLabel;
    @FXML private Label overallRevenueLabel;
    @FXML private TableView<InvoiceSummary> dashboardTableView;
    
    // Create Invoice Tab
    @FXML private TextField invoiceNumberField;
    @FXML private TextField customerNameField;
    @FXML private TextField customerEmailField;
    @FXML private DatePicker invoiceDatePicker;
    @FXML private DatePicker dueDatePicker;
    @FXML private ComboBox<String> itemComboBox;
    @FXML private TextField itemQuantityField;
    @FXML private TextField itemRateField;
    @FXML private TableView<InvoiceItemDetail> invoiceItemsTableView;
    @FXML private Label subtotalLabel;
    @FXML private Label taxLabel;
    @FXML private Label totalLabel;
    @FXML private Button sendInvoiceButton;
    
    // Invoice History Tab
    @FXML private TableView<Invoice> invoiceHistoryTableView;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> statusCombo;
    @FXML private ComboBox<String> monthCombo;

    private InvoiceDAO invoiceDAO;
    private ObservableList<InvoiceItemDetail> invoiceItems;

    @FXML
    public void initialize() {
        invoiceDAO = new InvoiceDAO();
        invoiceItems = FXCollections.observableArrayList();
        
        setupDashboardTab();
        setupCreateInvoiceTab();
        setupInvoiceHistoryTab();
    }

    private void setupDashboardTab() {
        // Mock invoice summary data
        ObservableList<InvoiceSummary> summaries = FXCollections.observableArrayList(
            new InvoiceSummary("INV-001", "Tech Solutions Ltd", 45000, "Paid", "2024-08-01"),
            new InvoiceSummary("INV-002", "Digital Marketing Co", 32000, "Pending", "2024-08-05"),
            new InvoiceSummary("INV-003", "Retail Store Inc", 67500, "Paid", "2024-08-08"),
            new InvoiceSummary("INV-004", "Services Provider", 28000, "Overdue", "2024-07-25"),
            new InvoiceSummary("INV-005", "Manufacturing Ltd", 95000, "Paid", "2024-08-10")
        );

        TableColumn<InvoiceSummary, String> invoiceCol = new TableColumn<>("Invoice #");
        invoiceCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
            cellData.getValue().getInvoiceNumber()
        ));

        TableColumn<InvoiceSummary, String> customerCol = new TableColumn<>("Customer");
        customerCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
            cellData.getValue().getCustomerName()
        ));

        TableColumn<InvoiceSummary, Double> amountCol = new TableColumn<>("Amount (KSH)");
        amountCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(
            cellData.getValue().getAmount()
        ));

        TableColumn<InvoiceSummary, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
            cellData.getValue().getStatus()
        ));

        TableColumn<InvoiceSummary, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
            cellData.getValue().getDate()
        ));

        dashboardTableView.getColumns().setAll(invoiceCol, customerCol, amountCol, statusCol, dateCol);
        dashboardTableView.setItems(summaries);

        // Calculate KPIs
        int total = summaries.size();
        int outstanding = (int) summaries.stream().filter(s -> "Pending".equals(s.getStatus())).count();
        double todayRevenue = summaries.stream()
            .filter(s -> s.getDate().equals(LocalDate.now().toString()))
            .mapToDouble(InvoiceSummary::getAmount)
            .sum();
        double overallRevenue = summaries.stream().mapToDouble(InvoiceSummary::getAmount).sum();

        totalInvoicesLabel.setText(String.valueOf(total));
        outstandingLabel.setText(String.valueOf(outstanding));
        revenueTodayLabel.setText(String.format("KSH %.2f", todayRevenue));
        overallRevenueLabel.setText(String.format("KSH %.2f", overallRevenue));
    }

    private void setupCreateInvoiceTab() {
        invoiceDatePicker.setValue(LocalDate.now());
        dueDatePicker.setValue(LocalDate.now().plusDays(30));
        invoiceNumberField.setText("INV-" + System.currentTimeMillis());

        // Setup items combo
        itemComboBox.setItems(FXCollections.observableArrayList(
            "Consultation Services", "Software Development", "UI/UX Design",
            "Quality Assurance", "Project Management", "Technical Support",
            "Training & Documentation", "Hardware Supply"
        ));

        // Setup invoice items table
        TableColumn<InvoiceItemDetail, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
            cellData.getValue().getDescription()
        ));

        TableColumn<InvoiceItemDetail, Integer> qtyCol = new TableColumn<>("Qty");
        qtyCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(
            cellData.getValue().getQuantity()
        ));

        TableColumn<InvoiceItemDetail, Double> rateCol = new TableColumn<>("Rate (KSH)");
        rateCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(
            cellData.getValue().getRate()
        ));

        TableColumn<InvoiceItemDetail, Double> amountCol = new TableColumn<>("Amount (KSH)");
        amountCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(
            cellData.getValue().getAmount()
        ));

        invoiceItemsTableView.getColumns().setAll(descCol, qtyCol, rateCol, amountCol);
        invoiceItemsTableView.setItems(invoiceItems);

        // Set initial labels
        subtotalLabel.setText("KSH 0.00");
        taxLabel.setText("KSH 0.00 (16%)");
        totalLabel.setText("KSH 0.00");
    }

    private void setupInvoiceHistoryTab() {
        // Load invoices
        try {
            ObservableList<Invoice> invoices = FXCollections.observableArrayList(invoiceDAO.findAll());

            TableColumn<Invoice, String> invoiceCol = new TableColumn<>("Invoice #");
            invoiceCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getInvoiceNumber()
            ));

            TableColumn<Invoice, String> customerCol = new TableColumn<>("Customer");
            customerCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getCustomerName()
            ));

            TableColumn<Invoice, String> dateCol = new TableColumn<>("Date");
            dateCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getInvoiceDate().toLocalDate().toString()
            ));

            TableColumn<Invoice, Double> amountCol = new TableColumn<>("Amount (KSH)");
            amountCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(
                cellData.getValue().getTotal()
            ));

            TableColumn<Invoice, String> statusCol = new TableColumn<>("Status");
            statusCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getStatus()
            ));

            invoiceHistoryTableView.getColumns().setAll(invoiceCol, customerCol, dateCol, amountCol, statusCol);
            invoiceHistoryTableView.setItems(invoices);
        } catch (Exception e) {
            System.out.println("Error loading invoice history: " + e.getMessage());
        }

        // Setup filters
        statusCombo.setItems(FXCollections.observableArrayList(
            "All", "Draft", "Sent", "Paid", "Overdue", "Cancelled"
        ));
        statusCombo.setValue("All");

        monthCombo.setItems(FXCollections.observableArrayList(
            "All Months", "January 2024", "February 2024", "March 2024", "April 2024",
            "May 2024", "June 2024", "July 2024", "August 2024"
        ));
        monthCombo.setValue("All Months");
    }

    @FXML
    private void handleAddItem() {
        try {
            String description = itemComboBox.getValue();
            int quantity = Integer.parseInt(itemQuantityField.getText());
            double rate = Double.parseDouble(itemRateField.getText());
            
            if (description != null && quantity > 0 && rate > 0) {
                InvoiceItemDetail item = new InvoiceItemDetail(description, quantity, rate);
                invoiceItems.add(item);
                itemQuantityField.clear();
                itemRateField.clear();
                updateInvoiceTotals();
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid quantity or rate");
        }
    }

    @FXML
    private void handleSendInvoice() {
        try {
            String customerName = customerNameField.getText();
            
            if (!customerName.isEmpty() && !invoiceItems.isEmpty()) {
                // Create invoice
                Invoice invoice = new Invoice(invoiceNumberField.getText(), 0, customerName);
                invoice.setInvoiceDate(LocalDateTime.of(invoiceDatePicker.getValue(), java.time.LocalTime.now()));
                invoice.setDueDate(LocalDateTime.of(dueDatePicker.getValue(), java.time.LocalTime.now()));
                invoice.setStatus("sent");

                // Map invoice items from UI to model
                for (InvoiceItemDetail detail : invoiceItems) {
                    Invoice.InvoiceItem modelItem = new Invoice.InvoiceItem(
                        detail.getDescription(),
                        detail.getQuantity(),
                        detail.getRate(),
                        16.0 // default tax rate
                    );
                    invoice.addItem(modelItem);
                }

                // Ensure totals and timestamps
                invoice.recalculate();
                invoice.setCreatedAt(LocalDateTime.now());
                invoice.setUpdatedAt(LocalDateTime.now());

                // Persist
                invoiceDAO.save(invoice);

                System.out.println("Invoice saved: " + invoice.getInvoiceNumber());

                // Clear form after save
                customerNameField.clear();
                invoiceItems.clear();
                updateInvoiceTotals();

                // Refresh invoice history table if present
                refreshInvoiceHistory();
                // Offer PDF download immediately
                try {
                    java.io.File pdf = com.erpsystem.javafx.util.InvoicePdfExporter.exportInvoiceToPdf(invoice);
                    java.awt.Desktop.getDesktop().open(pdf);
                } catch (Exception ex) {
                    System.err.println("Failed to open invoice PDF: " + ex.getMessage());
                }
            }
        } catch (Exception e) {
            // Show user-friendly error
            System.err.println("Error sending invoice: " + e.getMessage());
            showError("Failed to save invoice", e.getMessage());
        }
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message != null ? message : "An unexpected error occurred");
        alert.showAndWait();
    }

    private void updateInvoiceTotals() {
        double subtotal = invoiceItems.stream().mapToDouble(InvoiceItemDetail::getAmount).sum();
        double tax = subtotal * 0.16; // 16% GST
        double total = subtotal + tax;
        
        subtotalLabel.setText(String.format("KSH %.2f", subtotal));
        taxLabel.setText(String.format("KSH %.2f (16%)", tax));
        totalLabel.setText(String.format("KSH %.2f", total));
    }

    private void refreshInvoiceHistory() {
        if (invoiceHistoryTableView == null) return;
        try {
            ObservableList<Invoice> invoices = FXCollections.observableArrayList(invoiceDAO.findAll());
            invoiceHistoryTableView.setItems(invoices);
        } catch (Exception e) {
            System.err.println("Error refreshing invoice history: " + e.getMessage());
        }
    }

    // Inner classes
    public static class InvoiceSummary {
        private String invoiceNumber;
        private String customerName;
        private double amount;
        private String status;
        private String date;

        public InvoiceSummary(String invoiceNumber, String customerName, double amount, String status, String date) {
            this.invoiceNumber = invoiceNumber;
            this.customerName = customerName;
            this.amount = amount;
            this.status = status;
            this.date = date;
        }

        public String getInvoiceNumber() { return invoiceNumber; }
        public String getCustomerName() { return customerName; }
        public double getAmount() { return amount; }
        public String getStatus() { return status; }
        public String getDate() { return date; }
    }

    public static class InvoiceItemDetail {
        private String description;
        private int quantity;
        private double rate;

        public InvoiceItemDetail(String description, int quantity, double rate) {
            this.description = description;
            this.quantity = quantity;
            this.rate = rate;
        }

        public String getDescription() { return description; }
        public int getQuantity() { return quantity; }
        public double getRate() { return rate; }
        public double getAmount() { return quantity * rate; }
    }
}
