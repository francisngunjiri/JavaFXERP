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

public class TaxComplianceController {

    @FXML private TabPane taxComplianceTabPane;
    
    // GST Calculator Tab
    @FXML private TextField gstAmountField;
    @FXML private ComboBox<String> gstRateComboBox;
    @FXML private Label gstResultLabel;
    
    // Deadline Monitoring Tab
    @FXML private TableView<TaxDeadline> deadlinesTableView;
    @FXML private Label nextDeadlineLabel;
    @FXML private Label daysRemainingLabel;
    
    // TDS Tracking Tab
    @FXML private TableView<TDSRecord> tdsTableView;
    @FXML private TextField tdsSearchField;
    @FXML private ComboBox<String> tdsStatusFilter;
    
    // GST Returns Tab
    @FXML private TableView<GSTReturn> gstReturnsTableView;
    @FXML private ComboBox<String> returnStatusFilter;
    
    private InvoiceDAO invoiceDAO;
    private ObservableList<Invoice> invoices;

    @FXML
    public void initialize() {
        invoiceDAO = new InvoiceDAO();
        invoices = FXCollections.observableArrayList();
        
        setupGSTCalculatorTab();
        setupDeadlineMonitoringTab();
        setupTDSTrackingTab();
        setupGSTReturnsTab();
        loadTaxData();
    }

    private void setupGSTCalculatorTab() {
        // Setup GST rate combo box
        gstRateComboBox.setItems(FXCollections.observableArrayList(
            "5%", "12%", "16%", "20%", "28%"
        ));
        gstRateComboBox.setValue("16%");

        // Add listener for real-time calculation
        gstAmountField.textProperty().addListener((obs, oldVal, newVal) -> calculateGST());
        gstRateComboBox.valueProperty().addListener((obs, oldVal, newVal) -> calculateGST());
    }

    private void calculateGST() {
        try {
            double amount = Double.parseDouble(gstAmountField.getText());
            String rateStr = gstRateComboBox.getValue().replaceAll("%", "");
            double rate = Double.parseDouble(rateStr);
            double gstAmount = amount * (rate / 100.0);
            double total = amount + gstAmount;
            gstResultLabel.setText(String.format(
                "GST: KSH %.2f | Total: KSH %.2f",
                gstAmount, total
            ));
        } catch (NumberFormatException e) {
            gstResultLabel.setText("Enter a valid amount");
        }
    }

