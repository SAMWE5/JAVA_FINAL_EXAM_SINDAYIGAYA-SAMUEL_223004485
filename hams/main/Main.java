package com.hams.main;

import javax.swing.SwingUtilities;
import com.hams.ui.LoginForm;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    // Set a clean, modern look
                    for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                        if ("Nimbus".equals(info.getName())) {
                            javax.swing.UIManager.setLookAndFeel(info.getClassName());
                            break;
                        }
                    }
                } catch (Exception e) {
                    System.out.println("Default Look and Feel applied.");
                }

                // Launch the login form
                new LoginForm().setVisible(true);
            }
        });
    }
}
