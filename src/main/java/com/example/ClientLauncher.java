package com.example;

/**
 * Launcher class to bootstrap JavaFX application without module issues.
 * This class serves as an entry point that doesn't extend Application directly,
 * avoiding module system conflicts.
 */
public class ClientLauncher {
    
    /**
     * Main method that launches the ClientApp.
     * @param args command line arguments
     */
    public static void main(String[] args) {
        // Set system properties to help with JavaFX runtime
        System.setProperty("java.awt.headless", "false");
        
        try {
            // Launch JavaFX application using the Application.launch method
            javafx.application.Application.launch(ClientApp.class, args);
        } catch (RuntimeException e) {
            if (e.getMessage() != null && e.getMessage().contains("JavaFX runtime components are missing")) {
                System.err.println("=== JavaFX Runtime Issue ===");
                System.err.println("The JavaFX runtime is not available with this Java installation.");
                System.err.println("Please run with: java --module-path /path/to/javafx/lib --add-modules javafx.controls,javafx.fxml -jar TheKnife-client.jar");
                System.err.println("Or install OpenJDK with JavaFX included.");
                System.exit(1);
            } else {
                throw e;
            }
        } catch (Exception e) {
            System.err.println("Error launching client application: " + e.getMessage());
            e.printStackTrace();
        }
    }
}