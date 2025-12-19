package com.hams.ui;

import java.awt.BorderLayout;
import java.awt.Frame;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;

public class LoadingDialog extends JDialog {
    
    public LoadingDialog(JDialog parent, String message) {
        super(parent, "Please Wait", true);
        initializeUI(message);
    }
    
    public LoadingDialog(Frame parent, String message) {
        super(parent, "Please Wait", true);
        initializeUI(message);
    }
    
    private void initializeUI(String message) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Loading animation
        JProgressBar progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        
        JLabel messageLabel = new JLabel(message, SwingConstants.CENTER);
        
        panel.add(messageLabel, BorderLayout.NORTH);
        panel.add(progressBar, BorderLayout.CENTER);
        
        add(panel);
        setSize(300, 120);
        setLocationRelativeTo(getParent());
        setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE); // Prevent closing during operation
    }
}