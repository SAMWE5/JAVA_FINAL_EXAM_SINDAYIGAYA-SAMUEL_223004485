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

public class ReservationPanel extends JPanel {
    private JTextField guestIdField, roomIdField, checkInField, checkOutField, statusField, totalField;
    private JComboBox<String> statusComboBox;
    private JTable table;
    private DefaultTableModel model;
    private JButton addBtn, updateBtn, deleteBtn, loadBtn, clearBtn;

    public ReservationPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Title Panel
        JLabel title = new JLabel("Reservation Management", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(new Color(44, 62, 80));
        add(title, BorderLayout.NORTH);

        // Input Panel
        JPanel inputPanel = createInputPanel();
        add(inputPanel, BorderLayout.CENTER);

        // Table
        setupTable();
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Reservation List"));
        add(tableScroll, BorderLayout.CENTER);

        // Buttons Panel
        JPanel btnPanel = createButtonPanel();
        add(btnPanel, BorderLayout.SOUTH);
        
        // Add table selection listener
        setupTableSelectionListener();
        
        // Load reservations automatically
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                loadReservations();
            }
        });
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Reservation Information"),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        panel.setBackground(new Color(248, 249, 250));

        guestIdField = createStyledTextField();
        roomIdField = createStyledTextField();
        checkInField = createStyledTextField();
        checkOutField = createStyledTextField();
        totalField = createStyledTextField();
        
        // Status ComboBox
        String[] statuses = {"Confirmed", "Pending", "Cancelled", "Checked-In", "Checked-Out"};
        statusComboBox = new JComboBox<>(statuses);
        statusComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusComboBox.setBackground(Color.WHITE);

        // Set default date to today
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String today = sdf.format(new Date());
        checkInField.setText(today);

        panel.add(createStyledLabel("Guest ID *:"));
        panel.add(guestIdField);
        panel.add(createStyledLabel("Room ID *:"));
        panel.add(roomIdField);
        panel.add(createStyledLabel("Check-in Date (YYYY-MM-DD) *:"));
        panel.add(checkInField);
        panel.add(createStyledLabel("Check-out Date (YYYY-MM-DD):"));
        panel.add(checkOutField);
        panel.add(createStyledLabel("Total Amount ($):"));
        panel.add(totalField);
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
            new String[]{"ID", "Guest ID", "Room ID", "Check-in", "Check-out", "Total", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0 || columnIndex == 1 || columnIndex == 2) return Integer.class;
                if (columnIndex == 5) return Double.class;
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

        addBtn = createStyledButton("Add Reservation", new Color(46, 204, 113));
        updateBtn = createStyledButton("Update Reservation", new Color(241, 196, 15));
        deleteBtn = createStyledButton("Delete Reservation", new Color(231, 76, 60));
        loadBtn = createStyledButton("Load Reservations", new Color(52, 152, 219));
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
                addReservation();
            }
        });
        
        updateBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateReservation();
            }
        });
        
        deleteBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteReservation();
            }
        });
        
        loadBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadReservations();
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
                    
                    Object guestId = model.getValueAt(selectedRow, 1);
                    guestIdField.setText(guestId != null ? guestId.toString() : "");
                    
                    Object roomId = model.getValueAt(selectedRow, 2);
                    roomIdField.setText(roomId != null ? roomId.toString() : "");
                    
                    checkInField.setText(getStringValue(selectedRow, 3));
                    checkOutField.setText(getStringValue(selectedRow, 4));
                    
                    Object totalObj = model.getValueAt(selectedRow, 5);
                    totalField.setText(totalObj != null ? totalObj.toString() : "");
                    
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

    private void addReservation() {
        // Validation
        if (guestIdField.getText().trim().isEmpty()) {
            showWarning("Guest ID is required!");
            guestIdField.requestFocus();
            return;
        }
        
        if (roomIdField.getText().trim().isEmpty()) {
            showWarning("Room ID is required!");
            roomIdField.requestFocus();
            return;
        }
        
        if (checkInField.getText().trim().isEmpty()) {
            showWarning("Check-in date is required!");
            checkInField.requestFocus();
            return;
        }

        try {
            int guestId = Integer.parseInt(guestIdField.getText().trim());
            int roomId = Integer.parseInt(roomIdField.getText().trim());
            double total = totalField.getText().trim().isEmpty() ? 0.0 : 
                Double.parseDouble(totalField.getText().trim());
            
            // Date validation
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            java.util.Date checkInDate = sdf.parse(checkInField.getText().trim());
            java.sql.Date sqlCheckIn = new java.sql.Date(checkInDate.getTime());
            
            java.sql.Date sqlCheckOut = null;
            if (!checkOutField.getText().trim().isEmpty()) {
                java.util.Date checkOutDate = sdf.parse(checkOutField.getText().trim());
                sqlCheckOut = new java.sql.Date(checkOutDate.getTime());
                
                // Check if check-out is after check-in
                if (!checkOutDate.after(checkInDate)) {
                    showWarning("Check-out date must be after check-in date!");
                    return;
                }
            }

            String status = (String) statusComboBox.getSelectedItem();

            try (Connection con = DBConnection.getConnection()) {
                // Check if guest exists
                if (!recordExists(con, "Guest", guestId)) {
                    showWarning("Guest ID " + guestId + " does not exist!");
                    return;
                }
                
                // Check if room exists
                if (!recordExists(con, "Room", roomId)) {
                    showWarning("Room ID " + roomId + " does not exist!");
                    return;
                }

                String sql = "INSERT INTO Reservation (GuestID, RoomID, CheckInDate, CheckOutDate, TotalAmount, Status, CreatedAt) " +
                           "VALUES (?, ?, ?, ?, ?, ?, ?)";
                PreparedStatement pst = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                pst.setInt(1, guestId);
                pst.setInt(2, roomId);
                pst.setDate(3, sqlCheckIn);
                if (sqlCheckOut != null) {
                    pst.setDate(4, sqlCheckOut);
                } else {
                    pst.setNull(4, Types.DATE);
                }
                pst.setDouble(5, total);
                pst.setString(6, status);
                pst.setTimestamp(7, new Timestamp(new Date().getTime()));
                
                int rowsAffected = pst.executeUpdate();
                if (rowsAffected > 0) {
                    ResultSet rs = pst.getGeneratedKeys();
                    if (rs.next()) {
                        showSuccess("Reservation added successfully with ID: " + rs.getInt(1));
                    } else {
                        showSuccess("Reservation added successfully!");
                    }
                    clearFields();
                    loadReservations();
                }
            }
        } catch (NumberFormatException ex) {
            showWarning("Please enter valid numbers for Guest ID, Room ID, and Total Amount!");
        } catch (java.text.ParseException ex) {
            showWarning("Please enter dates in YYYY-MM-DD format!");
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

    private void updateReservation() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a reservation to update!");
            return;
        }

        int id = (int) model.getValueAt(selectedRow, 0);
        
        // Validation
        if (guestIdField.getText().trim().isEmpty() || roomIdField.getText().trim().isEmpty()) {
            showWarning("Guest ID and Room ID are required!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to update reservation #" + id + "?",
            "Confirm Update", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                int guestId = Integer.parseInt(guestIdField.getText().trim());
                int roomId = Integer.parseInt(roomIdField.getText().trim());
                double total = Double.parseDouble(totalField.getText().trim());
                
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                java.sql.Date sqlCheckIn = new java.sql.Date(sdf.parse(checkInField.getText().trim()).getTime());
                
                java.sql.Date sqlCheckOut = null;
                if (!checkOutField.getText().trim().isEmpty()) {
                    sqlCheckOut = new java.sql.Date(sdf.parse(checkOutField.getText().trim()).getTime());
                }
                
                String status = (String) statusComboBox.getSelectedItem();

                try (Connection con = DBConnection.getConnection()) {
                    String sql = "UPDATE Reservation SET GuestID=?, RoomID=?, CheckInDate=?, CheckOutDate=?, TotalAmount=?, Status=? WHERE ReservationID=?";
                    PreparedStatement pst = con.prepareStatement(sql);
                    pst.setInt(1, guestId);
                    pst.setInt(2, roomId);
                    pst.setDate(3, sqlCheckIn);
                    if (sqlCheckOut != null) {
                        pst.setDate(4, sqlCheckOut);
                    } else {
                        pst.setNull(4, Types.DATE);
                    }
                    pst.setDouble(5, total);
                    pst.setString(6, status);
                    pst.setInt(7, id);
                    
                    int rowsAffected = pst.executeUpdate();
                    if (rowsAffected > 0) {
                        showSuccess("Reservation updated successfully!");
                        loadReservations();
                    }
                }
            } catch (NumberFormatException ex) {
                showWarning("Please enter valid numbers for Guest ID, Room ID, and Total Amount!");
            } catch (java.text.ParseException ex) {
                showWarning("Please enter dates in YYYY-MM-DD format!");
            } catch (SQLException ex) {
                showError("Database Error: " + ex.getMessage());
            } catch (Exception ex) {
                showError("Error: " + ex.getMessage());
            }
        }
    }

    private void deleteReservation() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a reservation to delete!");
            return;
        }

        int id = (int) model.getValueAt(selectedRow, 0);
        String guestId = model.getValueAt(selectedRow, 1).toString();
        String roomId = model.getValueAt(selectedRow, 2).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete reservation #" + id + " (Guest: " + guestId + ", Room: " + roomId + ")?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection con = DBConnection.getConnection()) {
                String sql = "DELETE FROM Reservation WHERE ReservationID=?";
                PreparedStatement pst = con.prepareStatement(sql);
                pst.setInt(1, id);
                
                int rowsAffected = pst.executeUpdate();
                if (rowsAffected > 0) {
                    showSuccess("Reservation deleted successfully!");
                    clearFields();
                    loadReservations();
                }
            } catch (SQLException ex) {
                showError("Database Error: " + ex.getMessage());
            } catch (Exception ex) {
                showError("Error: " + ex.getMessage());
            }
        }
    }

    // ======== PUBLIC METHOD FOR MAIN DASHBOARD ========
    public void loadReservations() {
        try (Connection con = DBConnection.getConnection()) {
            model.setRowCount(0);
            String sql = "SELECT * FROM Reservation ORDER BY CheckInDate DESC";
            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();
            
            int count = 0;
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("ReservationID"),
                    rs.getInt("GuestID"),
                    rs.getInt("RoomID"),
                    rs.getDate("CheckInDate"),
                    rs.getDate("CheckOutDate"),
                    rs.getDouble("TotalAmount"),
                    rs.getString("Status")
                });
                count++;
            }
            
            if (count == 0) {
                model.addRow(new Object[]{"", "No reservations found", "", "", "", "", ""});
            }
            
            showSuccess(count + " reservations loaded successfully!");
            
        } catch (SQLException ex) {
            showError("Database Error: " + ex.getMessage());
        } catch (Exception ex) {
            showError("Error loading reservations: " + ex.getMessage());
        }
    }
    
    // ======== PUBLIC METHOD FOR MAIN DASHBOARD ========
    public void clearFields() {
        guestIdField.setText("");
        roomIdField.setText("");
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String today = sdf.format(new Date());
        checkInField.setText(today);
        
        checkOutField.setText("");
        totalField.setText("0.00");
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