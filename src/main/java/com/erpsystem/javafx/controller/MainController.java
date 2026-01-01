package com.erpsystem.javafx.controller;

import com.erpsystem.javafx.util.CurrencyFormatter;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class MainController {
    private static final Logger logger = LoggerFactory.getLogger(MainController.class);
    private static MainController instance;

    @FXML
    private BorderPane mainBorderPane;

    @FXML
    private VBox sidebarVBox;

    @FXML
    private ScrollPane contentScrollPane;

    @FXML
    private Label appTitleLabel;

    private String currentModule = "dashboard";

    @FXML
    public void initialize() {
        logger.info("Initializing Main Controller");
        instance = this;
        setupSidebar();
        loadModule("dashboard");
    }

    public static MainController getInstance() {
        return instance;
    }

    private void setupSidebar() {
        sidebarVBox.setStyle("-fx-background-color: #2c3e50; -fx-padding: 10;");
        sidebarVBox.setSpacing(5);

        // App Header
        VBox headerBox = createHeaderBox();
        sidebarVBox.getChildren().add(headerBox);

        Separator sep1 = new Separator();
        sep1.setStyle("-fx-border-color: #34495e;");
        sidebarVBox.getChildren().add(sep1);

        // Menu Items
        String[] modules = {
            "Dashboard", "Quick Invoice", "Quick Billing", "Accounting", 
            "Inventory", "Tax Compliance", "Payroll", "Settings"
        };
        String[] moduleIds = {
            "dashboard", "quick-invoice", "quick-billing", "accounting",
            "inventory", "tax", "payroll", "settings"
        };

        for (int i = 0; i < modules.length; i++) {
            Button menuButton = createMenuButton(modules[i], moduleIds[i]);
            sidebarVBox.getChildren().add(menuButton);
        }

        Separator sep2 = new Separator();
        sep2.setStyle("-fx-border-color: #34495e;");
        sidebarVBox.getChildren().add(sep2);

        // Theme Toggle Button
        Button themeButton = new Button("🌙 Dark Mode");
        themeButton.setStyle("-fx-background-color: #34495e; -fx-text-fill: #ecf0f1; -fx-padding: 10; -fx-font-size: 12;");
        themeButton.setMaxWidth(Double.MAX_VALUE);
        themeButton.setOnAction(e -> toggleTheme());
        VBox.setVgrow(themeButton, Priority.ALWAYS);

        VBox footerBox = new VBox(themeButton);
        footerBox.setVgrow(themeButton, Priority.ALWAYS);
        sidebarVBox.getChildren().add(footerBox);
    }

    private VBox createHeaderBox() {
        VBox header = new VBox();
        header.setStyle("-fx-padding: 10; -fx-spacing: 5;");
        header.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label("ERP System");
        titleLabel.setStyle("-fx-text-fill: #ecf0f1; -fx-font-size: 18; -fx-font-weight: bold;");

        Label subtitleLabel = new Label("Enterprise Solution");
        subtitleLabel.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 11;");

        header.getChildren().addAll(titleLabel, subtitleLabel);
        return header;
    }

    private Button createMenuButton(String text, String moduleId) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: #34495e; -fx-text-fill: #ecf0f1; -fx-padding: 12; -fx-font-size: 12;");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setWrapText(true);
        btn.setPrefHeight(45);

        btn.setOnAction(e -> {
            loadModule(moduleId);
            updateMenuButtons(btn);
        });

        return btn;
    }

    private void updateMenuButtons(Button selected) {
        for (Node node : sidebarVBox.getChildren()) {
            if (node instanceof Button) {
                Button btn = (Button) node;
                if (btn == selected) {
                    btn.setStyle("-fx-background-color: #3498db; -fx-text-fill: #ffffff; -fx-padding: 12; -fx-font-size: 12; -fx-font-weight: bold;");
                } else if (!btn.getText().equals("🌙 Dark Mode")) {
                    btn.setStyle("-fx-background-color: #34495e; -fx-text-fill: #ecf0f1; -fx-padding: 12; -fx-font-size: 12;");
                }
            }
        }
    }

    private void loadModule(String moduleId) {
        try {
            currentModule = moduleId;
            Node content = null;

            switch (moduleId) {
                case "dashboard":
                    content = loadFXML("/fxml/dashboard.fxml");
                    break;
                case "quick-invoice":
                    content = loadFXML("/fxml/quick-invoice.fxml");
                    break;
                case "quick-billing":
                    content = loadFXML("/fxml/quick-billing.fxml");
                    break;
                case "accounting":
                    content = loadFXML("/fxml/accounting.fxml");
                    break;
                case "inventory":
                    content = loadFXML("/fxml/inventory.fxml");
                    break;
                case "tax":
                    content = loadFXML("/fxml/tax-compliance.fxml");
                    break;
                case "payroll":
                    content = loadFXML("/fxml/payroll.fxml");
                    break;
                case "settings":
                    content = createSettingsModule();
                    break;
                default:
                    content = createPlaceholder("Dashboard");
            }

            contentScrollPane.setContent(content);
            contentScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            logger.info("Module loaded: {}", moduleId);

        } catch (IOException e) {
            logger.warn("Could not load FXML for module: {}, using placeholder", moduleId);
            contentScrollPane.setContent(createPlaceholder(moduleId));
        }
    }

    private Node loadFXML(String resource) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(resource));
        return loader.load();
    }

    private Node createPlaceholder(String moduleName) {
        VBox placeholder = new VBox();
        placeholder.setAlignment(Pos.CENTER);
        placeholder.setStyle("-fx-padding: 20; -fx-spacing: 10;");

        Label title = new Label(moduleName);
        title.setStyle("-fx-font-size: 24; -fx-font-weight: bold;");

        Label message = new Label("Module will be displayed here");
        message.setStyle("-fx-font-size: 14; -fx-text-fill: #7f8c8d;");

        placeholder.getChildren().addAll(title, message);
        return placeholder;
    }

    private Node createSettingsModule() {
        VBox settingsBox = new VBox();
        settingsBox.setStyle("-fx-padding: 20; -fx-spacing: 15;");

        Label titleLabel = new Label("Settings");
        titleLabel.setStyle("-fx-font-size: 20; -fx-font-weight: bold;");

        GridPane gridPane = new GridPane();
        gridPane.setHgap(15);
        gridPane.setVgap(15);
        gridPane.setPadding(new Insets(10));

        // Settings options
        gridPane.add(createSettingCard("Company Settings", "Manage company information and preferences"), 0, 0);
        gridPane.add(createSettingCard("User Management", "Add and manage user accounts and permissions"), 1, 0);
        gridPane.add(createSettingCard("Tax Configuration", "Configure tax rates and settings"), 0, 1);
        gridPane.add(createSettingCard("Integration", "Connect with banks and third-party services"), 1, 1);
        gridPane.add(createSettingCard("Backup & Security", "Manage data backup and security settings"), 0, 2);
        gridPane.add(createSettingCard("Reports & Analytics", "Customize reports and analytics preferences"), 1, 2);

        settingsBox.getChildren().addAll(titleLabel, gridPane);
        return settingsBox;
    }

    private VBox createSettingCard(String title, String description) {
        VBox card = new VBox();
        card.setStyle("-fx-border-color: #e0e0e0; -fx-border-radius: 4; -fx-padding: 15; -fx-background-color: #ffffff; -fx-spacing: 8;");
        card.setPrefWidth(300);

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold;");

        Label descLabel = new Label(description);
        descLabel.setStyle("-fx-font-size: 12; -fx-text-fill: #7f8c8d;");
        descLabel.setWrapText(true);

        card.getChildren().addAll(titleLabel, descLabel);
        return card;
    }

    private void toggleTheme() {
        // Theme toggle functionality can be implemented here
        logger.info("Theme toggled");
    }
}
