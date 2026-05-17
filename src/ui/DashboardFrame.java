package ui;

import java.awt.*;
import javax.swing.*;
import model.User;

public class DashboardFrame extends JFrame {

    public DashboardFrame(User loggedInUser) {
        setTitle("Hospital Management System - Dashboard");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        JPanel headerPanel = new JPanel();
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        headerPanel.setLayout(new BorderLayout());

        JLabel headerTitle = new JLabel("Dashboard - Role: " + loggedInUser.getRole().toUpperCase());
        headerTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        headerPanel.add(headerTitle, BorderLayout.WEST);

        JToggleButton darkModeToggle = new JToggleButton("🕶 Dark Mode");
        darkModeToggle.addActionListener(e -> {
            try {
                if (darkModeToggle.isSelected()) {
                    com.formdev.flatlaf.FlatDarkLaf.setup();
                } else {
                    com.formdev.flatlaf.FlatLightLaf.setup();
                }
                SwingUtilities.updateComponentTreeUI(this);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        headerPanel.add(darkModeToggle, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        // Show components based on Role
        String role = loggedInUser.getRole().toLowerCase();
        
        if (role.equals("admin") || role.equals("receptionist")) {
            tabbedPane.addTab("  Patients Center  ", new PatientPanel(loggedInUser));
            tabbedPane.addTab("  Appointment Booking  ", new AppointmentPanel(loggedInUser));
            tabbedPane.addTab("  Billing & Invoice  ", new InvoicePanel(loggedInUser));
        }
        
        if (role.equals("admin") || role.equals("doctor")) {
            tabbedPane.addTab("  Doctors Roster  ", new DoctorPanel(loggedInUser));
            tabbedPane.addTab("  Ward Setup  ", new WardPanel(loggedInUser));
        }

        add(tabbedPane, BorderLayout.CENTER);
    }
}
