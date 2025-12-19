package com.hams.ui;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import com.hams.database.DBConnection;

public class GuestPanel extends JPanel {
    private JTextField nameField, genderField, addressField, phoneField, emailField, nationalityField;
    private JTable table;
    private DefaultTableModel model;
    private JButton addBtn, updateBtn, deleteBtn, loadBtn, clearBtn;

    public GuestPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Title Panel
        JLabel title = new JLabel("Guest Management", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(new Color(44, 62, 80));
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.add(title, BorderLayout.CENTER);
        
        // Input Panel
        JPanel inputPanel = createInputPanel();
        
        // Combine title and input into NORTH region
        JPanel northPanel = new JPanel(new BorderLayout(0, 15));
        northPanel.add(titlePanel, BorderLayout.NORTH);
        northPanel.add(inputPanel, BorderLayout.CENTER);
        
        add(northPanel, BorderLayout.NORTH);

        // Table
        setupTable();
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Guest List"));
        tableScroll.getViewport().setBackground(Color.WHITE);
        add(tableScroll, BorderLayout.CENTER);

        // Buttons Panel
        JPanel btnPanel = createButtonPanel();
        add(btnPanel, BorderLayout.SOUTH);
        
        // Add table selection listener
        setupTableSelectionListener();
        
        // Load guests automatically
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                loadGuests();
            }
        });
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Guest Information"),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        panel.setBackground(new Color(248, 249, 250));

        nameField = createStyledTextField();
        genderField = createStyledTextField();
        addressField = createStyledTextField();
        phoneField = createStyledTextField();
        emailField = createStyledTextField();
        nationalityField = createStyledTextField();

        panel.add(createStyledLabel("Full Name *:"));
        panel.add(nameField);
        panel.add(createStyledLabel("Gender:"));
        panel.add(genderField);
        panel.add(createStyledLabel("Address:"));
        panel.add(addressField);
        panel.add(createStyledLabel("Phone:"));
        panel.add(phoneField);
        panel.add(createStyledLabel("Email:"));
        panel.add(emailField);
        panel.add(createStyledLabel("Nationality:"));
        panel.add(nationalityField);

        return panel;
    }

    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        return label;
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(206, 212, 218), 1),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        return field;
    }

    private void setupTable() {
        model = new DefaultTableModel(
            new String[]{"ID", "Name", "Gender", "Address", "Phone", "Email", "Nationality"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 0 ? Integer.class : String.class;
            }
        };
        
        table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(30);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setGridColor(new Color(226, 230, 234));
        table.setSelectionBackground(new Color(52, 152, 219));
        table.setSelectionForeground(Color.WHITE);
        
        // Header styling
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(44, 62, 80));
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setReorderingAllowed(false);
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(new Color(248, 249, 250));

        addBtn = createStyledButton("Add Guest", new Color(46, 204, 113));
        updateBtn = createStyledButton("Update Guest", new Color(241, 196, 15));
        deleteBtn = createStyledButton("Delete Guest", new Color(231, 76, 60));
        loadBtn = createStyledButton("Load Guests", new Color(52, 152, 219));
        clearBtn = createStyledButton("Clear Fields", new Color(108, 117, 125));

        panel.add(addBtn);
        panel.add(updateBtn);
        panel.add(deleteBtn);
        panel.add(loadBtn);
        panel.add(clearBtn);

        // Action Listeners - USING TRADITIONAL ANONYMOUS CLASSES
        addBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addGuest();
            }
        });
        
        updateBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateGuest();
            }
        });
        
        deleteBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteGuest();
            }
        });
        
        loadBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadGuests();
            }
        });
        
        clearBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearFields();
            }
        });

        return panel;
    }

    private JButton createStyledButton(String text, final Color color) {
        final JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(color.darker());
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(color);
            }
        });
        
        return button;
    }

    private void setupTableSelectionListener() {
        table.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                    int selectedRow = table.getSelectedRow();
                    nameField.setText(getStringValue(selectedRow, 1));
                    genderField.setText(getStringValue(selectedRow, 2));
                    addressField.setText(getStringValue(selectedRow, 3));
                    phoneField.setText(getStringValue(selectedRow, 4));
                    emailField.setText(getStringValue(selectedRow, 5));
                    nationalityField.setText(getStringValue(selectedRow, 6));
                }
            }
        });
    }

    private String getStringValue(int row, int column) {
        Object value = model.getValueAt(row, column);
        return value != null ? value.toString() : "";
    }

    private void addGuest() {
        // Validate required field
        if (nameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name is required!", "Validation Error", 
                JOptionPane.WARNING_MESSAGE);
            nameField.requestFocus();
            return;
        }

        // Email validation (optional)
        String email = emailField.getText().trim();
        if (!email.isEmpty() && !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            JOptionPane.showMessageDialog(this, "Invalid email format!", "Validation Error", 
                JOptionPane.WARNING_MESSAGE);
            emailField.requestFocus();
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            String sql = "INSERT INTO Guest (Name, Gender, Address, Phone, Email, Nationality) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement pst = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pst.setString(1, nameField.getText().trim());
            pst.setString(2, genderField.getText().trim());
            pst.setString(3, addressField.getText().trim());
            pst.setString(4, phoneField.getText().trim());
            pst.setString(5, email);
            pst.setString(6, nationalityField.getText().trim());
            
            int rowsAffected = pst.executeUpdate();
            if (rowsAffected > 0) {
                // Get generated ID
                ResultSet rs = pst.getGeneratedKeys();
                if (rs.next()) {
                    showSuccessMessage("Guest added successfully with ID: " + rs.getInt(1));
                } else {
                    showSuccessMessage("Guest added successfully!");
                }
                clearFields();
                loadGuests();
            }
        } catch (SQLException ex) {
            showErrorMessage("Database Error: " + ex.getMessage());
        } catch (Exception ex) {
            showErrorMessage("Error: " + ex.getMessage());
        }
    }

    private void updateGuest() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a guest to update!", 
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) model.getValueAt(selectedRow, 0);
        
        // Validate required field
        if (nameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name cannot be empty!", "Validation Error", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to update guest #" + id + "?",
            "Confirm Update", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection con = DBConnection.getConnection()) {
                String sql = "UPDATE Guest SET Name=?, Gender=?, Address=?, Phone=?, Email=?, Nationality=? WHERE GuestID=?";
                PreparedStatement pst = con.prepareStatement(sql);
                pst.setString(1, nameField.getText().trim());
                pst.setString(2, genderField.getText().trim());
                pst.setString(3, addressField.getText().trim());
                pst.setString(4, phoneField.getText().trim());
                pst.setString(5, emailField.getText().trim());
                pst.setString(6, nationalityField.getText().trim());
                pst.setInt(7, id);
                
                int rowsAffected = pst.executeUpdate();
                if (rowsAffected > 0) {
                    showSuccessMessage("Guest updated successfully!");
                    loadGuests();
                }
            } catch (SQLException ex) {
                showErrorMessage("Database Error: " + ex.getMessage());
            } catch (Exception ex) {
                showErrorMessage("Error: " + ex.getMessage());
            }
        }
    }

    private void deleteGuest() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a guest to delete!", 
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) model.getValueAt(selectedRow, 0);
        String name = model.getValueAt(selectedRow, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete guest: " + name + " (ID: " + id + ")?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection con = DBConnection.getConnection()) {
                String sql = "DELETE FROM Guest WHERE GuestID=?";
                PreparedStatement pst = con.prepareStatement(sql);
                pst.setInt(1, id);
                
                int rowsAffected = pst.executeUpdate();
                if (rowsAffected > 0) {
                    showSuccessMessage("Guest deleted successfully!");
                    clearFields();
                    loadGuests();
                }
            } catch (SQLException ex) {
                showErrorMessage("Database Error: " + ex.getMessage());
            } catch (Exception ex) {
                showErrorMessage("Error: " + ex.getMessage());
            }
        }
    }

    void loadGuests() {
        try (Connection con = DBConnection.getConnection()) {
            model.setRowCount(0);
            String sql = "SELECT * FROM Guest ORDER BY GuestID";
            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();
            
            int count = 0;
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("GuestID"),
                    rs.getString("Name"),
                    rs.getString("Gender"),
                    rs.getString("Address"),
                    rs.getString("Phone"),
                    rs.getString("Email"),
                    rs.getString("Nationality")
                });
                count++;
            }
            
            if (count == 0) {
                model.addRow(new Object[]{"", "No guests found", "", "", "", "", ""});
            }
            
            showSuccessMessage(count + " guests loaded successfully!");
            
        } catch (SQLException ex) {
            showErrorMessage("Database Error: " + ex.getMessage());
        } catch (Exception ex) {
            showErrorMessage("Error loading guests: " + ex.getMessage());
        }
    }
    
    private void clearFields() {
        nameField.setText("");
        genderField.setText("");
        addressField.setText("");
        phoneField.setText("");
        emailField.setText("");
        nationalityField.setText("");
        table.clearSelection();
    }

    private void showSuccessMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showErrorMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}