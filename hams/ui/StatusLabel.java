package com.hams.ui;

import java.awt.Color;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

//Color-coded status labels
public class StatusLabel extends JLabel {
 public StatusLabel(String status) {
     super(status);
     setOpaque(true);
     setHorizontalAlignment(SwingConstants.CENTER);
     setFont(new Font("Segoe UI", Font.BOLD, 11));
     setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
     
     switch(status.toLowerCase()) {
         case "available": case "confirmed": case "paid":
             setBackground(new Color(46, 204, 113));
             setForeground(Color.WHITE);
             break;
         case "occupied": case "checked-in":
             setBackground(new Color(52, 152, 219));
             setForeground(Color.WHITE);
             break;
         case "maintenance": case "pending":
             setBackground(new Color(241, 196, 15));
             setForeground(Color.BLACK);
             break;
         case "cancelled": case "overdue":
             setBackground(new Color(231, 76, 60));
             setForeground(Color.WHITE);
             break;
         default:
             setBackground(Color.LIGHT_GRAY);
             setForeground(Color.BLACK);
     }
 }
}
