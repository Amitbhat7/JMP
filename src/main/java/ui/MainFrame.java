package ui;

import config.DatabaseConnection;
import dao.StudentDAO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.HashMap;
import java.util.Map;

/**
 * Main Application Window.
 * Houses the professional dark blue sidebar navigation,
 * top brand identity, and CardLayout containing all views.
 */
public class MainFrame extends JFrame {

    private final StudentDAO studentDAO;

    private JPanel contentCards;
    private CardLayout cardLayout;

    // View Panels
    private Dashboard dashboardPanel;
    private AddStudent addStudentPanel;
    private ViewStudents viewStudentsPanel;
    private UpdateStudent updateStudentPanel;
    private Reports reportsPanel;

    // Sidebar navigation buttons
    private final Map<String, JButton> navButtons = new HashMap<>();
    private String currentView = "DASHBOARD";

    public MainFrame() {
        this.studentDAO = new StudentDAO();

        setTitle("Student Management System - Academic Administration Portal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 800);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);

        initComponents();

        // Check initial database connectivity
        checkDbStatusOnLaunch();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // 1. Sidebar Navigation (West)
        JPanel sidebar = createSidebar();
        add(sidebar, BorderLayout.WEST);

        // 2. Central Content Area (CardLayout)
        cardLayout = new CardLayout();
        contentCards = new JPanel(cardLayout);
        contentCards.setBackground(UITheme.BG_LIGHT);

        dashboardPanel = new Dashboard(studentDAO, this);
        addStudentPanel = new AddStudent(studentDAO, this);
        viewStudentsPanel = new ViewStudents(studentDAO, this);
        updateStudentPanel = new UpdateStudent(studentDAO, this);
        reportsPanel = new Reports(studentDAO, this);

        contentCards.add(dashboardPanel, "DASHBOARD");
        contentCards.add(addStudentPanel, "ADD_STUDENT");
        contentCards.add(viewStudentsPanel, "VIEW_STUDENTS");
        contentCards.add(updateStudentPanel, "UPDATE_STUDENT");
        contentCards.add(reportsPanel, "REPORTS");

        add(contentCards, BorderLayout.CENTER);

        // Activate Dashboard by default
        updateNavSelection("DASHBOARD");
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BorderLayout());
        sidebar.setBackground(UITheme.PRIMARY_DARK);
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setBorder(new EmptyBorder(24, 16, 24, 16));

        // Brand Banner at top of sidebar
        JPanel brandPanel = new JPanel();
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));
        brandPanel.setOpaque(false);
        brandPanel.setBorder(new EmptyBorder(0, 8, 28, 8));

        JLabel logoLabel = new JLabel("SMS PORTAL");
        logoLabel.setIcon(UITheme.createNavIcon("LOGO"));
        logoLabel.setIconTextGap(10);
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        logoLabel.setForeground(Color.WHITE);

        JLabel subLogo = new JLabel("Student Management System");
        subLogo.setFont(UITheme.FONT_SMALL);
        subLogo.setForeground(new Color(148, 163, 184)); // Slate 400

        brandPanel.add(logoLabel);
        brandPanel.add(Box.createVerticalStrut(4));
        brandPanel.add(subLogo);

        sidebar.add(brandPanel, BorderLayout.NORTH);

        // Nav Menu items in center
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setOpaque(false);

        menuPanel.add(createNavButton("Dashboard", "DASHBOARD", "DASHBOARD"));
        menuPanel.add(Box.createVerticalStrut(8));
        menuPanel.add(createNavButton("Add Student", "ADD", "ADD_STUDENT"));
        menuPanel.add(Box.createVerticalStrut(8));
        menuPanel.add(createNavButton("View Students", "VIEW", "VIEW_STUDENTS"));
        menuPanel.add(Box.createVerticalStrut(8));
        menuPanel.add(createNavButton("Search Students", "SEARCH", "SEARCH"));
        menuPanel.add(Box.createVerticalStrut(8));
        menuPanel.add(createNavButton("Reports & Export", "REPORTS", "REPORTS"));
        menuPanel.add(Box.createVerticalStrut(8));
        menuPanel.add(createNavButton("DB Settings", "SETTINGS", "DB_SETTINGS"));

        sidebar.add(menuPanel, BorderLayout.CENTER);

        // Footer in sidebar
        JPanel footerPanel = new JPanel();
        footerPanel.setLayout(new BoxLayout(footerPanel, BoxLayout.Y_AXIS));
        footerPanel.setOpaque(false);
        footerPanel.setBorder(new EmptyBorder(12, 8, 0, 8));

        JLabel userBadge = new JLabel("● Admin Portal");
        userBadge.setFont(UITheme.FONT_SMALL);
        userBadge.setForeground(UITheme.SUCCESS_GREEN);

        JLabel verBadge = new JLabel("v1.0.0 (MySQL + JDBC)");
        verBadge.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        verBadge.setForeground(new Color(148, 163, 184));

        footerPanel.add(userBadge);
        footerPanel.add(Box.createVerticalStrut(2));
        footerPanel.add(verBadge);

        sidebar.add(footerPanel, BorderLayout.SOUTH);

        return sidebar;
    }

    private JButton createNavButton(String text, String iconType, String viewId) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (viewId.equals(currentView)) {
                    g2.setColor(UITheme.SIDEBAR_ACTIVE);
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                } else if (getModel().isRollover()) {
                    g2.setColor(UITheme.SIDEBAR_HOVER);
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };

        btn.setIcon(UITheme.createNavIcon(iconType));
        btn.setIconTextGap(12);
        btn.setFont(UITheme.FONT_BODY_BOLD);
        btn.setForeground(UITheme.TEXT_LIGHT);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(12, 16, 12, 16));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Short.MAX_VALUE, 44));

        btn.addActionListener(e -> {
            if ("DB_SETTINGS".equals(viewId)) {
                new DatabaseConfigDialog(this).setVisible(true);
            } else if ("SEARCH".equals(viewId)) {
                showView("VIEW_STUDENTS");
                viewStudentsPanel.focusSearch();
            } else {
                showView(viewId);
            }
        });

        navButtons.put(viewId, btn);
        return btn;
    }

    private void updateNavSelection(String activeView) {
        this.currentView = activeView;
        for (JButton b : navButtons.values()) {
            b.repaint();
        }
    }

    /**
     * Switches the active center view panel.
     */
    public void showView(String viewName) {
        updateNavSelection(viewName);
        cardLayout.show(contentCards, viewName);

        // Auto-refresh when navigating to views
        if ("DASHBOARD".equals(viewName)) {
            dashboardPanel.loadDashboardData();
        } else if ("VIEW_STUDENTS".equals(viewName)) {
            viewStudentsPanel.loadStudents();
        } else if ("REPORTS".equals(viewName)) {
            reportsPanel.loadReportsData();
        }
    }

    /**
     * Loads a student into the UpdateStudent panel and navigates to it.
     */
    public void openUpdateStudent(int studentId) {
        updateStudentPanel.loadStudent(studentId);
        showView("UPDATE_STUDENT");
    }

    /**
     * Refreshes all loaded views across the application.
     */
    public void refreshAllData() {
        dashboardPanel.loadDashboardData();
        viewStudentsPanel.loadStudents();
        reportsPanel.loadReportsData();
    }

    private void checkDbStatusOnLaunch() {
        SwingUtilities.invokeLater(() -> {
            if (!DatabaseConnection.isConnected()) {
                int option = JOptionPane.showOptionDialog(
                        this,
                        "Could not connect to MySQL database (" + DatabaseConnection.getDbName() + "):\n\n" +
                                DatabaseConnection.getLastError() + "\n\n" +
                                "Would you like to configure your MySQL connection credentials now?",
                        "Database Connection Notice",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE,
                        null,
                        new Object[]{"Open DB Settings", "Continue in Offline Mode"},
                        "Open DB Settings"
                );

                if (option == JOptionPane.YES_OPTION) {
                    new DatabaseConfigDialog(this).setVisible(true);
                }
            }
        });
    }
}
