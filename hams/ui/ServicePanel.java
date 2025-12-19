package com.hams.ui;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import com.hams.database.DBConnection;

public class ServicePanel extends JPanel {
    private JTextField nameField, descriptionField, categoryField, priceField, statusField;
    private JTable table;
    private DefaultTableModel model;
    private JButton addBtn, updateBtn, deleteBtn, loadBtn, clearBtn;

    public ServicePanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Title Panel
        JLabel title = new JLabel("Service Management", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(new Color(44, 62, 80));
        add(title, BorderLayout.NORTH);

        // Input Panel
        JPanel inputPanel = createInputPanel();
        add(inputPanel, BorderLayout.CENTER);

        // Table
        setupTable();
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Service List"));
        add(tableScroll, BorderLayout.CENTER);

        // Buttons Panel
        JPanel btnPanel = createButtonPanel();
        add(btnPanel, BorderLayout.SOUTH);
        
        // Add table selection listener
        setupTableSelectionListener();
        
        // Load services automatically
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                loadServices();
            }
        });
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Service Information"),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        panel.setBackground(new Color(248, 249, 250));

        nameField = createStyledTextField();
        descriptionField = createStyledTextField();
        categoryField = createStyledTextField();
        priceField = createStyledTextField();
        statusField = createStyledTextField();

        panel.add(createStyledLabel("Service Name *:"));
        panel.add(nameField);
        panel.add(createStyledLabel("Description:"));
        panel.add(descriptionField);
        panel.add(createStyledLabel("Category:"));
        panel.add(categoryField);
        panel.add(createStyledLabel("Price ($):"));
        panel.add(priceField);
        panel.add(createStyledLabel("Status (Active/Inactive):"));
        panel.add(statusField);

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
            new String[]{"ID", "Service Name", "Description", "Category", "Price", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Integer.class;
                if (columnIndex == 4) return Double.class;
                return String.class;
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

        addBtn = createStyledButton("Add Service", new Color(46, 204, 113));
        updateBtn = createStyledButton("Update Service", new Color(241, 196, 15));
        deleteBtn = createStyledButton("Delete Service", new Color(231, 76, 60));
        loadBtn = createStyledButton("Load Services", new Color(52, 152, 219));
        clearBtn = createStyledButton("Clear Fields", new Color(108, 117, 125));

        panel.add(addBtn);
        panel.add(updateBtn);
        panel.add(deleteBtn);
        panel.add(loadBtn);
        panel.add(clearBtn);

        // Action Listeners
        addBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addService();
            }
        });
        
        updateBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateService();
            }
        });
        
        deleteBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteService();
            }
        });
        
        loadBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadServices();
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
                    descriptionField.setText(getStringValue(selectedRow, 2));
                    categoryField.setText(getStringValue(selectedRow, 3));
                    
                    Object priceObj = model.getValueAt(selectedRow, 4);
                    priceField.setText(priceObj != null ? priceObj.toString() : "");
                    
                    statusField.setText(getStringValue(selectedRow, 5));
                }
            }
        });
    }

    private String getStringValue(int row, int column) {
        Object value = model.getValueAt(row, column);
        return value != null ? value.toString() : "";
    }

    private void addService() {
        // Validation
        if (nameField.getText().trim().isEmpty()) {
            showWarning("Service Name is required!");
            nameField.requestFocus();
            return;
        }
        
        try {
            double price = 0.0;
            if (!priceField.getText().trim().isEmpty()) {
                price = Double.parseDouble(priceField.getText().trim());
                if (price < 0) {
                    showWarning("Price must be positive!");
                    priceField.requestFocus();
                    return;
                }
            }
            
            String status = statusField.getText().trim();
            if (status.isEmpty()) {
                status = "Active";
            }

            try (Connection con = DBConnection.getConnection()) {
                String sql = "INSERT INTO Service (Name, Description, Category, Price, Status, CreatedAt) VALUES (?, ?, ?, ?, ?, ?)";
                PreparedStatement pst = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                pst.setString(1, nameField.getText().trim());
                pst.setString(2, descriptionField.getText().trim());
                pst.setString(3, categoryField.getText().trim());
                pst.setDouble(4, price);
                pst.setString(5, status);
                pst.setTimestamp(6, new Timestamp(new Date().getTime()));
                
                int rowsAffected = pst.executeUpdate();
                if (rowsAffected > 0) {
                    ResultSet rs = pst.getGeneratedKeys();
                    if (rs.next()) {
                        showSuccess("Service added successfully with ID: " + rs.getInt(1));
                    } else {
                        showSuccess("Service added successfully!");
                    }
                    clearFields();
                    loadServices();
                }
            }
        } catch (NumberFormatException ex) {
            showWarning("Please enter a valid price!");
        } catch (SQLException ex) {
            showError("Database Error: " + ex.getMessage());
        } catch (Exception ex) {
            showError("Error: " + ex.getMessage());
        }
    }

    private void updateService() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a service to update!");
            return;
        }

        int id = (int) model.getValueAt(selectedRow, 0);
        
        // Validation
        if (nameField.getText().trim().isEmpty()) {
            showWarning("Service Name is required!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to update service #" + id + "?",
            "Confirm Update", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                double price = Double.parseDouble(priceField.getText().trim());
                
                try (Connection con = DBConnection.getConnection()) {
                    String sql = "UPDATE Service SET Name=?, Description=?, Category=?, Price=?, Status=? WHERE ServiceID=?";
                    PreparedStatement pst = con.prepareStatement(sql);
                    pst.setString(1, nameField.getText().trim());
                    pst.setString(2, descriptionField.getText().trim());
                    pst.setString(3, categoryField.getText().trim());
                    pst.setDouble(4, price);
                    pst.setString(5, statusField.getText().trim());
                    pst.setInt(6, id);
                    
                    int rowsAffected = pst.executeUpdate();
                    if (rowsAffected > 0) {
                        showSuccess("Service updated successfully!");
                        loadServices();
                    }
                }
            } catch (NumberFormatException ex) {
                showWarning("Please enter a valid price!");
            } catch (SQLException ex) {
                showError("Database Error: " + ex.getMessage());
            } catch (Exception ex) {
                showError("Error: " + ex.getMessage());
            }
        }
    }

    private void deleteService() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a service to delete!");
            return;
        }

        int id = (int) model.getValueAt(selectedRow, 0);
        String serviceName = model.getValueAt(selectedRow, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete service: " + serviceName + " (ID: " + id + ")?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection con = DBConnection.getConnection()) {
                String sql = "DELETE FROM Service WHERE ServiceID=?";
                PreparedStatement pst = con.prepareStatement(sql);
                pst.setInt(1, id);
                
                int rowsAffected = pst.executeUpdate();
                if (rowsAffected > 0) {
                    showSuccess("Service deleted successfully!");
                    clearFields();
                    loadServices();
                }
            } catch (SQLException ex) {
                showError("Database Error: " + ex.getMessage());
            } catch (Exception ex) {
                showError("Error: " + ex.getMessage());
            }
        }
    }

    // ======== PUBLIC METHOD FOR MAIN DASHBOARD ========
    public void loadServices() {
        try (Connection con = DBConnection.getConnection()) {
            model.setRowCount(0);
            String sql = "SELECT * FROM Service ORDER BY Name";
            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();
            
            int count = 0;
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("ServiceID"),
                    rs.getString("Name"),
                    rs.getString("Description"),
                    rs.getString("Category"),
                    rs.getDouble("Price"),
                    rs.getString("Status")
                });
                count++;
            }
            
            if (count == 0) {
                model.addRow(new Object[]{"", "No services found", "", "", "", ""});
            }
            
            showSuccess(count + " services loaded successfully!");
            
        } catch (SQLException ex) {
            showError("Database Error: " + ex.getMessage());
        } catch (Exception ex) {
            showError("Error loading services: " + ex.getMessage());
        }
    }
    
    // ======== PUBLIC METHOD FOR MAIN DASHBOARD ========
    public void clearFields() {
        nameField.setText("");
        descriptionField.setText("");
        categoryField.setText("");
        priceField.setText("");
        statusField.setText("Active");
        table.clearSelection();
    }

    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Warning", JOptionPane.WARNING_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}