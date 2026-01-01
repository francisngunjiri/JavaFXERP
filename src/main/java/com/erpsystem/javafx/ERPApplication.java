package com.erpsystem.javafx;

import com.erpsystem.javafx.util.DatabaseConnectionPool;
import com.erpsystem.javafx.util.TestDataSeeder;
import com.erpsystem.javafx.util.DatabaseMigration;
import com.erpsystem.javafx.controller.MainController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ERPApplication extends Application {
    private static final String APP_TITLE = "ERP System for SMEs - JavaFX";
    private static final int WINDOW_WIDTH = 1400;
    private static final int WINDOW_HEIGHT = 800;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        try {
            // Load environment overrides from OS env or .env file
            Map<String, String> envFile = loadEnvFileIfPresent();

            String dbHost = getenvOrEnvFile("DB_HOST", envFile, "localhost");
            int dbPort = Integer.parseInt(getenvOrEnvFile("DB_PORT", envFile, "3306"));
            String dbName = getenvOrEnvFile("DB_NAME", envFile, "erp_system");
            String dbUser = getenvOrEnvFile("DB_USER", envFile, "root");
            String dbPassword = getenvOrEnvFile("DB_PASSWORD", envFile, "");

            // Initialize database connection pool
            DatabaseConnectionPool.getInstance().initialize(
                dbHost,
                dbPort,
                dbName,
                dbUser,
                dbPassword
            );

            // Run database migrations to expand schema
            try {
                DatabaseMigration.runMigrations();
            } catch (Exception e) {
                System.out.println("[ERPApplication] Database migrations skipped or completed: " + e.getMessage());
            }

            // Seed test data on first run
            try {
                TestDataSeeder.seedTestData();
            } catch (Exception e) {
                System.out.println("[ERPApplication] Test data already exists or seeding skipped");
            }

            // Load main UI
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
            javafx.scene.Parent root = loader.load();

            // Create scene
            Scene scene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);
            scene.getStylesheets().add(getClass().getResource("/styles/application.css").toExternalForm());

            // Configure stage
            primaryStage.setTitle(APP_TITLE);
            primaryStage.setScene(scene);
            primaryStage.setWidth(WINDOW_WIDTH);
            primaryStage.setHeight(WINDOW_HEIGHT);
            primaryStage.setMinWidth(1200);
            primaryStage.setMinHeight(700);

            // Load and set icon if available
            try {
                Image icon = new Image(getClass().getResourceAsStream("/images/icon.png"));
                primaryStage.getIcons().add(icon);
            } catch (Exception e) {
                System.out.println("[ERPApplication] Icon not found, using default");
            }

            // Show window
            primaryStage.show();
            System.out.println("[ERPApplication] ERP Application started successfully");

        } catch (IOException e) {
            System.err.println("[ERPApplication] Failed to load main UI: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        } catch (Exception e) {
            System.err.println("[ERPApplication] Application startup failed: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    @Override
    public void stop() {
        try {
            DatabaseConnectionPool.getInstance().close();
            System.out.println("[ERPApplication] Application closed successfully");
        } catch (Exception e) {
            System.err.println("[ERPApplication] Error during application shutdown: " + e.getMessage());
        }
    }

    /**
     * Load a simple .env file from the working directory (if present).
     * Supports lines in the form KEY=VALUE, ignores comments and blank lines.
     */
    private static Map<String, String> loadEnvFileIfPresent() {
        Map<String, String> map = new HashMap<>();
        try {
            Path envPath = Paths.get(".", "JavaFXERP", ".env");
            if (!Files.exists(envPath)) {
                // also try project root .env
                envPath = Paths.get(".", ".env");
            }
            if (Files.exists(envPath)) {
                List<String> lines = Files.readAllLines(envPath, StandardCharsets.UTF_8);
                for (String line : lines) {
                    line = line.trim();
                    if (line.isEmpty() || line.startsWith("#")) continue;
                    int idx = line.indexOf('=');
                    if (idx <= 0) continue;
                    String key = line.substring(0, idx).trim();
                    String value = line.substring(idx + 1).trim();
                    // remove optional surrounding quotes
                    if ((value.startsWith("\"") && value.endsWith("\"")) || (value.startsWith("'") && value.endsWith("'"))) {
                        value = value.substring(1, value.length() - 1);
                    }
                    map.put(key, value);
                }
                System.out.println("[ERPApplication] Loaded environment overrides from " + envPath.toAbsolutePath());
            }
        } catch (Exception e) {
            System.out.println("[ERPApplication] Could not read .env file: " + e.getMessage());
        }
        return map;
    }

    private static String getenvOrEnvFile(String key, Map<String, String> envFile, String defaultValue) {
        String v = System.getenv(key);
        if (v != null && !v.isEmpty()) return v;
        if (envFile != null) {
            v = envFile.get(key);
            if (v != null && !v.isEmpty()) return v;
        }
        return defaultValue;
    }
}
