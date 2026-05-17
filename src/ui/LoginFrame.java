package ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class LoginFrame extends JFrame {

    private JTextField userField;
    private JPasswordField passField;
    private JButton loginBtn;

    public LoginFrame() {
        // UIManager handled in Main via FlatLaf

        setTitle("Hospital Management System - Secure Login");
        setSize(700, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());

        Font titleFont = new Font("Segoe UI", Font.BOLD, 26);
        Font subtitleFont = new Font("Segoe UI", Font.PLAIN, 14);
        Font labelFont = new Font("Segoe UI", Font.BOLD, 13);
        Font inputFont = new Font("Segoe UI", Font.PLAIN, 14);
        
        Color brandColor = new Color(41, 128, 185);
        Color secondaryColor = new Color(52, 73, 94);
        Color bgColor = Color.WHITE;
        Color labelColor = new Color(127, 140, 141);
        Color fieldBgColor = new Color(245, 246, 250);

        // LEFT BRANDING PANEL
        JPanel brandPanel = new JPanel(new GridBagLayout());
        brandPanel.setBackground(brandColor);
        brandPanel.setPreferredSize(new Dimension(300, 450));
        
        GridBagConstraints gbcBrand = new GridBagConstraints();
        gbcBrand.gridx = 0; gbcBrand.gridy = 0;
        gbcBrand.insets = new Insets(10, 10, 10, 10);
        
        JLabel logoLabel = new JLabel("🏥");
        logoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 65));
        logoLabel.setForeground(Color.WHITE);
        
        JLabel brandName1 = new JLabel("HOSPITAL");
        brandName1.setFont(new Font("Segoe UI", Font.BOLD, 28));
        brandName1.setForeground(Color.WHITE);
        
        JLabel brandName2 = new JLabel("MANAGEMENT");
        brandName2.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        brandName2.setForeground(new Color(236, 240, 241));
        
        gbcBrand.gridy = 0; brandPanel.add(logoLabel, gbcBrand);
        gbcBrand.gridy = 1; gbcBrand.insets = new Insets(20, 10, 5, 10); brandPanel.add(brandName1, gbcBrand);
        gbcBrand.gridy = 2; gbcBrand.insets = new Insets(0, 10, 10, 10); brandPanel.add(brandName2, gbcBrand);

        // RIGHT LOGIN PANEL
        JPanel loginPanel = new JPanel();
        loginPanel.setBackground(bgColor);
        loginPanel.setLayout(new GridBagLayout());
        loginPanel.setBorder(new EmptyBorder(40, 50, 40, 50));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(5, 0, 5, 0);
        
        JLabel welcomeTitle = new JLabel("Welcome Back");
        welcomeTitle.setFont(titleFont);
        welcomeTitle.setForeground(secondaryColor);
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 5, 0);
        loginPanel.add(welcomeTitle, gbc);
        
        JLabel welcomeSubtitle = new JLabel("Please sign in to access the dashboard");
        welcomeSubtitle.setFont(subtitleFont);
        welcomeSubtitle.setForeground(labelColor);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 30, 0);
        loginPanel.add(welcomeSubtitle, gbc);

        JLabel userLabel = new JLabel("USERNAME");
        userLabel.setFont(labelFont);
        userLabel.setForeground(secondaryColor);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 5, 0);
        loginPanel.add(userLabel, gbc);
        
        userField = new JTextField();
        userField.setFont(inputFont);
        userField.setBackground(fieldBgColor);
        userField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(223, 228, 234), 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 15, 0);
        loginPanel.add(userField, gbc);

        JLabel passLabel = new JLabel("PASSWORD");
        passLabel.setFont(labelFont);
        passLabel.setForeground(secondaryColor);
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 5, 0);
        loginPanel.add(passLabel, gbc);
        
        passField = new JPasswordField();
        passField.setFont(inputFont);
        passField.setBackground(fieldBgColor);
        passField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(223, 228, 234), 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 30, 0);
        loginPanel.add(passField, gbc);

        loginBtn = new JButton("SIGN IN");
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginBtn.setBackground(brandColor);
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);
        loginBtn.setOpaque(true);
        loginBtn.setBorderPainted(false);
        loginBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginBtn.setPreferredSize(new Dimension(0, 45));

        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 0, 0);
        loginPanel.add(loginBtn, gbc);

        add(brandPanel, BorderLayout.WEST);
        add(loginPanel, BorderLayout.CENTER);

        loginBtn.addActionListener(e -> {
            String user = userField.getText();
            String pass = new String(passField.getPassword());
            
            dao.UserDAO userDao = new dao.UserDAO();
            model.User loggedInUser = userDao.authenticateUser(user, pass);
            
            if (loggedInUser != null) {
                this.dispose();
                new DashboardFrame(loggedInUser).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials!", "Authentication Failed", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        getRootPane().setDefaultButton(loginBtn);
    }
}
