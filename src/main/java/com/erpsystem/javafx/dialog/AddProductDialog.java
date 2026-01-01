package com.erpsystem.javafx.dialog;

import com.erpsystem.javafx.dao.ProductDAO;
import com.erpsystem.javafx.model.Product;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.sql.SQLException;
import java.time.LocalDateTime;

/**
 * Dialog for adding/editing products
 */
public class AddProductDialog extends Dialog<Product> {
    private TextField productNameField;
    private TextField skuField;
    private TextField categoryField;
    private TextField priceField;
    private TextField stockField;
    private TextField minStockField;
    private TextField maxStockField;
    private ProductDAO productDAO = new ProductDAO();
    private Product product;
    private boolean isEdit = false;

    public AddProductDialog() {
        this(null);
    }

    public AddProductDialog(Product productToEdit) {
        this.product = productToEdit;
        this.isEdit = (productToEdit != null);

        setTitle(isEdit ? "Edit Product" : "Add Product");
        setHeaderText(isEdit ? "Update product details" : "Create a new product");

        // Create dialog content
        GridPane grid = createFormGrid();

        // Pre-fill if editing
        if (isEdit && product != null) {
            productNameField.setText(product.getName());
            skuField.setText(product.getSku());
            categoryField.setText(product.getCategory());
            priceField.setText(String.valueOf(product.getPrice()));
            stockField.setText(String.valueOf(product.getCurrentStock()));
            minStockField.setText(String.valueOf(product.getMinStock()));
            maxStockField.setText(String.valueOf(product.getMaxStock()));
        }

        getDialogPane().setContent(grid);
        getDialogPane().setPrefWidth(500);

        // Add buttons
        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButtonType = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        getDialogPane().getButtonTypes().addAll(saveButtonType, cancelButtonType);

        // Handle save
        setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                return saveProduct();
            }
            return null;
        });
    }

    private GridPane createFormGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        // Product Name
        Label nameLabel = new Label("Product Name:");
        productNameField = new TextField();
        productNameField.setPromptText("e.g., Laptop");
        grid.add(nameLabel, 0, 0);
        grid.add(productNameField, 1, 0);

        // SKU
        Label skuLabel = new Label("SKU:");
        skuField = new TextField();
        skuField.setPromptText("e.g., PROD-001");
        grid.add(skuLabel, 0, 1);
        grid.add(skuField, 1, 1);

        // Category
        Label categoryLabel = new Label("Category:");
        categoryField = new TextField();
        categoryField.setPromptText("e.g., Electronics");
        grid.add(categoryLabel, 0, 2);
        grid.add(categoryField, 1, 2);

        // Price
        Label priceLabel = new Label("Unit Price (KSH):");
        priceField = new TextField();
        priceField.setPromptText("0.00");
        grid.add(priceLabel, 0, 3);
        grid.add(priceField, 1, 3);

        // Current Stock
        Label stockLabel = new Label("Current Stock:");
        stockField = new TextField();
        stockField.setPromptText("0");
        grid.add(stockLabel, 0, 4);
        grid.add(stockField, 1, 4);

        // Min Stock
        Label minLabel = new Label("Minimum Stock:");
        minStockField = new TextField();
        minStockField.setPromptText("5");
        grid.add(minLabel, 0, 5);
        grid.add(minStockField, 1, 5);

        // Max Stock
        Label maxLabel = new Label("Maximum Stock:");
        maxStockField = new TextField();
        maxStockField.setPromptText("100");
        grid.add(maxLabel, 0, 6);
        grid.add(maxStockField, 1, 6);

        return grid;
    }

    private Product saveProduct() {
        // Validate inputs
        String productName = productNameField.getText().trim();
        String sku = skuField.getText().trim();
        String category = categoryField.getText().trim();
        String priceStr = priceField.getText().trim();
        String stockStr = stockField.getText().trim();
        String minStr = minStockField.getText().trim();
        String maxStr = maxStockField.getText().trim();

        if (productName.isEmpty()) {
            showError("Product name is required");
            return null;
        }

        if (sku.isEmpty()) {
            showError("SKU is required");
            return null;
        }

        double price = 0;
        try {
            price = Double.parseDouble(priceStr);
        } catch (NumberFormatException e) {
            showError("Price must be a valid number");
            return null;
        }

        int stock = 0;
        try {
            stock = Integer.parseInt(stockStr);
        } catch (NumberFormatException e) {
            showError("Stock quantity must be a valid integer");
            return null;
        }

        int minStock = 5;
        try {
            minStock = Integer.parseInt(minStr);
        } catch (NumberFormatException e) {
            showError("Minimum stock must be a valid integer");
            return null;
        }

        int maxStock = 100;
        try {
            maxStock = Integer.parseInt(maxStr);
        } catch (NumberFormatException e) {
            showError("Maximum stock must be a valid integer");
            return null;
        }

        try {
            if (isEdit && product != null) {
                // Update existing product
                product.setName(productName);
                product.setSku(sku);
                product.setCategory(category);
                product.setPrice(price);
                product.setCurrentStock(stock);
                product.setMinStock(minStock);
                product.setMaxStock(maxStock);
                product.setUpdatedAt(LocalDateTime.now());
                productDAO.update(product);
                System.out.println("[Dialog] Product updated: " + productName);
            } else {
                // Create new product
                product = new Product();
                product.setName(productName);
                product.setSku(sku);
                product.setCategory(category);
                product.setPrice(price);
                product.setCurrentStock(stock);
                product.setMinStock(minStock);
                product.setMaxStock(maxStock);
                product.setStatus("in-stock");
                product.setCreatedAt(LocalDateTime.now());
                product.setUpdatedAt(LocalDateTime.now());
                productDAO.save(product);
                System.out.println("[Dialog] Product created: " + productName);
            }
            return product;
        } catch (SQLException e) {
            showError("Database error: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Validation Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

