package com.medreminder.ui.gui;

import com.medreminder.entities.User;
import com.medreminder.services.AuthService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class LoginFrame extends JFrame {
    
    private final AuthService authService = new AuthService();
    private JTextField emailField;
    private JPasswordField passwordField;
    private JTextField nameField; // only for registration mode
    
    // UI Panel swapping
    private JPanel cardPanel;
    private CardLayout cardLayout;

    public LoginFrame() {
        setTitle("Medicine Reminder - Authentication");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center on screen
        
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        
        cardPanel.add(createLoginPanel(), "LOGIN");
        cardPanel.add(createRegisterPanel(), "REGISTER");
        
        add(cardPanel);
        cardLayout.show(cardPanel, "LOGIN");
    }

    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Title
        JLabel titleLabel = new JLabel("Sign In");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        // Email
        gbc.gridwidth = 1; gbc.gridy++; gbc.gridx = 0;
        panel.add(new JLabel("Email:"), gbc);
        emailField = new JTextField(15);
        gbc.gridx = 1;
        panel.add(emailField, gbc);

        // Password
        gbc.gridy++; gbc.gridx = 0;
        panel.add(new JLabel("Password:"), gbc);
        passwordField = new JPasswordField(15);
        gbc.gridx = 1;
        panel.add(passwordField, gbc);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton loginBtn = new JButton("Login");
        JButton switchRegBtn = new JButton("Create Account");
        
        loginBtn.addActionListener(e -> attemptLogin());
        switchRegBtn.addActionListener(e -> cardLayout.show(cardPanel, "REGISTER"));

        btnPanel.add(switchRegBtn);
        btnPanel.add(loginBtn);
        
        gbc.gridy++; gbc.gridx = 0; gbc.gridwidth = 2;
        panel.add(btnPanel, gbc);

        return panel;
    }

    private JPanel createRegisterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Title
        JLabel titleLabel = new JLabel("Register");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        // Name
        gbc.gridwidth = 1; gbc.gridy++; gbc.gridx = 0;
        panel.add(new JLabel("Full Name:"), gbc);
        nameField = new JTextField(15);
        gbc.gridx = 1;
        panel.add(nameField, gbc);

        // Email
        gbc.gridy++; gbc.gridx = 0;
        panel.add(new JLabel("Email:"), gbc);
        JTextField regEmailField = new JTextField(15);
        gbc.gridx = 1;
        panel.add(regEmailField, gbc);

        // Password
        gbc.gridy++; gbc.gridx = 0;
        panel.add(new JLabel("Password:"), gbc);
        JPasswordField regPasswordField = new JPasswordField(15);
        gbc.gridx = 1;
        panel.add(regPasswordField, gbc);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton registerBtn = new JButton("Register");
        JButton switchLogBtn = new JButton("Back to Login");
        
        registerBtn.addActionListener(e -> {
            String name = nameField.getText();
            String email = regEmailField.getText();
            String pwd = new String(regPasswordField.getPassword());
            
            if(name.isEmpty() || email.isEmpty() || pwd.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            User user = authService.registerUser(name, email, pwd);
            if (user != null) {
                JOptionPane.showMessageDialog(this, "Registration Successful! Please log in.");
                cardLayout.show(cardPanel, "LOGIN");
            } else {
                JOptionPane.showMessageDialog(this, "Registration failed or email already in use.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        switchLogBtn.addActionListener(e -> cardLayout.show(cardPanel, "LOGIN"));

        btnPanel.add(switchLogBtn);
        btnPanel.add(registerBtn);
        
        gbc.gridy++; gbc.gridx = 0; gbc.gridwidth = 2;
        panel.add(btnPanel, gbc);

        return panel;
    }

    private void attemptLogin() {
        String email = emailField.getText();
        String pwd = new String(passwordField.getPassword());
        
        User user = authService.loginUser(email, pwd);
        if (user != null) {
            // Launch Dashboard
            DashboardFrame dashboard = new DashboardFrame(user);
            dashboard.setVisible(true);
            this.dispose(); // Close Login Window
        } else {
            JOptionPane.showMessageDialog(this, "Invalid credentials.", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}
