package com.hams.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

// Complete StyledButton class
public class StyledButton extends JButton {
    private Color bgColor;
    private Color originalColor;

    public StyledButton(String text, Color backgroundColor) {
        super(text);
        this.bgColor = backgroundColor;
        this.originalColor = backgroundColor;
        
        // Initial styling
        setBackground(bgColor);
        setForeground(Color.WHITE);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(true);
        
        // Add hover effects
        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                setBackground(bgColor.darker());
            }
            
            public void mouseExited(MouseEvent e) {
                setBackground(bgColor);
            }
            
            public void mousePressed(MouseEvent e) {
                setBackground(bgColor.darker().darker());
            }
            
            public void mouseReleased(MouseEvent e) {
                setBackground(bgColor.darker());
            }
        });
    }
    
    // Optional: Method to update color if needed
    public void setButtonColor(Color newColor) {
        this.bgColor = newColor;
        setBackground(bgColor);
    }


// Usage remains the same:
JButton btnSave = new StyledButton("Save", AppColors.ACCENT);
JButton btnDelete = new StyledButton("Delete", AppColors.DANGER);
JButton btnRefresh = new StyledButton("Refresh", AppColors.SECONDARY);}