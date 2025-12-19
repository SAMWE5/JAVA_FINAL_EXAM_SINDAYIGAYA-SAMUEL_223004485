package com.hams.ui;

import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.JTextField;

public class ValidatedTextField extends JTextField {
    private boolean isValid = true;
    
    public ValidatedTextField(int columns) {
        super(columns);
        addFocusListener(new FocusAdapter() {
            public void focusLost(FocusEvent e) {
                validateInput();
            }
        });
    }
    
    private void validateInput() {
        String text = getText().trim();
        
        if (text.isEmpty()) {
            showError("This field is required");
        } else if (getName() != null && getName().equals("email") && !isValidEmail(text)) {
            showError("Please enter a valid email address");
        } else if (getName() != null && getName().equals("phone") && !isValidPhone(text)) {
            showError("Please enter a valid phone number");
        } else {
            showSuccess();
        }
    }
    
    private boolean isValidEmail(String email) {
        // Email regex pattern
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        Pattern pattern = Pattern.compile(emailRegex);
        return pattern.matcher(email).matches();
    }
    
    private boolean isValidPhone(String phone) {
        // Phone regex pattern - allows various formats: 
        // (123) 456-7890, 123-456-7890, 123.456.7890, 1234567890, +1 123 456 7890
        String phoneRegex = "^[\\+]?[0-9\\-\\(\\)\\s\\.]{10,15}$";
        
        // Remove all non-digit characters and check length
        String digitsOnly = phone.replaceAll("[^0-9]", "");
        return digitsOnly.length() >= 10 && digitsOnly.length() <= 15;
    }
    
    private void showError(String message) {
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppColors.DANGER, 2),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        setToolTipText(message);
        isValid = false;
    }
    
    private void showSuccess() {
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppColors.ACCENT, 2),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        setToolTipText(null);
        isValid = true;
    }
    
    public boolean isValidInput() {
        return isValid;
    }
    
    // Optional: Method to manually trigger validation
    public void validateField() {
        validateInput();
    }
    
    // Optional: Method to get validation message
    public String getValidationMessage() {
        return getToolTipText();
    }
}