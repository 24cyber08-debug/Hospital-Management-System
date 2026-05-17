package main;

import service.PatientService;
import ui.LoginFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        System.out.println("Initializing Hospital Management System...");
        
        // Multithreading Simulation Demonstration
        PatientService demoService = new PatientService();
        demoService.simulateConcurrentAccess();
        
        // Setup Modern UI
        try {
            javax.swing.UIManager.put("Button.arc", 15);
            javax.swing.UIManager.put("Component.arc", 10);
            javax.swing.UIManager.put("TabbedPane.showTabSeparators", true);
            com.formdev.flatlaf.FlatLightLaf.setup();
        } catch (Exception ex) {
            System.err.println("Failed to initialize FlatLaf.");
        }

        // Launch GUI
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
