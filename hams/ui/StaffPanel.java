package com.hams.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import com.hams.database.DBConnection;

public class StaffPanel extends JPanel {
    private JTextField nameField, identifierField, statusField, locationField, contactField, sinceField;
    private JTable table;
    private DefaultTableModel model;

    public StaffPanel() {
        setLayout(new BorderLayout());

        JLabel title = new JLabel("Staff Management", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        add(title, BorderLayout.NORTH);

        // Input Panel
        JPanel inputPanel = new JPanel(new GridLayout(6, 2, 5, 5));
        nameField = new JTextField();
        identifierField = new JTextField();
        statusField = new JTextField();
        locationField = new JTextField();
        contactField = new JTextField();
        sinceField = new JTextField();

        inputPanel.add(new JLabel("Name:"));
        inputPanel.add(nameField);
        inputPanel.add(new JLabel("Identifier:"));
        inputPanel.add(identifierField);
        inputPanel.add(new JLabel("Status:"));
        inputPanel.add(statusField);
        inputPanel.add(new JLabel("Location:"));
        inputPanel.add(locationField);
        inputPanel.add(new JLabel("Contact:"));
        inputPanel.add(contactField);
        inputPanel.add(new JLabel("Assigned Since (YYYY-MM-DD):"));
        inputPanel.add(sinceField);
        add(inputPanel, BorderLayout.NORTH);

        // Table
        model = new DefaultTableModel(new String[]{"ID", "Name", "Identifier", "Status", "Location", "Contact", "AssignedSince"}, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel();
        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton loadBtn = new JButton("Load");
        btnPanel.add(addBtn);
        btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(loadBtn);
        add(btnPanel, BorderLayout.SOUTH);

        // Event Listeners (Anonymous Inner Classes)
        addBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                addStaff();
            }
        });

        updateBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                updateStaff();
            }
        });

        deleteBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                deleteStaff();
            }
        });

        loadBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loadStaff();
            }
        });
    }

    private void addStaff() {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "INSERT INTO Staff (Name, Identifier, Status, Location, Contact, AssignedSince) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, nameField.getText());
            pst.setString(2, identifierField.getText());
            pst.setString(3, statusField.getText());
            pst.setString(4, locationField.getText());
            pst.setString(5, contactField.getText());
            pst.setString(6, sinceField.getText());
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Staff added successfully!");
            loadStaff();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error adding staff: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateStaff() {
        int selected = table.getSelectedRow();
        if (selected == -1) {
            JOptionPane.showMessageDialog(this, "Select a record to update!");
            return;
        }

        int id = (int) model.getValueAt(selected, 0);

        try (Connection con = DBConnection.getConnection()) {
            String sql = "UPDATE Staff SET Name=?, Identifier=?, Status=?, Location=?, Contact=?, AssignedSince=? WHERE StaffID=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, nameField.getText());
            pst.setString(2, identifierField.getText());
            pst.setString(3, statusField.getText());
            pst.setString(4, locationField.getText());
            pst.setString(5, contactField.getText());
            pst.setString(6, sinceField.getText());
            pst.setInt(7, id);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Staff updated!");
            loadStaff();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error updating staff: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteStaff() {
        int selected = table.getSelectedRow();
        if (selected == -1) {
            JOptionPane.showMessageDialog(this, "Select a record to delete!");
            return;
        }

        int id = (int) model.getValueAt(selected, 0);

        try (Connection con = DBConnection.getConnection()) {
            String sql = "DELETE FROM Staff WHERE StaffID=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setInt(1, id);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Staff deleted!");
            loadStaff();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error deleting staff: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadStaff() {
        try (Connection con = DBConnection.getConnection()) {
            model.setRowCount(0);
            ResultSet rs = con.createStatement().executeQuery("SELECT * FROM Staff");
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("StaffID"),
                        rs.getString("Name"),
                        rs.getString("Identifier"),
                        rs.getString("Status"),
                        rs.getString("Location"),
                        rs.getString("Contact"),
                        rs.getDate("AssignedSince")
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading staff: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
