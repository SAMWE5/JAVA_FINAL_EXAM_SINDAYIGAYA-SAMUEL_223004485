package com.hams.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import db.DBConnection;

public class MainDashboard extends JFrame {
    private JTabbedPane tabbedPane;
    
    // Modern color scheme
    private static final Color PRIMARY = new Color(41, 128, 185);    // Blue
    private static final Color SECONDARY = new Color(52, 152, 219);  // Light Blue
    private static final Color ACCENT = new Color(46, 204, 113);     // Green
    private static final Color DANGER = new Color(231, 76, 60);      // Red
    private static final Color WARNING = new Color(241, 196, 15);    // Yellow
    private static final Color DARK = new Color(44, 62, 80);         // Dark Blue
    private static final Color LIGHT = new Color(248, 249, 250);     // Light Gray

    public MainDashboard() {
        setTitle("Hospitality Management System - Dashboard");
        setSize(1300, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        
        // Apply modern look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        initializeComponents();
        setupMenuBar();
        
        // Test database connection on startup
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                testDatabaseConnection();
            }
        });
    }

    private void initializeComponents() {
        // === HEADER PANEL ===
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // === MAIN CONTENT - TABBED PANE ===
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        // Add all management panels to tabs
        tabbedPane.addTab("🏠 Dashboard", createDashboardPanel());
        tabbedPane.addTab("👥 Guest Management", new GuestPanel());
        tabbedPane.addTab("🏨 Room Management", new RoomPanel());
        tabbedPane.addTab("📅 Reservation Management", new ReservationPanel());
        tabbedPane.addTab("🛎️ Service Management", new ServicePanel());
        tabbedPane.addTab("💰 Invoice Management", new InvoicePanel());
        
        // Set dashboard as default
        tabbedPane.setSelectedIndex(0);
        
        add(tabbedPane, BorderLayout.CENTER);

        // === STATUS BAR ===
        JPanel statusPanel = createStatusPanel();
        add(statusPanel, BorderLayout.SOUTH);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(DARK);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // Title
        JLabel titleLabel = new JLabel("🏨 Hospitality Management System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        // User info (placeholder)
        JLabel userLabel = new JLabel("Welcome, Admin");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        userLabel.setForeground(Color.WHITE);
        userLabel.setIcon(new ImageIcon("user_icon.png")); // Add your icon
        headerPanel.add(userLabel, BorderLayout.EAST);

        return headerPanel;
    }

    private JPanel createDashboardPanel() {
        JPanel dashboardPanel = new JPanel(new BorderLayout(10, 10));
        dashboardPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        dashboardPanel.setBackground(LIGHT);

        // Dashboard title
        JLabel dashboardTitle = new JLabel("System Overview", SwingConstants.CENTER);
        dashboardTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        dashboardTitle.setForeground(DARK);
        dashboardPanel.add(dashboardTitle, BorderLayout.NORTH);

        // Statistics cards
        JPanel statsPanel = createStatisticsPanel();
        dashboardPanel.add(statsPanel, BorderLayout.CENTER);

        // Quick actions
        JPanel actionsPanel = createQuickActionsPanel();
        dashboardPanel.add(actionsPanel, BorderLayout.SOUTH);

        return dashboardPanel;
    }

    private JPanel createStatisticsPanel() {
        JPanel statsPanel = new JPanel(new GridLayout(2, 3, 15, 15));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        statsPanel.setBackground(LIGHT);

        // Stat card 1: Total Guests
        statsPanel.add(createStatCard("👥 Total Guests", "0", PRIMARY, "guests_icon.png"));
        
        // Stat card 2: Available Rooms
        statsPanel.add(createStatCard("🏨 Available Rooms", "0", ACCENT, "rooms_icon.png"));
        
        // Stat card 3: Active Reservations
        statsPanel.add(createStatCard("📅 Active Reservations", "0", WARNING, "reservations_icon.png"));
        
        // Stat card 4: Pending Invoices
        statsPanel.add(createStatCard("💰 Pending Invoices", "0", DANGER, "invoices_icon.png"));
        
        // Stat card 5: Active Services
        statsPanel.add(createStatCard("🛎️ Active Services", "0", SECONDARY, "services_icon.png"));
        
        // Stat card 6: Occupancy Rate
        statsPanel.add(createStatCard("📊 Occupancy Rate", "0%", new Color(155, 89, 182), "occupancy_icon.png"));

        return statsPanel;
    }

    private JPanel createStatCard(String title, String value, Color color, String iconPath) {
        final JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(206, 212, 218), 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        // Icon (placeholder)
        JLabel iconLabel = new JLabel(title.substring(0, 2)); // Emoji as placeholder
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        // Title
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(Color.DARK_GRAY);
        
        // Value
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(color);
        
        // Layout
        JPanel contentPanel = new JPanel(new BorderLayout(5, 5));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.add(iconLabel, BorderLayout.NORTH);
        contentPanel.add(titleLabel, BorderLayout.CENTER);
        contentPanel.add(valueLabel, BorderLayout.SOUTH);
        
        card.add(contentPanel, BorderLayout.CENTER);
        
        // Add click listener to refresh stats
        card.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                card.setBackground(new Color(240, 240, 240));
            }
            public void mouseExited(MouseEvent e) {
                card.setBackground(Color.WHITE);
            }
            public void mouseClicked(MouseEvent e) {
                refreshStatistics();
            }
        });
        
        return card;
    }

    private JPanel createQuickActionsPanel() {
        JPanel actionsPanel = new JPanel(new GridLayout(1, 5, 15, 15));
        actionsPanel.setBorder(BorderFactory.createTitledBorder("Quick Actions"));
        actionsPanel.setBackground(LIGHT);

        // Quick action buttons
        actionsPanel.add(createQuickActionButton("Add New Guest", "➕", PRIMARY, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tabbedPane.setSelectedIndex(1); // Switch to Guest tab
                // You can trigger add action on GuestPanel if needed
            }
        }));

        actionsPanel.add(createQuickActionButton("Book Room", "🏨", ACCENT, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tabbedPane.setSelectedIndex(3); // Switch to Reservation tab
            }
        }));

        actionsPanel.add(createQuickActionButton("Check Database", "🔍", WARNING, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                testDatabaseConnection();
            }
        }));

        actionsPanel.add(createQuickActionButton("Generate Report", "📊", SECONDARY, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showToast("Report generation feature coming soon!", ACCENT);
            }
        }));

        actionsPanel.add(createQuickActionButton("System Settings", "⚙️", DARK, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showToast("Settings panel coming soon!", ACCENT);
            }
        }));

        return actionsPanel;
    }

    private JButton createQuickActionButton(String text, String icon, final Color color, ActionListener listener) {
        final JButton button = new JButton("<html><center>" + icon + "<br>" + text + "</center></html>");
        button.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setVerticalTextPosition(SwingConstants.BOTTOM);
        button.setHorizontalTextPosition(SwingConstants.CENTER);
        
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(color.darker());
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(color);
            }
        });
        
        button.addActionListener(listener);
        return button;
    }

    private void setupMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        // File Menu
        JMenu fileMenu = new JMenu("File");
        fileMenu.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JMenuItem refreshItem = new JMenuItem("Refresh All");
        refreshItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshAllPanels();
            }
        });
        
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        
        fileMenu.add(refreshItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        
        // View Menu
        JMenu viewMenu = new JMenu("View");
        viewMenu.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JCheckBoxMenuItem showStatsItem = new JCheckBoxMenuItem("Show Statistics", true);
        JCheckBoxMenuItem showActionsItem = new JCheckBoxMenuItem("Show Quick Actions", true);
        
        viewMenu.add(showStatsItem);
        viewMenu.add(showActionsItem);
        
        // Help Menu
        JMenu helpMenu = new JMenu("Help");
        helpMenu.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(MainDashboard.this,
                    "Hospitality Management System v1.0\n\n" +
                    "A comprehensive system for managing hotel operations\n" +
                    "including guests, rooms, reservations, and billing.",
                    "About", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        
        helpMenu.add(aboutItem);
        
        menuBar.add(fileMenu);
        menuBar.add(viewMenu);
        menuBar.add(Box.createHorizontalGlue()); // Push help to right
        menuBar.add(helpMenu);
        
        setJMenuBar(menuBar);
    }

    private JPanel createStatusPanel() {
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(206, 212, 218)),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        statusPanel.setBackground(LIGHT);

        JLabel statusLabel = new JLabel("Ready");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        
        JLabel dbStatusLabel = new JLabel("Database: Not Connected");
        dbStatusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        dbStatusLabel.setForeground(DANGER);
        
        statusPanel.add(statusLabel, BorderLayout.WEST);
        statusPanel.add(dbStatusLabel, BorderLayout.EAST);
        
        return statusPanel;
    }

    private void testDatabaseConnection() {
        // This runs in background to avoid freezing GUI
        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                try {
                    Connection con = DBConnection.getConnection();
                    boolean connected = con != null && !con.isClosed();
                    if (con != null) con.close();
                    return connected;
                } catch (Exception ex) {
                    return false;
                }
            }
            
            @Override
            protected void done() {
                try {
                    boolean connected = get();
                    if (connected) {
                        showToast("✅ Database connected successfully!", ACCENT);
                        refreshStatistics();
                    } else {
                        showToast("❌ Database connection failed!", DANGER);
                    }
                } catch (Exception ex) {
                    showToast("❌ Error testing database: " + ex.getMessage(), DANGER);
                }
            }
        };
        worker.execute();
    }

    private void refreshStatistics() {
        // This would update the statistics cards with real data
        // For now, we'll just show a message
        showToast("Statistics refreshed!", ACCENT);
        
        // TODO: Implement actual data fetching for each stat card
        // Example: Get count of guests, available rooms, etc.
    }

    private void refreshAllPanels() {
        int currentTab = tabbedPane.getSelectedIndex();
        
        // Refresh each panel
        for (int i = 0; i < tabbedPane.getTabCount(); i++) {
            Component comp = tabbedPane.getComponentAt(i);
            if (comp instanceof GuestPanel) {
                ((GuestPanel) comp).loadGuests();
            } else if (comp instanceof RoomPanel) {
                ((RoomPanel) comp).loadRooms();
            } else if (comp instanceof ReservationPanel) {
                ((ReservationPanel) comp).loadReservations();
            } else if (comp instanceof ServicePanel) {
                ((ServicePanel) comp).loadServices();
            } else if (comp instanceof InvoicePanel) {
                ((InvoicePanel) comp).loadInvoices();
            }
        }
        
        // Return to current tab
        tabbedPane.setSelectedIndex(currentTab);
        showToast("All panels refreshed successfully!", ACCENT);
    }

    private void showToast(final String message, final Color bgColor) {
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
        
        Point loc = getLocationOnScreen();
        Dimension size = getSize();
        Dimension toastSize = toast.getSize();
        
        int x = loc.x + (size.width - toastSize.width) / 2;
        int y = loc.y + size.height - toastSize.height - 100;
        
        toast.setLocation(x, y);
        toast.setVisible(true);
        
        Timer timer = new Timer(3000, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                toast.dispose();
            }
        });
        timer.setRepeats(false);
        timer.start();
    }

    // Main method to test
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

                MainDashboard dashboard = new MainDashboard();
                dashboard.setVisible(true);
            }
        });
    }
}