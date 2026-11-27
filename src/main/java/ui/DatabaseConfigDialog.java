package ui;

import config.DatabaseConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Interactive Dialog for configuring MySQL connection credentials at runtime.
 * Allows testing the connection and initializing database schema on demand.
 */
public class DatabaseConfigDialog extends JDialog {

    private final MainFrame mainFrame;

    private JTextField txtHost;
    private JTextField txtPort;
    private JTextField txtDbName;
    private JTextField txtUser;
    private JPasswordField txtPass;
    private JLabel lblStatus;

    public DatabaseConfigDialog(MainFrame parent) {
        super(parent, "Database Configuration & Setup", true);
        this.mainFrame = parent;

        setSize(480, 480);
        setLocationRelativeTo(parent);
        setResizable(false);
        setLayout(new BorderLayout());

        initComponents();
    }

    private void initComponents() {
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Header
        JLabel lblTitle = new JLabel("MySQL Connection Settings");
        lblTitle.setFont(UITheme.FONT_SUBTITLE);
        lblTitle.setForeground(UITheme.TEXT_PRIMARY);

        JLabel lblDesc = new JLabel("<html>Configure your local MySQL credentials. The settings are saved into <b>database.properties</b>.</html>");
        lblDesc.setFont(UITheme.FONT_BODY);
        lblDesc.setForeground(UITheme.TEXT_MUTED);

        contentPanel.add(lblTitle);
        contentPanel.add(Box.createVerticalStrut(4));
        contentPanel.add(lblDesc);
        contentPanel.add(Box.createVerticalStrut(18));

        // Form Fields
        txtHost = UITheme.createTextField();
        txtHost.setText(DatabaseConnection.getHost());
        contentPanel.add(createFieldRow("MySQL Host:", txtHost));

        txtPort = UITheme.createTextField();
        txtPort.setText(String.valueOf(DatabaseConnection.getPort()));
        contentPanel.add(createFieldRow("Port Number:", txtPort));

        txtDbName = UITheme.createTextField();
        txtDbName.setText(DatabaseConnection.getDbName());
        contentPanel.add(createFieldRow("Database Name:", txtDbName));

        txtUser = UITheme.createTextField();
        txtUser.setText(DatabaseConnection.getUsername());
        contentPanel.add(createFieldRow("Username:", txtUser));

        txtPass = new JPasswordField(DatabaseConnection.getPassword());
        txtPass.setFont(UITheme.FONT_BODY);
        txtPass.setBorder(txtHost.getBorder());
        contentPanel.add(createFieldRow("Password:", txtPass));

        // Status Label
        lblStatus = new JLabel("Status: Ready to test connection");
        lblStatus.setFont(UITheme.FONT_SMALL);
        lblStatus.setForeground(UITheme.TEXT_MUTED);
        contentPanel.add(lblStatus);
        contentPanel.add(Box.createVerticalStrut(12));

        add(contentPanel, BorderLayout.CENTER);

        // Buttons Bar
        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        btnBar.setBackground(UITheme.BG_LIGHT);

        JButton btnTest = UITheme.createSecondaryButton("Test Connection");
        btnTest.addActionListener(e -> testConn());

        JButton btnInit = UITheme.createSecondaryButton("Auto-Create Tables");
        btnInit.setToolTipText("Creates the student_management database and students table if missing");
        btnInit.addActionListener(e -> initDatabase());

        JButton btnSave = UITheme.createPrimaryButton("Save & Apply");
        btnSave.addActionListener(e -> saveConfig());

        btnBar.add(btnTest);
        btnBar.add(btnInit);
        btnBar.add(btnSave);

        add(btnBar, BorderLayout.SOUTH);
    }

    private JPanel createFieldRow(String labelText, JComponent field) {
        JPanel row = new JPanel(new BorderLayout(8, 2));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Short.MAX_VALUE, 58));

        JLabel label = UITheme.createFieldLabel(labelText);
        label.setFont(UITheme.FONT_BODY_BOLD);
        row.add(label, BorderLayout.NORTH);
        row.add(field, BorderLayout.CENTER);
        row.add(Box.createVerticalStrut(6), BorderLayout.SOUTH);
        return row;
    }

    private void testConn() {
        lblStatus.setText("Testing connection...");
        lblStatus.setForeground(UITheme.TEXT_MUTED);

        String host = txtHost.getText().trim();
        int port = parsePort();
        String db = txtDbName.getText().trim();
        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword());

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                return DatabaseConnection.testConnection(host, port, db, user, pass);
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        lblStatus.setText("✓ Connection Successful! Connected to MySQL.");
                        lblStatus.setForeground(UITheme.SUCCESS_GREEN);
                    } else {
                        lblStatus.setText("✗ Failed: " + DatabaseConnection.getLastError());
                        lblStatus.setForeground(UITheme.DANGER_RED);
                    }
                } catch (Exception ex) {
                    lblStatus.setText("✗ Error: " + ex.getMessage());
                    lblStatus.setForeground(UITheme.DANGER_RED);
                }
            }
        };
        worker.execute();
    }

    private void initDatabase() {
        lblStatus.setText("Initializing database schema on MySQL...");
        lblStatus.setForeground(UITheme.TEXT_MUTED);

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                // First save temporary credentials so init uses them
                DatabaseConnection.saveProperties(
                        txtHost.getText().trim(),
                        parsePort(),
                        txtDbName.getText().trim(),
                        txtUser.getText().trim(),
                        new String(txtPass.getPassword())
                );
                return DatabaseConnection.initializeSchemaIfMissing();
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        lblStatus.setText("✓ Database and 'students' table initialized successfully!");
                        lblStatus.setForeground(UITheme.SUCCESS_GREEN);
                        JOptionPane.showMessageDialog(DatabaseConfigDialog.this,
                                "Database 'student_management' and table 'students' are ready!",
                                "Database Initialized",
                                JOptionPane.INFORMATION_MESSAGE);
                        mainFrame.refreshAllData();
                    } else {
                        lblStatus.setText("✗ Init failed: " + DatabaseConnection.getLastError());
                        lblStatus.setForeground(UITheme.DANGER_RED);
                    }
                } catch (Exception ex) {
                    lblStatus.setText("✗ Error: " + ex.getMessage());
                    lblStatus.setForeground(UITheme.DANGER_RED);
                }
            }
        };
        worker.execute();
    }

    private void saveConfig() {
        String host = txtHost.getText().trim();
        int port = parsePort();
        String db = txtDbName.getText().trim();
        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword());

        boolean saved = DatabaseConnection.saveProperties(host, port, db, user, pass);
        if (saved) {
            JOptionPane.showMessageDialog(this,
                    "Database settings saved successfully! Reconnecting...",
                    "Settings Saved",
                    JOptionPane.INFORMATION_MESSAGE);
            mainFrame.refreshAllData();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Failed to save settings: " + DatabaseConnection.getLastError(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private int parsePort() {
        try {
            return Integer.parseInt(txtPort.getText().trim());
        } catch (NumberFormatException e) {
            return 3306;
        }
    }
}
