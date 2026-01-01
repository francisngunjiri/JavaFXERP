package com.erpsystem.javafx.dialog;

import com.erpsystem.javafx.dao.CustomerDAO;
import com.erpsystem.javafx.dao.InvoiceDAO;
import com.erpsystem.javafx.dao.ProductDAO;
import com.erpsystem.javafx.model.Customer;
import com.erpsystem.javafx.model.Invoice;
import com.erpsystem.javafx.model.Product;
import com.erpsystem.javafx.util.CurrencyFormatter;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Dialog for creating quick invoices
 */
public class AddInvoiceDialog extends Dialog<Invoice> {
    private ComboBox<Customer> customerComboBox;
    private ComboBox<Product> productComboBox;
    private TextField quantityField;
    private Label totalLabel;
    private TextArea itemsTextArea;
    private CustomerDAO customerDAO = new CustomerDAO();
    private ProductDAO productDAO = new ProductDAO();
    private InvoiceDAO invoiceDAO = new InvoiceDAO();
    private Invoice invoice;
    private double subtotal = 0;

    public AddInvoiceDialog() {
        setTitle("Create Quick Invoice");
        setHeaderText("Create a new invoice in seconds");

        VBox content = createInvoiceForm();
        getDialogPane().setContent(content);
        getDialogPane().setPrefWidth(600);
        getDialogPane().setPrefHeight(500);

        // Add buttons
        ButtonType createButtonType = new ButtonType("Create Invoice", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButtonType = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        getDialogPane().getButtonTypes().addAll(createButtonType, cancelButtonType);

        // Handle creation
        setResultConverter(dialogButton -> {
            if (dialogButton == createButtonType) {
                return createInvoice();
            }
            return null;
        });
    }

    private VBox createInvoiceForm() {
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));

        // Customer Selection
        GridPane customerGrid = new GridPane();
        customerGrid.setHgap(10);
        customerGrid.setVgap(10);
        Label customerLabel = new Label("Customer:");
        customerComboBox = new ComboBox<>();
        customerComboBox.setPrefWidth(250);
        try {
            List<Customer> customers = customerDAO.findAll();
            customerComboBox.getItems().addAll(customers);
            if (!customers.isEmpty()) {
                customerComboBox.getSelectionModel().selectFirst();
            }
        } catch (SQLException e) {
            System.err.println("[Dialog] Error loading customers: " + e.getMessage());
        }
        customerGrid.add(customerLabel, 0, 0);
        customerGrid.add(customerComboBox, 1, 0);
        root.getChildren().add(customerGrid);

        // Products and Items
        VBox itemsBox = new VBox(10);
        itemsBox.setStyle("-fx-border-color: #e0e0e0; -fx-border-radius: 4; -fx-padding: 10; -fx-background-color: #f9f9f9;");
        Label itemsLabel = new Label("Add Items:");
        itemsLabel.setStyle("-fx-font-weight: bold;");

        GridPane productGrid = new GridPane();
        productGrid.setHgap(10);
        productGrid.setVgap(10);

        Label productLabel = new Label("Product:");
        productComboBox = new ComboBox<>();
        productComboBox.setPrefWidth(200);
        try {
            List<Product> products = productDAO.findAll();
            productComboBox.getItems().addAll(products);
        } catch (SQLException e) {
            System.err.println("[Dialog] Error loading products: " + e.getMessage());
        }

        Label quantityLabel = new Label("Quantity:");
        quantityField = new TextField();
        quantityField.setPromptText("1");
        quantityField.setPrefWidth(80);

        Button addItemButton = new Button("Add Item");
        addItemButton.setOnAction(e -> addItemToInvoice());

        productGrid.add(productLabel, 0, 0);
        productGrid.add(productComboBox, 1, 0);
        productGrid.add(quantityLabel, 2, 0);
        productGrid.add(quantityField, 3, 0);
        productGrid.add(addItemButton, 4, 0);

        itemsTextArea = new TextArea();
        itemsTextArea.setWrapText(true);
        itemsTextArea.setPrefRowCount(6);
        itemsTextArea.setEditable(false);
        itemsTextArea.setStyle("-fx-control-inner-background: white;");

        itemsBox.getChildren().addAll(itemsLabel, productGrid, new Label("Items:"), itemsTextArea);
        root.getChildren().add(itemsBox);

        // Total Section
        HBox totalBox = new HBox(20);
        totalBox.setPadding(new Insets(10));
        totalBox.setStyle("-fx-border-color: #27ae60; -fx-border-width: 2; -fx-border-radius: 4; -fx-background-color: #f0f9f0;");
        totalBox.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);

        Label totalTextLabel = new Label("Total Amount:");
        totalTextLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold;");
        totalLabel = new Label(CurrencyFormatter.format(0));
        totalLabel.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: #27ae60;");

        totalBox.getChildren().addAll(totalTextLabel, totalLabel);
        root.getChildren().add(totalBox);

        return root;
    }

    private void addItemToInvoice() {
        try {
            Product selectedProduct = productComboBox.getSelectionModel().getSelectedItem();
            if (selectedProduct == null) {
                showError("Please select a product");
                return;
            }

            int quantity = 1;
            try {
                quantity = Integer.parseInt(quantityField.getText().trim());
            } catch (NumberFormatException e) {
                showError("Quantity must be a valid integer");
                return;
            }

            if (quantity <= 0) {
                showError("Quantity must be greater than 0");
                return;
            }

            double lineTotal = selectedProduct.getPrice() * quantity;
            subtotal += lineTotal;

            String itemLine = String.format("%s x%d @ %s = %s\n",
                selectedProduct.getName(),
                quantity,
                CurrencyFormatter.format(selectedProduct.getPrice()),
                CurrencyFormatter.format(lineTotal)
            );

            itemsTextArea.appendText(itemLine);
            totalLabel.setText(CurrencyFormatter.format(subtotal));

            // Clear fields
            quantityField.clear();
            productComboBox.getSelectionModel().clearSelection();

        } catch (Exception e) {
            showError("Error adding item: " + e.getMessage());
        }
    }

    private Invoice createInvoice() {
        try {
            if (itemsTextArea.getText().isEmpty()) {
                showError("Add at least one item to the invoice");
                return null;
            }

            Customer customer = customerComboBox.getSelectionModel().getSelectedItem();
            if (customer == null) {
                showError("Please select a customer");
                return null;
            }

            // Create invoice
            invoice = new Invoice();
            invoice.setInvoiceNumber("INV-" + System.currentTimeMillis());
            invoice.setCustomerId(customer.getId());
            invoice.setCustomerName(customer.getName());
            invoice.setInvoiceDate(LocalDateTime.now());
            invoice.setDueDate(LocalDateTime.now().plus(30, ChronoUnit.DAYS));
            invoice.setSubtotal(subtotal);
            invoice.setTaxAmount(subtotal * 0.16); // 16% GST
            invoice.setTotal(subtotal + (subtotal * 0.16));
            invoice.setStatus("pending");
            invoice.setCreatedAt(LocalDateTime.now());
            invoice.setUpdatedAt(LocalDateTime.now());

            invoiceDAO.save(invoice);
            System.out.println("[Dialog] Invoice created: " + invoice.getInvoiceNumber());
            return invoice;
        } catch (SQLException e) {
            showError("Database error: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