    private void setupDeadlineMonitoringTab() {
        // Mock data for tax deadlines
        ObservableList<TaxDeadline> deadlines = FXCollections.observableArrayList(
            new TaxDeadline("GST Filing - May 2024", LocalDate.of(2024, 6, 10), "Pending"),
            new TaxDeadline("GST Filing - June 2024", LocalDate.of(2024, 7, 10), "Pending"),
            new TaxDeadline("Annual Tax Return 2024", LocalDate.of(2024, 8, 31), "Pending"),
            new TaxDeadline("TDS Deposit - May 2024", LocalDate.of(2024, 6, 7), "Completed")
        );

        TableColumn<TaxDeadline, String> nameCol = new TableColumn<>("Deadline Name");
        nameCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
            cellData.getValue().getName()
        ));

        TableColumn<TaxDeadline, String> dateCol = new TableColumn<>("Due Date");
        dateCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
            cellData.getValue().getDueDate().toString()
        ));

        TableColumn<TaxDeadline, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
            cellData.getValue().getStatus()
        ));

        deadlinesTableView.getColumns().setAll(nameCol, dateCol, statusCol);
        deadlinesTableView.setItems(deadlines);

        // Update next deadline
        if (!deadlines.isEmpty()) {
            TaxDeadline nextDeadline = deadlines.get(0);
            nextDeadlineLabel.setText(nextDeadline.getName());
            long daysRemaining = java.time.temporal.ChronoUnit.DAYS.between(
                LocalDate.now(), 
                nextDeadline.getDueDate()
            );
            daysRemainingLabel.setText(daysRemaining + " days remaining");
        }
    }

    private void setupTDSTrackingTab() {
        // Mock TDS records
        ObservableList<TDSRecord> tdsRecords = FXCollections.observableArrayList(
            new TDSRecord(1, "INV-001", 5000, 500, "2024-05-15", "Deposited"),
            new TDSRecord(2, "INV-002", 8000, 800, "2024-06-10", "Pending"),
            new TDSRecord(3, "INV-003", 12000, 1200, "2024-06-20", "Pending"),
            new TDSRecord(4, "INV-004", 3500, 350, "2024-07-01", "Filed")
        );

        TableColumn<TDSRecord, Integer> idCol = new TableColumn<>("Record ID");
        idCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(
            cellData.getValue().getId()
        ));

        TableColumn<TDSRecord, String> invoiceCol = new TableColumn<>("Invoice #");
        invoiceCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
            cellData.getValue().getInvoiceNumber()
        ));

        TableColumn<TDSRecord, Double> amountCol = new TableColumn<>("Amount (KSH)");
        amountCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(
            cellData.getValue().getAmount()
        ));

        TableColumn<TDSRecord, Double> tdsCol = new TableColumn<>("TDS 10% (KSH)");
        tdsCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(
            cellData.getValue().getTdsAmount()
        ));

        TableColumn<TDSRecord, String> dateCol = new TableColumn<>("Transaction Date");
        dateCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
            cellData.getValue().getTransactionDate()
        ));

        TableColumn<TDSRecord, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
            cellData.getValue().getStatus()
        ));

        tdsTableView.getColumns().setAll(idCol, invoiceCol, amountCol, tdsCol, dateCol, statusCol);
        tdsTableView.setItems(tdsRecords);

        // Setup filters
        tdsStatusFilter.setItems(FXCollections.observableArrayList(
            "All", "Pending", "Deposited", "Filed"
        ));
        tdsStatusFilter.setValue("All");
    }

    private void setupGSTReturnsTab() {
        // Mock GST returns
        ObservableList<GSTReturn> gstReturns = FXCollections.observableArrayList(
            new GSTReturn(1, "GST-2024-05", "May 2024", 25000, 4000, "Filed"),
            new GSTReturn(2, "GST-2024-06", "June 2024", 32000, 5120, "Pending"),
            new GSTReturn(3, "GST-2024-07", "July 2024", 18000, 2880, "Pending")
        );

        TableColumn<GSTReturn, Integer> idCol = new TableColumn<>("Return ID");
        idCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(
            cellData.getValue().getId()
        ));

        TableColumn<GSTReturn, String> returnNoCol = new TableColumn<>("Return Number");
        returnNoCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
            cellData.getValue().getReturnNumber()
        ));

        TableColumn<GSTReturn, String> periodCol = new TableColumn<>("Tax Period");
        periodCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
            cellData.getValue().getTaxPeriod()
        ));

        TableColumn<GSTReturn, Double> turnoverCol = new TableColumn<>("Turnover (KSH)");
        turnoverCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(
            cellData.getValue().getTurnover()
        ));

        TableColumn<GSTReturn, Double> gstCol = new TableColumn<>("GST Amount (KSH)");
        gstCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(
            cellData.getValue().getGstAmount()
        ));

        TableColumn<GSTReturn, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
            cellData.getValue().getStatus()
        ));

        gstReturnsTableView.getColumns().setAll(idCol, returnNoCol, periodCol, turnoverCol, gstCol, statusCol);
        gstReturnsTableView.setItems(gstReturns);

        // Setup filter
        returnStatusFilter.setItems(FXCollections.observableArrayList(
            "All", "Filed", "Pending", "Rejected"
        ));
        returnStatusFilter.setValue("All");
    }

    private void loadTaxData() {
        // Load data from database or mock services
        try {
            invoices = FXCollections.observableArrayList(invoiceDAO.findAll());
        } catch (Exception e) {
            System.out.println("Error loading tax data: " + e.getMessage());
        }
    }

    @FXML
    private void handleDownloadTemplate() {
        System.out.println("Downloading GST return template...");
        // Placeholder for download functionality
    }

    @FXML
    private void handleUploadReturn() {
        System.out.println("Opening file chooser to upload GST return...");
        // Placeholder for file upload functionality
    }

    @FXML
    private void handleViewDeadlineDetails() {
        TaxDeadline selected = deadlinesTableView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            System.out.println("Viewing details for: " + selected.getName());
            // Placeholder for detailed view
        }
    }

    // Inner classes for data models
    public static class TaxDeadline {
        private String name;
        private LocalDate dueDate;
        private String status;

        public TaxDeadline(String name, LocalDate dueDate, String status) {
            this.name = name;
            this.dueDate = dueDate;
            this.status = status;
        }

        public String getName() { return name; }
        public LocalDate getDueDate() { return dueDate; }
        public String getStatus() { return status; }
    }

    public static class TDSRecord {
        private int id;
        private String invoiceNumber;
        private double amount;
        private double tdsAmount;
        private String transactionDate;
        private String status;

        public TDSRecord(int id, String invoiceNumber, double amount, double tdsAmount, 
                        String transactionDate, String status) {
            this.id = id;
            this.invoiceNumber = invoiceNumber;
            this.amount = amount;
            this.tdsAmount = tdsAmount;
            this.transactionDate = transactionDate;
            this.status = status;
        }

        public int getId() { return id; }
        public String getInvoiceNumber() { return invoiceNumber; }
        public double getAmount() { return amount; }
        public double getTdsAmount() { return tdsAmount; }
        public String getTransactionDate() { return transactionDate; }
        public String getStatus() { return status; }
    }

    public static class GSTReturn {
        private int id;
        private String returnNumber;
        private String taxPeriod;
        private double turnover;
        private double gstAmount;
        private String status;

        public GSTReturn(int id, String returnNumber, String taxPeriod, double turnover, 
                        double gstAmount, String status) {
            this.id = id;
            this.returnNumber = returnNumber;
            this.taxPeriod = taxPeriod;
            this.turnover = turnover;
            this.gstAmount = gstAmount;
            this.status = status;
        }

        public int getId() { return id; }
        public String getReturnNumber() { return returnNumber; }
        public String getTaxPeriod() { return taxPeriod; }
        public double getTurnover() { return turnover; }
        public double getGstAmount() { return gstAmount; }
        public String getStatus() { return status; }
    }
}
