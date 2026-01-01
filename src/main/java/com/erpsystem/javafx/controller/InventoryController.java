package com.erpsystem.javafx.controller;

import com.erpsystem.javafx.dao.ProductDAO;
import com.erpsystem.javafx.dao.SupplierDAO;
import com.erpsystem.javafx.model.Product;
import com.erpsystem.javafx.model.Supplier;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;
import com.erpsystem.javafx.dialog.AddProductDialog;

public class InventoryController implements Initializable {

    @FXML
    private Label totalProductsLabel;
    @FXML
    private Label lowStockLabel;
    @FXML
    private Label outOfStockLabel;
    @FXML
    private Label pendingOrdersLabel;

    @FXML
    private TextField productSearchField;
    @FXML
    private ComboBox<String> categoryFilter;

    @FXML
    private TableView<Product> productsTableView;
    @FXML
    private TableView<Object> ordersTableView;
    @FXML
    private TableView<Supplier> suppliersTableView;

    private ProductDAO productDAO;
    private SupplierDAO supplierDAO;
    private ObservableList<Product> productsList;
    private ObservableList<Supplier> suppliersList;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        System.out.println("Initializing InventoryController");
        try {
            productDAO = new ProductDAO();
            supplierDAO = new SupplierDAO();
            
            setupProductsTable();
            setupSuppliersTable();
            setupFilters();
            loadInventoryData();
            
        } catch (Exception e) {
            System.err.println("Error initializing InventoryController: " + e.getMessage());
            e.printStackTrace();
            showError("Failed to initialize inventory", e.getMessage());
        }
    }

    private void setupProductsTable() {
        
        // Configure columns with PropertyValueFactory
        TableColumn<Product, Integer> idCol = (TableColumn<Product, Integer>) productsTableView.getColumns().get(0);
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Product, String> nameCol = (TableColumn<Product, String>) productsTableView.getColumns().get(1);
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Product, String> skuCol = (TableColumn<Product, String>) productsTableView.getColumns().get(2);
        skuCol.setCellValueFactory(new PropertyValueFactory<>("sku"));

        TableColumn<Product, String> categoryCol = (TableColumn<Product, String>) productsTableView.getColumns().get(3);
        categoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));

        TableColumn<Product, Integer> stockCol = (TableColumn<Product, Integer>) productsTableView.getColumns().get(4);
        stockCol.setCellValueFactory(new PropertyValueFactory<>("currentStock"));

        TableColumn<Product, String> minMaxCol = (TableColumn<Product, String>) productsTableView.getColumns().get(5);
        minMaxCol.setCellValueFactory(cellData -> {
            Product product = cellData.getValue();
            String minMax = product.getMinStock() + "/" + product.getMaxStock();
            return new javafx.beans.property.SimpleStringProperty(minMax);
        });

        TableColumn<Product, Double> priceCol = (TableColumn<Product, Double>) productsTableView.getColumns().get(6);
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        priceCol.setCellFactory(column -> new TableCell<Product, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("KSH %.2f", item));
                }
            }
        });

        // Status column with color coding
        TableColumn<Product, String> statusCol = (TableColumn<Product, String>) productsTableView.getColumns().get(7);
        statusCol.setCellValueFactory(cellData -> {
            Product product = cellData.getValue();
            String status = getStockStatus(product);
            return new javafx.beans.property.SimpleStringProperty(status);
        });
        statusCol.setCellFactory(column -> new TableCell<Product, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if (item.contains("Out")) {
                        setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                    } else if (item.contains("Low")) {
                        setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                    }
                }
            }
        });

        // Supplier column
        TableColumn<Product, String> supplierCol = (TableColumn<Product, String>) productsTableView.getColumns().get(8);
        supplierCol.setCellValueFactory(cellData -> {
            // In real implementation, would join with supplier table
            return new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getSupplierId() > 0 ? "Supplier #" + cellData.getValue().getSupplierId() : "N/A"
            );
        });
    }

    private void setupSuppliersTable() {
        
        TableColumn<Supplier, Integer> idCol = (TableColumn<Supplier, Integer>) suppliersTableView.getColumns().get(0);
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Supplier, String> nameCol = (TableColumn<Supplier, String>) suppliersTableView.getColumns().get(1);
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Supplier, String> contactCol = (TableColumn<Supplier, String>) suppliersTableView.getColumns().get(2);
        contactCol.setCellValueFactory(new PropertyValueFactory<>("contactPerson"));

        TableColumn<Supplier, String> emailCol = (TableColumn<Supplier, String>) suppliersTableView.getColumns().get(3);
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));

        TableColumn<Supplier, String> phoneCol = (TableColumn<Supplier, String>) suppliersTableView.getColumns().get(4);
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));

        TableColumn<Supplier, String> statusCol = (TableColumn<Supplier, String>) suppliersTableView.getColumns().get(5);
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setCellFactory(column -> new TableCell<Supplier, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if ("active".equals(item)) {
                        setStyle("-fx-text-fill: #27ae60;");
                    } else {
                        setStyle("-fx-text-fill: #7f8c8d;");
                    }
                }
            }
        });
    }

    private void setupFilters() {
        // Setup category filter
        categoryFilter.setItems(FXCollections.observableArrayList(
            "All Categories", "Electronics", "Furniture", "Supplies", "Other"
        ));
        categoryFilter.setValue("All Categories");

        // Product search
        productSearchField.setOnKeyReleased(event -> filterProducts());
        categoryFilter.setOnAction(event -> filterProducts());
    }

    private void loadInventoryData() {
        try {
            // Load products
            List<Product> products = productDAO.findAll();
            productsList = FXCollections.observableArrayList(products);
            productsTableView.setItems(productsList);

            // Load suppliers
            List<Supplier> suppliers = supplierDAO.findAll();
            suppliersList = FXCollections.observableArrayList(suppliers);
            suppliersTableView.setItems(suppliersList);

            updateStatistics();
            System.out.println("Inventory data loaded: " + products.size() + " products, " + suppliers.size() + " suppliers");

        } catch (SQLException e) {
            System.err.println("Error loading inventory data: " + e.getMessage());
            e.printStackTrace();
            showError("Failed to load inventory", e.getMessage());
        }
    }

    private void updateStatistics() {
        if (productsList == null) return;

        int total = productsList.size();
        long lowStock = productsList.stream()
            .filter(p -> p.getCurrentStock() > 0 && p.getCurrentStock() <= p.getMinStock())
            .count();
        long outOfStock = productsList.stream()
            .filter(p -> p.getCurrentStock() == 0)
            .count();

        totalProductsLabel.setText(String.valueOf(total));
        lowStockLabel.setText(String.valueOf(lowStock));
        outOfStockLabel.setText(String.valueOf(outOfStock));
        pendingOrdersLabel.setText("3"); // TODO: Load from orders table

        System.out.println("Inventory stats - Total: " + total + ", Low: " + lowStock + ", Out: " + outOfStock);
    }

    private String getStockStatus(Product product) {
        if (product.getCurrentStock() == 0) {
            return "🔴 Out of Stock";
        } else if (product.getCurrentStock() <= product.getMinStock()) {
            return "🟡 Low Stock";
        } else if (product.getCurrentStock() >= product.getMaxStock()) {
            return "🟢 Optimal";
        } else {
            return "🟢 In Stock";
        }
    }

    private void filterProducts() {
        String searchText = productSearchField.getText().toLowerCase();
        String selectedCategory = categoryFilter.getValue();

        ObservableList<Product> filteredList = productsList.stream()
            .filter(p -> p.getName().toLowerCase().contains(searchText) ||
                        p.getSku().toLowerCase().contains(searchText))
            .filter(p -> selectedCategory.equals("All Categories") || p.getCategory().equals(selectedCategory))
            .collect(Collectors.toCollection(FXCollections::observableArrayList));

        productsTableView.setItems(filteredList);
        System.out.println("Products filtered: " + filteredList.size() + " results");
    }

    @FXML
    private void handleAddProduct() {
        System.out.println("Add Product clicked");
        try {
            AddProductDialog dialog = new AddProductDialog();
            Product created = dialog.showAndWait().orElse(null);
            if (created != null) {
                // Refresh products list
                if (productsList != null) {
                    productsList.add(created);
                    productsTableView.setItems(productsList);
                    updateStatistics();
                } else {
                    loadInventoryData();
                }
                showInfo("Product Created", "Product '" + created.getName() + "' was added successfully.");
            }
        } catch (Exception e) {
            System.err.println("Error adding product: " + e.getMessage());
            showError("Failed to add product", e.getMessage());
        }
    }

    @FXML
    private void handleAddSupplier() {
        System.out.println("Add Supplier clicked");
        showInfo("Add Supplier", "Supplier form not yet implemented.\nWill open dialog for adding new supplier.");
        // TODO: Implement AddSupplierDialog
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
}
