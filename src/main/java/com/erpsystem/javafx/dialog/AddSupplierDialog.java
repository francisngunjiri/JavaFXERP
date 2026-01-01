package com.erpsystem.javafx.dialog;

import com.erpsystem.javafx.dao.SupplierDAO;
import com.erpsystem.javafx.model.Supplier;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.sql.SQLException;
import java.time.LocalDateTime;

/**
 * Dialog for adding/editing suppliers
 */
public class AddSupplierDialog extends Dialog<Supplier> {
    private TextField supplierNameField;
    private TextField contactPersonField;
    private TextField emailField;
    private TextField phoneField;
    private TextField addressField;
    private SupplierDAO supplierDAO = new SupplierDAO();
    private Supplier supplier;
    private boolean isEdit = false;

    public AddSupplierDialog() {
        this(null);
    }

    public AddSupplierDialog(Supplier supplierToEdit) {
        this.supplier = supplierToEdit;
        this.isEdit = (supplierToEdit != null);

        setTitle(isEdit ? "Edit Supplier" : "Add Supplier");
        setHeaderText(isEdit ? "Update supplier details" : "Register a new supplier");

        // Create dialog content
        GridPane grid = createFormGrid();

        // Pre-fill if editing
        if (isEdit && supplier != null) {
            supplierNameField.setText(supplier.getName());
            contactPersonField.setText(supplier.getContactPerson());
            emailField.setText(supplier.getEmail());
            phoneField.setText(supplier.getPhone());
            addressField.setText(supplier.getAddress());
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
                return saveSupplier();
            }
            return null;
        });
    }

    private GridPane createFormGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        // Supplier Name
        Label nameLabel = new Label("Supplier Name:");
        supplierNameField = new TextField();
        supplierNameField.setPromptText("e.g., ABC Traders Ltd");
        grid.add(nameLabel, 0, 0);
        grid.add(supplierNameField, 1, 0);

        // Contact Person
        Label contactLabel = new Label("Contact Person:");
        contactPersonField = new TextField();
        contactPersonField.setPromptText("e.g., John Doe");
        grid.add(contactLabel, 0, 1);
        grid.add(contactPersonField, 1, 1);

        // Email
        Label emailLabel = new Label("Email:");
        emailField = new TextField();
        emailField.setPromptText("supplier@example.com");
        grid.add(emailLabel, 0, 2);
        grid.add(emailField, 1, 2);

        // Phone
        Label phoneLabel = new Label("Phone:");
        phoneField = new TextField();
        phoneField.setPromptText("+254 700 000000");
        grid.add(phoneLabel, 0, 3);
        grid.add(phoneField, 1, 3);

        // Address
        Label addressLabel = new Label("Address:");
        addressField = new TextField();
        addressField.setPromptText("Street address");
        grid.add(addressLabel, 0, 4);
        grid.add(addressField, 1, 4);

        return grid;
    }

    private Supplier saveSupplier() {
        // Validate inputs
        String supplierName = supplierNameField.getText().trim();
        String contactPerson = contactPersonField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String address = addressField.getText().trim();

        if (supplierName.isEmpty()) {
            showError("Supplier name is required");
            return null;
        }

        if (email.isEmpty() || !email.contains("@")) {
            showError("Valid email is required");
            return null;
        }

        try {
            if (isEdit && supplier != null) {
                // Update existing supplier
                supplier.setName(supplierName);
                supplier.setContactPerson(contactPerson);
                supplier.setEmail(email);
                supplier.setPhone(phone);
                supplier.setAddress(address);
                supplier.setUpdatedAt(LocalDateTime.now());
                supplierDAO.update(supplier);
                System.out.println("[Dialog] Supplier updated: " + supplierName);
            } else {
                // Create new supplier
                supplier = new Supplier();
                supplier.setName(supplierName);
                supplier.setContactPerson(contactPerson);
                supplier.setEmail(email);
                supplier.setPhone(phone);
                supplier.setAddress(address);
                supplier.setStatus("active");
                supplier.setCreatedAt(LocalDateTime.now());
                supplier.setUpdatedAt(LocalDateTime.now());
                supplierDAO.create(supplier);
                System.out.println("[Dialog] Supplier created: " + supplierName);
            }
            return supplier;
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
