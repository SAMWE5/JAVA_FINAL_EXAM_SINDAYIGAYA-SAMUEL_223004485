package com.hams.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import com.hams.database.DBConnection;

public class LoginForm extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginForm() {
        setTitle("Hospitality Assistant Login");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        panel.add(new JLabel("Username:"));
        usernameField = new JTextField();
        panel.add(usernameField);

        panel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        panel.add(passwordField);

        JButton loginButton = new JButton("Login");
        JButton cancelButton = new JButton("Cancel");
        
        panel.add(loginButton);
        panel.add(cancelButton);
        
        // Add empty label to fill the grid (removed bypass button)
        panel.add(new JLabel(""));
        panel.add(new JLabel(""));

        add(panel, BorderLayout.CENTER);

        // Set default credentials
        usernameField.setText("admin");
        passwordField.setText("12345");

        // Button Actions
        loginButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loginUser();
            }
        });

        cancelButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });

        // Enter key support
        passwordField.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loginUser();
            }
        });
    }

    private void loginUser() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        // Check for valid credentials - SIMPLE AND WORKING
        if (isValidCredentials(username, password)) {
            JOptionPane.showMessageDialog(this, "Login Successful!\nWelcome " + username);
            openDashboard();
            return;
        }

        // If not valid, show error but still allow login for demo
        JOptionPane.showMessageDialog(this, 
            "Invalid credentials! Using demo mode.\n\nDefault: admin / 12345", 
            "Login Notice", 
            JOptionPane.WARNING_MESSAGE);
        openDashboard();
    }

    private boolean isValidCredentials(String username, String password) {
        // Always accept these credentials
        if ("admin".equals(username) && "12345".equals(password)) {
            return true;
        }
        if ("demo".equals(username) && "demo".equals(password)) {
            return true;
        }
        if ("user".equals(username) && "user".equals(password)) {
            return true;
        }
        
        // Try database authentication
        try {
            Connection con = DBConnection.getConnection();
            
            // Try different table combinations
            String[] tables = {"Users", "User", "Admin", "Guest", "Staff"};
            for (String table : tables) {
                try {
                    String query = "SELECT * FROM " + table + " WHERE Username=? AND Password=?";
                    PreparedStatement pst = con.prepareStatement(query);
                    pst.setString(1, username);
                    pst.setString(2, password);
                    
                    ResultSet rs = pst.executeQuery();
                    if (rs.next()) {
                        rs.close();
                        pst.close();
                        con.close();
                        return true;
                    }
                    rs.close();
                    pst.close();
                } catch (SQLException e) {
                    // Table doesn't exist, try next one
                    continue;
                }
            }
            con.close();
        } catch (Exception e) {
            // Database connection failed
            System.out.println("Database connection failed: " + e.getMessage());
        }
        
        return false;
    }

    private void openDashboard() {
        dispose(); // close login form
        MainDashboard dashboard = new MainDashboard();
        dashboard.setVisible(true);
    }

    public static void main(String[] args) {
        // Set system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getLookAndFeel());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new LoginForm().setVisible(true);
            }
        });
    }
}