package com.erpsystem.javafx.controller;

import com.erpsystem.javafx.model.Invoice;
import com.erpsystem.javafx.dao.InvoiceDAO;
import com.erpsystem.javafx.dao.PaymentDAO;
import com.erpsystem.javafx.model.Payment;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class QuickBillingController {

    @FXML private TabPane billingTabPane;
    
    // Billing Dashboard Tab
    @FXML private Label totalBillsLabel;
    @FXML private Label pendingPaymentLabel;
    @FXML private Label paidBillsLabel;
    @FXML private Label averageBillValueLabel;
    @FXML private TableView<BillingRecord> dashboardTableView;
    
    // Create Bill Tab
    @FXML private TextField customerNameField;
    @FXML private TextField emailField;
    @FXML private ComboBox<String> itemComboBox;
    @FXML private TextField quantityField;
    @FXML private TextField priceField;
    @FXML private TableView<BillLineItem> billItemsTableView;
    @FXML private Label billTotalLabel;
    @FXML private Button addItemButton;
    @FXML private Button createBillButton;
    
    // Bill History Tab
    @FXML private TableView<Invoice> billHistoryTableView;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> statusFilter;

    // Payments Tab
    @FXML private TableView<Invoice> paymentsInvoiceTableView;
    @FXML private TableView<PaymentRecord> paymentsHistoryTableView;
    @FXML private Label selectedInvoiceLabel;
    @FXML private Label totalPaidLabel;
    @FXML private Label balanceDueLabel;
    @FXML private Button recordPaymentButton;

    private InvoiceDAO invoiceDAO;
    private PaymentDAO paymentDAO;
    private ObservableList<BillLineItem> billItems;

    @FXML
    public void initialize() {
        invoiceDAO = new InvoiceDAO();
        paymentDAO = new PaymentDAO();
        billItems = FXCollections.observableArrayList();
        
        setupBillingDashboardTab();
        setupCreateBillTab();
        setupBillHistoryTab();
        setupPaymentsTab();
    }

    private void setupBillingDashboardTab() {
        // Mock billing data
        ObservableList<BillingRecord> records = FXCollections.observableArrayList(
            new BillingRecord(1, "INV-001", "Tech Solutions Ltd", 45000, "Paid", "2024-08-01"),
            new BillingRecord(2, "INV-002", "Digital Marketing Co", 32000, "Pending", "2024-08-05"),
            new BillingRecord(3, "INV-003", "Retail Store Inc", 67500, "Paid", "2024-08-08"),
            new BillingRecord(4, "INV-004", "Services Provider", 28000, "Overdue", "2024-07-25"),
            new BillingRecord(5, "INV-005", "Manufacturing Ltd", 95000, "Paid", "2024-08-10")
        );

        TableColumn<BillingRecord, String> refCol = new TableColumn<>("Invoice Ref");
        refCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
            cellData.getValue().getInvoiceRef()
        ));

        TableColumn<BillingRecord, String> customerCol = new TableColumn<>("Customer");
        customerCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
            cellData.getValue().getCustomerName()
        ));

        TableColumn<BillingRecord, Double> amountCol = new TableColumn<>("Amount (KSH)");
        amountCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(
            cellData.getValue().getAmount()
        ));

        TableColumn<BillingRecord, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
            cellData.getValue().getStatus()
        ));

        TableColumn<BillingRecord, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
            cellData.getValue().getDate()
        ));

        dashboardTableView.getColumns().setAll(refCol, customerCol, amountCol, statusCol, dateCol);
        dashboardTableView.setItems(records);

        // Calculate KPIs
        int total = records.size();
        int pending = (int) records.stream().filter(r -> "Pending".equals(r.getStatus())).count();
        int paid = (int) records.stream().filter(r -> "Paid".equals(r.getStatus())).count();
        double average = records.stream().mapToDouble(BillingRecord::getAmount).average().orElse(0);

        totalBillsLabel.setText(String.valueOf(total));
        pendingPaymentLabel.setText(String.valueOf(pending));
        paidBillsLabel.setText(String.valueOf(paid));
        averageBillValueLabel.setText(String.format("KSH %.2f", average));
    }

    private void setupCreateBillTab() {
        // Setup items combo box
        itemComboBox.setItems(FXCollections.observableArrayList(
            "Software License", "Consulting Hours", "Development Services",
            "Support & Maintenance", "Training Package", "Custom Development"
        ));

        // Setup bill items table
        TableColumn<BillLineItem, Integer> noCol = new TableColumn<>("#");
        noCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(
            billItems.indexOf(cellData.getValue()) + 1
        ));

        TableColumn<BillLineItem, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
            cellData.getValue().getDescription()
        ));

        TableColumn<BillLineItem, Integer> qtyCol = new TableColumn<>("Quantity");
        qtyCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(
            cellData.getValue().getQuantity()
        ));

        TableColumn<BillLineItem, Double> priceCol = new TableColumn<>("Price (KSH)");
        priceCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(
            cellData.getValue().getPrice()
        ));

        TableColumn<BillLineItem, Double> amountCol = new TableColumn<>("Amount (KSH)");
        amountCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(
            cellData.getValue().getAmount()
        ));

        billItemsTableView.getColumns().setAll(noCol, descCol, qtyCol, priceCol, amountCol);
        billItemsTableView.setItems(billItems);
    }

    private void setupBillHistoryTab() {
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

            TableColumn<Invoice, Double> amountCol = new TableColumn<>("Amount (KSH)");
            amountCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(
                cellData.getValue().getTotal()
            ));

            TableColumn<Invoice, String> statusCol = new TableColumn<>("Status");
            statusCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getStatus()
            ));

            TableColumn<Invoice, String> dateCol = new TableColumn<>("Date");
            dateCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getInvoiceDate().toLocalDate().toString()
            ));

            billHistoryTableView.getColumns().setAll(invoiceCol, customerCol, amountCol, statusCol, dateCol);
            billHistoryTableView.setItems(invoices);
        } catch (Exception e) {
            System.out.println("Error loading bill history: " + e.getMessage());
        }

        statusFilter.setItems(FXCollections.observableArrayList(
            "All", "Draft", "Sent", "Paid", "Overdue", "Cancelled"
        ));
        statusFilter.setValue("All");
    }

    private void setupPaymentsTab() {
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

            TableColumn<Invoice, Double> amountCol = new TableColumn<>("Amount (KSH)");
            amountCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(
                cellData.getValue().getTotal()
            ));

            paymentsInvoiceTableView.getColumns().setAll(invoiceCol, customerCol, amountCol);
            paymentsInvoiceTableView.setItems(invoices);

            paymentsInvoiceTableView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null) {
                    loadPaymentHistoryForInvoice(newVal);
                }
            });
        } catch (Exception e) {
            System.err.println("Error loading invoices for payments tab: " + e.getMessage());
        }
    }

    private void loadPaymentHistoryForInvoice(Invoice invoice) {
        try {
            selectedInvoiceLabel.setText("Invoice: " + invoice.getInvoiceNumber());
            java.util.List<Payment> payments = paymentDAO.findByInvoiceId(invoice.getId());
            double totalPaid = payments.stream().mapToDouble(Payment::getAmount).sum();
            double balanceDue = invoice.getTotal() - totalPaid;

            totalPaidLabel.setText("KSH " + String.format("%.2f", totalPaid));
            balanceDueLabel.setText("KSH " + String.format("%.2f", Math.max(0, balanceDue)));

            ObservableList<PaymentRecord> paymentRecords = FXCollections.observableArrayList();
            for (Payment p : payments) {
                paymentRecords.add(new PaymentRecord(p.getId(), p.getAmount(), p.getMethod(), p.getCreatedAt().toLocalDate().toString()));
            }

            TableColumn<PaymentRecord, Integer> payIdCol = new TableColumn<>("ID");
            payIdCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getId()));

            TableColumn<PaymentRecord, Double> payAmountCol = new TableColumn<>("Amount (KSH)");
            payAmountCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getAmount()));

            TableColumn<PaymentRecord, String> payMethodCol = new TableColumn<>("Method");
            payMethodCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getMethod()));

            TableColumn<PaymentRecord, String> payDateCol = new TableColumn<>("Date");
            payDateCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getDate()));

            paymentsHistoryTableView.getColumns().setAll(payIdCol, payAmountCol, payMethodCol, payDateCol);
            paymentsHistoryTableView.setItems(paymentRecords);
        } catch (Exception e) {
            System.err.println("Error loading payment history: " + e.getMessage());
            showError("Error", "Failed to load payment history: " + e.getMessage());
        }
    }

    @FXML
    private void handleRecordPayment() {
        Invoice selected = paymentsInvoiceTableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Error", "Please select an invoice first");
            return;
        }

        Dialog<Double> dialog = new Dialog<>();
        dialog.setTitle("Record Payment");
        dialog.setHeaderText("Record payment for " + selected.getInvoiceNumber());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20));

        TextField amountField = new TextField();
        amountField.setPromptText("Enter amount (KSH)");
        ComboBox<String> methodCombo = new ComboBox<>(FXCollections.observableArrayList("Cash", "Check", "Bank Transfer", "Card"));
        methodCombo.setValue("Cash");

        grid.add(new Label("Amount:"), 0, 0);
        grid.add(amountField, 1, 0);
        grid.add(new Label("Method:"), 0, 1);
        grid.add(methodCombo, 1, 1);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                try {
                    return Double.parseDouble(amountField.getText());
                } catch (NumberFormatException e) {
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(amount -> {
            if (amount != null && amount > 0) {
                try {
                    Payment payment = new Payment();
                    payment.setInvoiceId(selected.getId());
                    payment.setAmount(amount);
                    payment.setMethod(methodCombo.getValue());
                    payment.setReference("manual-record");
                    payment.setCreatedAt(LocalDateTime.now());
                    payment.setUpdatedAt(LocalDateTime.now());

                    paymentDAO.save(payment);
                    System.out.println("Payment recorded: " + amount + " via " + methodCombo.getValue());
                    loadPaymentHistoryForInvoice(selected);
                    showInfo("Success", "Payment recorded successfully");
                } catch (Exception e) {
                    System.err.println("Error recording payment: " + e.getMessage());
                    showError("Error", "Failed to record payment: " + e.getMessage());
                }
            }
        });
    }

    @FXML
    private void handleAddItem() {
        try {
            String description = itemComboBox.getValue();
            int quantity = Integer.parseInt(quantityField.getText());
            double price = Double.parseDouble(priceField.getText());
            
            if (description != null && quantity > 0 && price > 0) {
                BillLineItem item = new BillLineItem(description, quantity, price);
                billItems.add(item);
                quantityField.clear();
                priceField.clear();
                updateBillTotal();
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid quantity or price");
        }
    }
    

    @FXML
    private void handleCreateBill() {
        try {
            String customerName = customerNameField.getText();
            String email = emailField.getText();
            
            if (!customerName.isEmpty() && !billItems.isEmpty()) {
                // Create new invoice
                Invoice invoice = new Invoice("INV-" + System.currentTimeMillis(), 0, customerName);
                invoice.setStatus("draft");

                // Map bill line items into invoice items
                for (BillLineItem item : billItems) {
                    Invoice.InvoiceItem invItem = new Invoice.InvoiceItem(
                        item.getDescription(),
                        item.getQuantity(),
                        item.getPrice(),
                        16.0 // default tax rate for billing
                    );
                    invoice.addItem(invItem);
                }

                // Recalculate totals and timestamps
                invoice.recalculate();
                invoice.setCreatedAt(java.time.LocalDateTime.now());
                invoice.setUpdatedAt(java.time.LocalDateTime.now());

                // Persist invoice
                invoiceDAO.save(invoice);
                System.out.println("Bill persisted: " + invoice.getInvoiceNumber() + " | Amount: KSH " + invoice.getTotal());

                // Persist an initial payment record (placeholder) linked to this invoice
                try {
                    Payment payment = new Payment();
                    payment.setInvoiceId(invoice.getId());
                    payment.setAmount(invoice.getTotal());
                    payment.setMethod("Unspecified");
                    payment.setReference("initial-record");
                    payment.setCreatedAt(java.time.LocalDateTime.now());
                    payment.setUpdatedAt(java.time.LocalDateTime.now());

                    PaymentDAO paymentDAO = new PaymentDAO();
                    paymentDAO.save(payment);
                    System.out.println("Payment record created for invoice " + invoice.getInvoiceNumber() + " | Amount: KSH " + payment.getAmount());
                } catch (Exception pex) {
                    System.err.println("Failed to persist payment: " + pex.getMessage());
                }

                // Clear form and refresh
                customerNameField.clear();
                emailField.clear();
                billItems.clear();
                updateBillTotal();
                refreshBillHistory();
                showInfo("Bill Created", "Bill " + invoice.getInvoiceNumber() + " saved successfully.");
                // Offer PDF download similar to QuickInvoice flow
                try {
                    java.io.File pdf = com.erpsystem.javafx.util.InvoicePdfExporter.exportInvoiceToPdf(invoice);
                    java.awt.Desktop.getDesktop().open(pdf);
                } catch (Exception ex) {
                    System.err.println("Failed to open bill PDF: " + ex.getMessage());
                }
            }
        } catch (Exception e) {
            System.err.println("Error creating bill: " + e.getMessage());
            showError("Failed to create bill", e.getMessage());
        }
    }

    private void refreshBillHistory() {
        if (billHistoryTableView == null) return;
        try {
            ObservableList<Invoice> invoices = FXCollections.observableArrayList(invoiceDAO.findAll());
            billHistoryTableView.setItems(invoices);
        } catch (Exception e) {
            System.err.println("Error refreshing bill history: " + e.getMessage());
        }
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message != null ? message : "An unexpected error occurred");
        alert.showAndWait();
    }

    private void updateBillTotal() {
        double total = billItems.stream().mapToDouble(BillLineItem::getAmount).sum();
        billTotalLabel.setText(String.format("Bill Total: KSH %.2f", total));
    }

    // Inner classes
    public static class PaymentRecord {
        private int id;
        private double amount;
        private String method;
        private String date;

        public PaymentRecord(int id, double amount, String method, String date) {
            this.id = id;
            this.amount = amount;
            this.method = method;
            this.date = date;
        }

        public int getId() { return id; }
        public double getAmount() { return amount; }
        public String getMethod() { return method; }
        public String getDate() { return date; }
    }

    public static class BillingRecord {
        private int id;
        private String invoiceRef;
        private String customerName;
        private double amount;
        private String status;
        private String date;

        public BillingRecord(int id, String invoiceRef, String customerName, double amount, String status, String date) {
            this.id = id;
            this.invoiceRef = invoiceRef;
            this.customerName = customerName;
            this.amount = amount;
            this.status = status;
            this.date = date;
        }

        public int getId() { return id; }
        public String getInvoiceRef() { return invoiceRef; }
        public String getCustomerName() { return customerName; }
        public double getAmount() { return amount; }
        public String getStatus() { return status; }
        public String getDate() { return date; }
    }

    public static class BillLineItem {
        private String description;
        private int quantity;
        private double price;

        public BillLineItem(String description, int quantity, double price) {
            this.description = description;
            this.quantity = quantity;
            this.price = price;
        }

        public String getDescription() { return description; }
        public int getQuantity() { return quantity; }
        public double getPrice() { return price; }
        public double getAmount() { return quantity * price; }
    }
}
