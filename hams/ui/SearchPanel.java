package com.hams.ui;

import java.awt.FlowLayout;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;


public class SearchPanel extends JPanel {
    private JTextField searchField;
    private JComboBox<String> filterCombo;
    
    public SearchPanel(String[] filters, ActionListener searchAction) {
        setLayout(new FlowLayout(FlowLayout.LEFT, 10, 5));
        setBorder(BorderFactory.createTitledBorder("Search & Filter"));
        
        // Search field
        searchField = new JTextField(20);
        searchField.putClientProperty("JTextField.placeholderText", "Search...");
        searchField.addActionListener(searchAction);
        
        // Filter combo
        filterCombo = new JComboBox<>(filters);
        
        // Search button with icon
        JButton searchBtn = new JButton("Search");
        searchBtn.setIcon(new ImageIcon("search_icon.png")); // Add search icon
        
        add(new JLabel("Search:"));
        add(searchField);
        add(new JLabel("Filter by:"));
        add(filterCombo);
        add(searchBtn);
    }
}