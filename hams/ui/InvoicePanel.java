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

public class InvoicePanel extends JPanel {
    private JTextField reservationIdField, amountField, dateField, typeField, paymentMethodField;
    private JComboBox<String> statusComboBox;
    private JTable table;
    private DefaultTableModel model;
    private JButton addBtn, updateBtn, deleteBtn, loadBtn, clearBtn;

    public InvoicePanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Title Panel
        JLabel title = new JLabel("Invoice Management", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(new Color(44, 62, 80));
        add(title, BorderLayout.NORTH);

        // Input Panel
        JPanel inputPanel = createInputPanel();
        add(inputPanel, BorderLayout.CENTER);

        // Table
        setupTable();
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Invoice List"));
        add(tableScroll, BorderLayout.CENTER);

        // Buttons Panel
        JPanel btnPanel = createButtonPanel();
        add(btnPanel, BorderLayout.SOUTH);
        
        // Add table selection listener
        setupTableSelectionListener();
        
        // Load invoices automatically
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                loadInvoices();
            }
        });
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Invoice Information"),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        panel.setBackground(new Color(248, 249, 250));

        reservationIdField = createStyledTextField();
        amountField = createStyledTextField();
        dateField = createStyledTextField();
        typeField = createStyledTextField();
        paymentMethodField = createStyledTextField();
        
        // Status ComboBox
        String[] statuses = {"Paid", "Pending", "Overdue", "Cancelled"};
        statusComboBox = new JComboBox<>(statuses);
        statusComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusComboBox.setBackground(Color.WHITE);

        // Set default date to today
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String today = sdf.format(new Date());
        dateField.setText(today);

        panel.add(createStyledLabel("Reservation ID *:"));
        panel.add(reservationIdField);
        panel.add(createStyledLabel("Amount ($) *:"));
        panel.add(amountField);
        panel.add(createStyledLabel("Invoice Date (YYYY-MM-DD) *:"));
        panel.add(dateField);
        panel.add(createStyledLabel("Invoice Type:"));
        panel.add(typeField);
        panel.add(createStyledLabel("Payment Method:"));
        panel.add(paymentMethodField);
        panel.add(createStyledLabel("Status:"));
        panel.add(statusComboBox);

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
            new String[]{"ID", "Reservation ID", "Amount", "Invoice Date", "Type", "Payment Method", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0 || columnIndex == 1) return Integer.class;
                if (columnIndex == 2) return Double.class;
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

        addBtn = createStyledButton("Add Invoice", new Color(46, 204, 113));
        updateBtn = createStyledButton("Update Invoice", new Color(241, 196, 15));
        deleteBtn = createStyledButton("Delete Invoice", new Color(231, 76, 60));
        loadBtn = createStyledButton("Load Invoices", new Color(52, 152, 219));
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
                addInvoice();
            }
        });
        
        updateBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateInvoice();
            }
        });
        
        deleteBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteInvoice();
            }
        });
        
        loadBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadInvoices();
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
                    
                    Object reservationId = model.getValueAt(selectedRow, 1);
                    reservationIdField.setText(reservationId != null ? reservationId.toString() : "");
                    
                    Object amountObj = model.getValueAt(selectedRow, 2);
                    amountField.setText(amountObj != null ? amountObj.toString() : "");
                    
                    dateField.setText(getStringValue(selectedRow, 3));
                    typeField.setText(getStringValue(selectedRow, 4));
                    paymentMethodField.setText(getStringValue(selectedRow, 5));
                    
                    String status = getStringValue(selectedRow, 6);
                    statusComboBox.setSelectedItem(status);
                }
            }
        });
    }

    private String getStringValue(int row, int column) {
        Object value = model.getValueAt(row, column);
        return value != null ? value.toString() : "";
    }

    private void addInvoice() {
        // Validation
        if (reservationIdField.getText().trim().isEmpty()) {
            showWarning("Reservation ID is required!");
            reservationIdField.requestFocus();
            return;
        }
        
        if (amountField.getText().trim().isEmpty()) {
            showWarning("Amount is required!");
            amountField.requestFocus();
            return;
        }
        
        if (dateField.getText().trim().isEmpty()) {
            showWarning("Invoice date is required!");
            dateField.requestFocus();
            return;
        }

        try {
            int reservationId = Integer.parseInt(reservationIdField.getText().trim());
            double amount = Double.parseDouble(amountField.getText().trim());
            
            if (amount <= 0) {
                showWarning("Amount must be greater than 0!");
                amountField.requestFocus();
                return;
            }
            
            // Date validation
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            java.util.Date invoiceDate = sdf.parse(dateField.getText().trim());
            java.sql.Date sqlDate = new java.sql.Date(invoiceDate.getTime());

            String type = typeField.getText().trim();
            if (type.isEmpty()) {
                type = "Room Charge";
            }
            
            String paymentMethod = paymentMethodField.getText().trim();
            if (paymentMethod.isEmpty()) {
                paymentMethod = "Cash";
            }
            
            String status = (String) statusComboBox.getSelectedItem();

            try (Connection con = DBConnection.getConnection()) {
                // Check if reservation exists
                if (!recordExists(con, "Reservation", reservationId)) {
                    showWarning("Reservation ID " + reservationId + " does not exist!");
                    return;
                }

                String sql = "INSERT INTO Invoice (ReservationID, Amount, InvoiceDate, Type, PaymentMethod, Status, CreatedAt) " +
                           "VALUES (?, ?, ?, ?, ?, ?, ?)";
                PreparedStatement pst = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                pst.setInt(1, reservationId);
                pst.setDouble(2, amount);
                pst.setDate(3, sqlDate);
                pst.setString(4, type);
                pst.setString(5, paymentMethod);
                pst.setString(6, status);
                pst.setTimestamp(7, new Timestamp(new Date().getTime()));
                
                int rowsAffected = pst.executeUpdate();
                if (rowsAffected > 0) {
                    ResultSet rs = pst.getGeneratedKeys();
                    if (rs.next()) {
                        showSuccess("Invoice added successfully with ID: " + rs.getInt(1));
                    } else {
                        showSuccess("Invoice added successfully!");
                    }
                    clearFields();
                    loadInvoices();
                }
            }
        } catch (NumberFormatException ex) {
            showWarning("Please enter valid numbers for Reservation ID and Amount!");
        } catch (java.text.ParseException ex) {
            showWarning("Please enter date in YYYY-MM-DD format!");
        } catch (SQLException ex) {
            showError("Database Error: " + ex.getMessage());
        } catch (Exception ex) {
            showError("Error: " + ex.getMessage());
        }
    }

    private boolean recordExists(Connection con, String tableName, int id) throws SQLException {
        String sql = "SELECT COUNT(*) FROM " + tableName + " WHERE " + tableName + "ID = ?";
        PreparedStatement pst = con.prepareStatement(sql);
        pst.setInt(1, id);
        ResultSet rs = pst.executeQuery();
        if (rs.next()) {
            return rs.getInt(1) > 0;
        }
        return false;
    }

    private void updateInvoice() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select an invoice to update!");
            return;
        }

        int id = (int) model.getValueAt(selectedRow, 0);
        
        // Validation
        if (reservationIdField.getText().trim().isEmpty() || amountField.getText().trim().isEmpty()) {
            showWarning("Reservation ID and Amount are required!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to update invoice #" + id + "?",
            "Confirm Update", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                int reservationId = Integer.parseInt(reservationIdField.getText().trim());
                double amount = Double.parseDouble(amountField.getText().trim());
                
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                java.sql.Date sqlDate = new java.sql.Date(sdf.parse(dateField.getText().trim()).getTime());
                
                String type = typeField.getText().trim();
                String paymentMethod = paymentMethodField.getText().trim();
                String status = (String) statusComboBox.getSelectedItem();

                try (Connection con = DBConnection.getConnection()) {
                    String sql = "UPDATE Invoice SET ReservationID=?, Amount=?, InvoiceDate=?, Type=?, PaymentMethod=?, Status=? WHERE InvoiceID=?";
                    PreparedStatement pst = con.prepareStatement(sql);
                    pst.setInt(1, reservationId);
                    pst.setDouble(2, amount);
                    pst.setDate(3, sqlDate);
                    pst.setString(4, type);
                    pst.setString(5, paymentMethod);
                    pst.setString(6, status);
                    pst.setInt(7, id);
                    
                    int rowsAffected = pst.executeUpdate();
                    if (rowsAffected > 0) {
                        showSuccess("Invoice updated successfully!");
                        loadInvoices();
                    }
                }
            } catch (NumberFormatException ex) {
                showWarning("Please enter valid numbers for Reservation ID and Amount!");
            } catch (java.text.ParseException ex) {
                showWarning("Please enter date in YYYY-MM-DD format!");
            } catch (SQLException ex) {
                showError("Database Error: " + ex.getMessage());
            } catch (Exception ex) {
                showError("Error: " + ex.getMessage());
            }
        }
    }

    private void deleteInvoice() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select an invoice to delete!");
            return;
        }

        int id = (int) model.getValueAt(selectedRow, 0);
        String amount = model.getValueAt(selectedRow, 2).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete invoice #" + id + " (Amount: $" + amount + ")?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection con = DBConnection.getConnection()) {
                String sql = "DELETE FROM Invoice WHERE InvoiceID=?";
                PreparedStatement pst = con.prepareStatement(sql);
                pst.setInt(1, id);
                
                int rowsAffected = pst.executeUpdate();
                if (rowsAffected > 0) {
                    showSuccess("Invoice deleted successfully!");
                    clearFields();
                    loadInvoices();
                }
            } catch (SQLException ex) {
                showError("Database Error: " + ex.getMessage());
            } catch (Exception ex) {
                showError("Error: " + ex.getMessage());
            }
        }
    }

    void loadInvoices() {
        try (Connection con = DBConnection.getConnection()) {
            model.setRowCount(0);
            String sql = "SELECT * FROM Invoice ORDER BY InvoiceDate DESC";
            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();
            
            int count = 0;
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("InvoiceID"),
                    rs.getInt("ReservationID"),
                    rs.getDouble("Amount"),
                    rs.getDate("InvoiceDate"),
                    rs.getString("Type"),
                    rs.getString("PaymentMethod"),
                    rs.getString("Status")
                });
                count++;
            }
            
            if (count == 0) {
                model.addRow(new Object[]{"", "No invoices found", "", "", "", "", ""});
            }
            
            showSuccess(count + " invoices loaded successfully!");
            
        } catch (SQLException ex) {
            showError("Database Error: " + ex.getMessage());
        } catch (Exception ex) {
            showError("Error loading invoices: " + ex.getMessage());
        }
    }
    
    private void clearFields() {
        reservationIdField.setText("");
        amountField.setText("");
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String today = sdf.format(new Date());
        dateField.setText(today);
        
        typeField.setText("Room Charge");
        paymentMethodField.setText("Cash");
        statusComboBox.setSelectedIndex(0);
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