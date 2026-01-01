package com.erpsystem.javafx.controller;

import com.erpsystem.javafx.dao.InvoiceDAO;
import com.erpsystem.javafx.dao.LedgerEntryDAO;
import com.erpsystem.javafx.model.Invoice;
import com.erpsystem.javafx.model.LedgerEntry;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

public class AccountingController implements Initializable {

    @FXML private TabPane accountingTabPane;
    
    // Ledger Tab
    @FXML private TextField ledgerSearchField;
    @FXML private DatePicker ledgerStartDate;
    @FXML private DatePicker ledgerEndDate;
    @FXML private ComboBox<String> ledgerAccountFilter;
    @FXML private TableView<LedgerEntryRecord> ledgerTableView;
    
    // GST Invoices Tab
    @FXML private TableView<Invoice> gstInvoicesTableView;
    @FXML private ComboBox<String> gstStatusFilter;
    
    // Reports Tab
    @FXML private Label profitLossLabel;
    @FXML private Label balanceSheetLabel;
    @FXML private Label cashFlowLabel;
    @FXML private Label gstSummaryLabel;
    
    // Chart of Accounts Tab
    @FXML private TableView<String> chartOfAccountsTableView;
    @FXML private TextField accountNameField;
    @FXML private Button addAccountButton;

