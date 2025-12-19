package com.hams.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class SummaryCard extends JPanel {
    public SummaryCard(String title, String value, Color color, String icon) {
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(206, 212, 218), 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(Color.DARK_GRAY);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(color);
        
        // You can add icons here
        // JLabel iconLabel = new JLabel(new ImageIcon(icon));
        
        add(titleLabel, BorderLayout.NORTH);
        add(valueLabel, BorderLayout.CENTER);
        // add(iconLabel, BorderLayout.EAST);
        
        // Add hover effect
        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                setBackground(new Color(248, 249, 250));
            }
            public void mouseExited(MouseEvent e) {
                setBackground(Color.WHITE);
            }
        });
    }
}

// Usage in dashboard - This should be in a separate class/method:
/*
public class DashboardPanel extends JPanel {
    public DashboardPanel() {
        setLayout(new BorderLayout());
        
        JPanel summaryPanel = new JPanel(new GridLayout(2, 3, 15, 15));
        summaryPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        summaryPanel.add(new SummaryCard("Total Guests", "1,234", AppColors.PRIMARY, ""));
        summaryPanel.add(new SummaryCard("Occupied Rooms", "45", AppColors.SECONDARY, ""));
        summaryPanel.add(new SummaryCard("Available Rooms", "12", AppColors.ACCENT, ""));
        summaryPanel.add(new SummaryCard("Pending Reservations", "8", AppColors.WARNING, ""));
        summaryPanel.add(new SummaryCard("Today's Revenue", "$5,678", new Color(155, 89, 182), ""));
        summaryPanel.add(new SummaryCard("Staff On Duty", "15", new Color(52, 73, 94), ""));
        
        add(summaryPanel, BorderLayout.CENTER);
    }
}
*/