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

public class RoomPanel extends JPanel {
    private JTextField roomNumberField, typeField, descriptionField, priceField, capacityField, statusField;
    private JTable table;
    private DefaultTableModel model;
    private JButton addBtn, updateBtn, deleteBtn, loadBtn, clearBtn;

    public RoomPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Title Panel
        JLabel title = new JLabel("Room Management", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(new Color(44, 62, 80));
        add(title, BorderLayout.NORTH);

        // Input Panel
        JPanel inputPanel = createInputPanel();
        add(inputPanel, BorderLayout.CENTER);

        // Table
        setupTable();
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Room List"));
        add(tableScroll, BorderLayout.CENTER);

        // Buttons Panel
        JPanel btnPanel = createButtonPanel();
        add(btnPanel, BorderLayout.SOUTH);
        
        // Add table selection listener
        setupTableSelectionListener();
        
        // Load rooms automatically
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                loadRooms();
            }
        });
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Room Information"),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        panel.setBackground(new Color(248, 249, 250));

        roomNumberField = createStyledTextField();
        typeField = createStyledTextField();
        descriptionField = createStyledTextField();
        priceField = createStyledTextField();
        capacityField = createStyledTextField();
        statusField = createStyledTextField();

        panel.add(createStyledLabel("Room Number *:"));
        panel.add(roomNumberField);
        panel.add(createStyledLabel("Room Type *:"));
        panel.add(typeField);
        panel.add(createStyledLabel("Description:"));
        panel.add(descriptionField);
        panel.add(createStyledLabel("Price per Night ($):"));
        panel.add(priceField);
        panel.add(createStyledLabel("Capacity (persons):"));
        panel.add(capacityField);
        panel.add(createStyledLabel("Status (Available/Occupied):"));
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
            new String[]{"ID", "Room Number", "Type", "Description", "Price", "Capacity", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Integer.class;
                if (columnIndex == 4 || columnIndex == 5) return Double.class;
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

        addBtn = createStyledButton("Add Room", new Color(46, 204, 113));
        updateBtn = createStyledButton("Update Room", new Color(241, 196, 15));
        deleteBtn = createStyledButton("Delete Room", new Color(231, 76, 60));
        loadBtn = createStyledButton("Load Rooms", new Color(52, 152, 219));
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
                addRoom();
            }
        });
        
        updateBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateRoom();
            }
        });
        
        deleteBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteRoom();
            }
        });
        
        loadBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadRooms();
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
                    roomNumberField.setText(getStringValue(selectedRow, 1));
                    typeField.setText(getStringValue(selectedRow, 2));
                    descriptionField.setText(getStringValue(selectedRow, 3));
                    
                    Object priceObj = model.getValueAt(selectedRow, 4);
                    priceField.setText(priceObj != null ? priceObj.toString() : "");
                    
                    Object capacityObj = model.getValueAt(selectedRow, 5);
                    capacityField.setText(capacityObj != null ? capacityObj.toString() : "");
                    
                    statusField.setText(getStringValue(selectedRow, 6));
                }
            }
        });
    }

    private String getStringValue(int row, int column) {
        Object value = model.getValueAt(row, column);
        return value != null ? value.toString() : "";
    }

    private void addRoom() {
        // Validation
        if (roomNumberField.getText().trim().isEmpty()) {
            showWarning("Room Number is required!");
            roomNumberField.requestFocus();
            return;
        }
        
        if (typeField.getText().trim().isEmpty()) {
            showWarning("Room Type is required!");
            typeField.requestFocus();
            return;
        }
        
        try {
            // Validate numeric fields
            double price = 0.0;
            if (!priceField.getText().trim().isEmpty()) {
                price = Double.parseDouble(priceField.getText().trim());
                if (price < 0) {
                    showWarning("Price must be positive!");
                    priceField.requestFocus();
                    return;
                }
            }
            
            int capacity = 1;
            if (!capacityField.getText().trim().isEmpty()) {
                capacity = Integer.parseInt(capacityField.getText().trim());
                if (capacity <= 0) {
                    showWarning("Capacity must be at least 1!");
                    capacityField.requestFocus();
                    return;
                }
            }
            
            String status = statusField.getText().trim();
            if (status.isEmpty()) {
                status = "Available";
            }

            try (Connection con = DBConnection.getConnection()) {
                String sql = "INSERT INTO Room (RoomNumber, Type, Description, Price, Capacity, Status, CreatedAt) VALUES (?, ?, ?, ?, ?, ?, ?)";
                PreparedStatement pst = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                pst.setString(1, roomNumberField.getText().trim());
                pst.setString(2, typeField.getText().trim());
                pst.setString(3, descriptionField.getText().trim());
                pst.setDouble(4, price);
                pst.setInt(5, capacity);
                pst.setString(6, status);
                pst.setTimestamp(7, new Timestamp(new Date().getTime()));
                
                int rowsAffected = pst.executeUpdate();
                if (rowsAffected > 0) {
                    ResultSet rs = pst.getGeneratedKeys();
                    if (rs.next()) {
                        showSuccess("Room added successfully with ID: " + rs.getInt(1));
                    } else {
                        showSuccess("Room added successfully!");
                    }
                    clearFields();
                    loadRooms();
                }
            }
        } catch (NumberFormatException ex) {
            showWarning("Please enter valid numbers for price and capacity!");
        } catch (SQLException ex) {
            showError("Database Error: " + ex.getMessage());
        } catch (Exception ex) {
            showError("Error: " + ex.getMessage());
        }
    }

    private void updateRoom() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a room to update!");
            return;
        }

        int id = (int) model.getValueAt(selectedRow, 0);
        
        // Validation
        if (roomNumberField.getText().trim().isEmpty()) {
            showWarning("Room Number is required!");
            return;
        }
        
        if (typeField.getText().trim().isEmpty()) {
            showWarning("Room Type is required!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to update room #" + id + "?",
            "Confirm Update", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                double price = Double.parseDouble(priceField.getText().trim());
                int capacity = Integer.parseInt(capacityField.getText().trim());
                
                try (Connection con = DBConnection.getConnection()) {
                    String sql = "UPDATE Room SET RoomNumber=?, Type=?, Description=?, Price=?, Capacity=?, Status=? WHERE RoomID=?";
                    PreparedStatement pst = con.prepareStatement(sql);
                    pst.setString(1, roomNumberField.getText().trim());
                    pst.setString(2, typeField.getText().trim());
                    pst.setString(3, descriptionField.getText().trim());
                    pst.setDouble(4, price);
                    pst.setInt(5, capacity);
                    pst.setString(6, statusField.getText().trim());
                    pst.setInt(7, id);
                    
                    int rowsAffected = pst.executeUpdate();
                    if (rowsAffected > 0) {
                        showSuccess("Room updated successfully!");
                        loadRooms();
                    }
                }
            } catch (NumberFormatException ex) {
                showWarning("Please enter valid numbers for price and capacity!");
            } catch (SQLException ex) {
                showError("Database Error: " + ex.getMessage());
            } catch (Exception ex) {
                showError("Error: " + ex.getMessage());
            }
        }
    }

    private void deleteRoom() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a room to delete!");
            return;
        }

        int id = (int) model.getValueAt(selectedRow, 0);
        String roomNumber = model.getValueAt(selectedRow, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete room: " + roomNumber + " (ID: " + id + ")?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection con = DBConnection.getConnection()) {
                String sql = "DELETE FROM Room WHERE RoomID=?";
                PreparedStatement pst = con.prepareStatement(sql);
                pst.setInt(1, id);
                
                int rowsAffected = pst.executeUpdate();
                if (rowsAffected > 0) {
                    showSuccess("Room deleted successfully!");
                    clearFields();
                    loadRooms();
                }
            } catch (SQLException ex) {
                showError("Database Error: " + ex.getMessage());
            } catch (Exception ex) {
                showError("Error: " + ex.getMessage());
            }
        }
    }

    // ======== PUBLIC METHOD FOR MAIN DASHBOARD ========
    public void loadRooms() {
        try (Connection con = DBConnection.getConnection()) {
            model.setRowCount(0);
            String sql = "SELECT * FROM Room ORDER BY RoomNumber";
            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();
            
            int count = 0;
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("RoomID"),
                    rs.getString("RoomNumber"),
                    rs.getString("Type"),
                    rs.getString("Description"),
                    rs.getDouble("Price"),
                    rs.getInt("Capacity"),
                    rs.getString("Status")
                });
                count++;
            }
            
            if (count == 0) {
                model.addRow(new Object[]{"", "No rooms found", "", "", "", "", ""});
            }
            
            showSuccess(count + " rooms loaded successfully!");
            
        } catch (SQLException ex) {
            showError("Database Error: " + ex.getMessage());
        } catch (Exception ex) {
            showError("Error loading rooms: " + ex.getMessage());
        }
    }
    
    // ======== PUBLIC METHOD FOR MAIN DASHBOARD ========
    public void clearFields() {
        roomNumberField.setText("");
        typeField.setText("");
        descriptionField.setText("");
        priceField.setText("");
        capacityField.setText("");
        statusField.setText("Available");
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