    private InvoiceDAO invoiceDAO;
    private LedgerEntryDAO ledgerEntryDAO;
    private ObservableList<Invoice> invoiceList;
    private ObservableList<Invoice> gstInvoiceList;
    private ObservableList<LedgerEntryRecord> ledgerEntryList;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        System.out.println("Initializing AccountingController");
        try {
            invoiceDAO = new InvoiceDAO();
            ledgerEntryDAO = new LedgerEntryDAO();
            setupLedgerTab();
            setupGSTTab();
            setupReportsTab();
            setupChartOfAccountsTab();
            loadAccountingData();
        } catch (Exception e) {
            System.err.println("Error initializing AccountingController: " + e.getMessage());
            e.printStackTrace();
            showError("Failed to initialize accounting", e.getMessage());
        }
    }

    private void setupLedgerTab() {
        ledgerEntryList = FXCollections.observableArrayList();

        // Configure ledger table columns
        TableColumn<LedgerEntryRecord, String> numberCol = new TableColumn<>("Entry #");
        numberCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getEntryNumber()));

        TableColumn<LedgerEntryRecord, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getDate()));

        TableColumn<LedgerEntryRecord, String> accountCol = new TableColumn<>("Account");
        accountCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getAccount()));

        TableColumn<LedgerEntryRecord, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getDescription()));

        TableColumn<LedgerEntryRecord, Double> debitCol = new TableColumn<>("Debit (KSH)");
        debitCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getDebitAmount()));
        debitCol.setCellFactory(column -> new TableCell<LedgerEntryRecord, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null || item == 0 ? "-" : String.format("%.2f", item));
            }
        });

        TableColumn<LedgerEntryRecord, Double> creditCol = new TableColumn<>("Credit (KSH)");
        creditCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getCreditAmount()));
        creditCol.setCellFactory(column -> new TableCell<LedgerEntryRecord, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null || item == 0 ? "-" : String.format("%.2f", item));
            }
        });

        TableColumn<LedgerEntryRecord, String> refCol = new TableColumn<>("Reference");
        refCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getReference()));

        ledgerTableView.getColumns().setAll(numberCol, dateCol, accountCol, descCol, debitCol, creditCol, refCol);
        ledgerTableView.setItems(ledgerEntryList);

        // Setup filters
        if (ledgerStartDate != null) ledgerStartDate.setValue(LocalDate.now().minusMonths(1));
        if (ledgerEndDate != null) ledgerEndDate.setValue(LocalDate.now());

        if (ledgerAccountFilter != null) {
            ledgerAccountFilter.setItems(FXCollections.observableArrayList(
                "All", "Assets", "Liabilities", "Equity", "Revenue", "Expenses"
            ));
            ledgerAccountFilter.setValue("All");
            ledgerAccountFilter.setOnAction(event -> filterLedger());
        }

        if (ledgerSearchField != null) {
            ledgerSearchField.setOnKeyReleased(event -> filterLedger());
        }
    }

    private void setupGSTTab() {
        // Configure GST invoices table
        TableColumn<Invoice, Integer> idCol = (TableColumn<Invoice, Integer>) gstInvoicesTableView.getColumns().get(0);
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Invoice, String> invoiceNumCol = (TableColumn<Invoice, String>) gstInvoicesTableView.getColumns().get(1);
        invoiceNumCol.setCellValueFactory(cellData -> {
            Invoice inv = cellData.getValue();
            return new javafx.beans.property.SimpleStringProperty("INV-" + inv.getId());
        });

        TableColumn<Invoice, Double> amountCol = (TableColumn<Invoice, Double>) gstInvoicesTableView.getColumns().get(2);
        amountCol.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        amountCol.setCellFactory(column -> new TableCell<Invoice, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "-" : String.format("KSH %.2f", item));
            }
        });

        TableColumn<Invoice, Double> gstCol = (TableColumn<Invoice, Double>) gstInvoicesTableView.getColumns().get(3);
        gstCol.setCellValueFactory(cellData -> {
            Invoice inv = cellData.getValue();
            double gst = inv.getTotal() * 0.16; // 16% GST
            return new javafx.beans.property.SimpleObjectProperty<>(gst);
        });
        gstCol.setCellFactory(column -> new TableCell<Invoice, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "-" : String.format("KSH %.2f", item));
            }
        });

        TableColumn<Invoice, String> statusCol = (TableColumn<Invoice, String>) gstInvoicesTableView.getColumns().get(4);
        statusCol.setCellValueFactory(cellData -> {
            Invoice inv = cellData.getValue();
            return new javafx.beans.property.SimpleStringProperty(
                inv.getStatus() != null ? inv.getStatus() : "pending"
            );
        });
        statusCol.setCellFactory(column -> new TableCell<Invoice, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if ("paid".equals(item)) {
                        setStyle("-fx-text-fill: #27ae60;");
                    } else if ("pending".equals(item)) {
                        setStyle("-fx-text-fill: #f39c12;");
                    } else {
                        setStyle("-fx-text-fill: #e74c3c;");
                    }
                }
            }
        });

        // Setup GST status filter
        gstStatusFilter.setItems(FXCollections.observableArrayList("All", "pending", "filed", "paid"));
        gstStatusFilter.setValue("All");
        gstStatusFilter.setOnAction(event -> filterGSTInvoices());
    }

    private void setupReportsTab() {
        // Initialize report cards with sample data
        profitLossLabel.setText("KSH 125,450.00\n↑ 12% from last month");
        balanceSheetLabel.setText("Assets: KSH 580,000\nLiabilities: KSH 120,000");
        cashFlowLabel.setText("Inflows: KSH 250,000\nOutflows: KSH 95,000");
        gstSummaryLabel.setText("Total GST: KSH 45,250\nDue: KSH 12,500");

        // Add styling to report labels
        profitLossLabel.setStyle("-fx-font-size: 14; -fx-text-fill: #27ae60; -fx-font-weight: bold;");
        balanceSheetLabel.setStyle("-fx-font-size: 14; -fx-text-fill: #3498db; -fx-font-weight: bold;");
        cashFlowLabel.setStyle("-fx-font-size: 14; -fx-text-fill: #9b59b6; -fx-font-weight: bold;");
        gstSummaryLabel.setStyle("-fx-font-size: 14; -fx-text-fill: #e74c3c; -fx-font-weight: bold;");
    }

    private void setupChartOfAccountsTab() {
        // Configure chart of accounts table
        TableColumn<String, String> accountCol = (TableColumn<String, String>) chartOfAccountsTableView.getColumns().get(0);
        accountCol.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue())
        );

        // Setup add account button
        addAccountButton.setOnAction(event -> handleAddAccount());
    }

    private void loadAccountingData() {
        try {
            // Load ledger entries
            List<LedgerEntry> entries = ledgerEntryDAO.findAll();
            ledgerEntryList.clear();
            for (LedgerEntry entry : entries) {
                ledgerEntryList.add(new LedgerEntryRecord(
                    entry.getEntryNumber(),
                    entry.getEntryDate().toLocalDate().toString(),
                    entry.getAccount(),
                    entry.getDescription(),
                    entry.getDebitAmount(),
                    entry.getCreditAmount(),
                    entry.getReferenceDocument()
                ));
            }
            System.out.println("Ledger entries loaded: " + entries.size());

            // Load invoices for ledger and GST tabs
            List<Invoice> invoices = invoiceDAO.findAll();
            invoiceList = FXCollections.observableArrayList(invoices);
            
            // GST invoices
            gstInvoiceList = FXCollections.observableArrayList(invoices);
            gstInvoicesTableView.setItems(gstInvoiceList);

            System.out.println("Accounting data loaded: " + invoices.size() + " invoices");
        } catch (Exception e) {
            System.err.println("Error loading accounting data: " + e.getMessage());
            e.printStackTrace();
            showError("Failed to load accounting data", e.getMessage());
        }
    }

    private void filterLedger() {
        try {
            String searchText = (ledgerSearchField != null) ? ledgerSearchField.getText().toLowerCase() : "";
            String selectedAccount = (ledgerAccountFilter != null) ? ledgerAccountFilter.getValue() : "All";
            
            ObservableList<LedgerEntryRecord> filteredList = ledgerEntryList.filtered(record -> {
                boolean matchesSearch = searchText.isEmpty() || 
                    record.getEntryNumber().toLowerCase().contains(searchText) ||
                    record.getDescription().toLowerCase().contains(searchText);
                
                boolean matchesAccount = "All".equals(selectedAccount) || 
                    record.getAccount().equals(selectedAccount);
                
                return matchesSearch && matchesAccount;
            });
            
            ledgerTableView.setItems(filteredList);
        } catch (Exception e) {
            System.err.println("Error filtering ledger: " + e.getMessage());
        }
    }

    private void filterGSTInvoices() {
        String selectedStatus = gstStatusFilter.getValue();
        ObservableList<Invoice> filteredList;
        
        if ("All".equals(selectedStatus)) {
            filteredList = gstInvoiceList;
        } else {
            filteredList = gstInvoiceList.filtered(invoice ->
                selectedStatus.equals(invoice.getStatus())
            );
        }
        gstInvoicesTableView.setItems(filteredList);
    }

    @FXML
    private void handleAddAccount() {
        System.out.println("Add Account clicked");
        String accountName = accountNameField.getText();
        
        if (accountName == null || accountName.trim().isEmpty()) {
            showError("Validation Error", "Please enter an account name");
            return;
        }
        
        // TODO: Implement add account logic
        showInfo("Add Account", "Account '" + accountName + "' will be added to the chart of accounts");
        accountNameField.clear();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Inner classes
    public static class LedgerEntryRecord {
        private String entryNumber;
        private String date;
        private String account;
        private String description;
        private double debitAmount;
        private double creditAmount;
        private String reference;

        public LedgerEntryRecord(String entryNumber, String date, String account, String description, 
                                 double debitAmount, double creditAmount, String reference) {
            this.entryNumber = entryNumber;
            this.date = date;
            this.account = account;
            this.description = description;
            this.debitAmount = debitAmount;
            this.creditAmount = creditAmount;
            this.reference = reference;
        }

        public String getEntryNumber() { return entryNumber; }
        public String getDate() { return date; }
        public String getAccount() { return account; }
        public String getDescription() { return description; }
        public double getDebitAmount() { return debitAmount; }
        public double getCreditAmount() { return creditAmount; }
        public String getReference() { return reference; }
    }
}
