package com.hams.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Point;
import java.awt.event.ActionEvent; // Add this import
import java.awt.event.ActionListener; // Add this import

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

public class ToastMessage {
    public static void showToast(Component parent, String message, Color bgColor) {
        final JDialog toast = new JDialog();
        toast.setUndecorated(true);
        toast.setBackground(new Color(0, 0, 0, 0));
        
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(bgColor);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        JLabel messageLabel = new JLabel(message);
        messageLabel.setForeground(Color.WHITE);
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        panel.add(messageLabel);
        toast.add(panel);
        toast.pack();
        
        // Position above bottom center
        Point parentLoc = parent.getLocationOnScreen();
        Dimension parentSize = parent.getSize();
        Dimension toastSize = toast.getSize();
        
        int x = parentLoc.x + (parentSize.width - toastSize.width) / 2;
        int y = parentLoc.y + parentSize.height - toastSize.height - 50;
        
        toast.setLocation(x, y);
        toast.setVisible(true);
        
        // Auto-close after 3 seconds - FIXED VERSION
        Timer timer = new Timer(3000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                toast.dispose();
            }
        });
        timer.setRepeats(false); // Important: don't repeat
        timer.start();
    }
}