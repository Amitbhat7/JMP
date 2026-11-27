package ui;

import config.DatabaseConnection;
import dao.StudentDAO;
import model.Student;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.SQLException;
import java.util.List;

/**
 * Dashboard Panel displaying real-time student statistics,
 * analytical KPI cards, recent additions table, and quick actions.
 */
public class Dashboard extends JPanel {

    private final StudentDAO studentDAO;
    private final MainFrame mainFrame;

    // Stat card labels
    private JLabel lblTotalStudents;
    private JLabel lblMaleStudents;
    private JLabel lblFemaleStudents;
    private JLabel lblTotalDepartments;
    private JLabel lblDbStatus;
    private JPanel offlineBanner;

    // Recent students table
    private JTable recentTable;
    private DefaultTableModel tableModel;

    public Dashboard(StudentDAO studentDAO, MainFrame mainFrame) {
        this.studentDAO = studentDAO;
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(0, 20));
        setBackground(UITheme.BG_LIGHT);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        initComponents();
        loadDashboardData();
    }

    private void initComponents() {
        // Top Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JPanel titleBlock = new JPanel(new GridLayout(2, 1, 0, 4));
        titleBlock.setOpaque(false);
        JLabel title = new JLabel("Student Administration Dashboard");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Real-time admission metrics, department overview, and recent activity.");
        subtitle.setFont(UITheme.FONT_BODY);
        subtitle.setForeground(UITheme.TEXT_MUTED);

        titleBlock.add(title);
        titleBlock.add(subtitle);
        headerPanel.add(titleBlock, BorderLayout.WEST);

        // Header right: DB Status & Refresh
        JPanel headerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        headerActions.setOpaque(false);

        lblDbStatus = new JLabel("● Checking Database...");
        lblDbStatus.setFont(UITheme.FONT_SMALL);
        lblDbStatus.setForeground(UITheme.TEXT_MUTED);
        lblDbStatus.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblDbStatus.setToolTipText("Click to view/change MySQL database configuration");
        lblDbStatus.setBorder(new CompoundBorder(
                new LineBorder(UITheme.CARD_BORDER, 1, true),
                new EmptyBorder(6, 12, 6, 12)
        ));
        lblDbStatus.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                new DatabaseConfigDialog(mainFrame).setVisible(true);
            }
        });

        JButton btnRefresh = UITheme.createSecondaryButton("Refresh Data");
        btnRefresh.addActionListener(e -> loadDashboardData());

        headerActions.add(lblDbStatus);
        headerActions.add(btnRefresh);
        headerPanel.add(headerActions, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Center Content: Cards + Recent Table
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setOpaque(false);

        // 1. Stat Cards Row
        JPanel statsRow = new JPanel(new GridLayout(1, 4, 18, 0));
        statsRow.setOpaque(false);
        statsRow.setMaximumSize(new Dimension(Short.MAX_VALUE, 115));
        statsRow.setPreferredSize(new Dimension(800, 115));

        lblTotalStudents = new JLabel("0");
        lblMaleStudents = new JLabel("0");
        lblFemaleStudents = new JLabel("0");
        lblTotalDepartments = new JLabel("0");

        statsRow.add(createStatCard("Total Students", lblTotalStudents, "Total Enrolled", UITheme.ACCENT_BLUE));
        statsRow.add(createStatCard("Male Students", lblMaleStudents, "Enrolled Male", UITheme.PURPLE_ACCENT));
        statsRow.add(createStatCard("Female Students", lblFemaleStudents, "Enrolled Female", UITheme.SUCCESS_GREEN));
        statsRow.add(createStatCard("Departments", lblTotalDepartments, "Active Branches", UITheme.WARNING_AMBER));

        centerPanel.add(statsRow);
        centerPanel.add(Box.createVerticalStrut(14));

        // Offline Warning Banner (shown only when MySQL is unreachable)
        offlineBanner = new JPanel(new BorderLayout(12, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(254, 242, 242));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(new Color(254, 202, 202));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        offlineBanner.setOpaque(false);
        offlineBanner.setBorder(new EmptyBorder(8, 16, 8, 16));
        offlineBanner.setMaximumSize(new Dimension(Short.MAX_VALUE, 46));

        JLabel lblWarn = new JLabel("● MySQL Server is currently offline. Start MySQL on port 3306 or click DB Settings to connect.");
        lblWarn.setFont(UITheme.FONT_BODY);
        lblWarn.setForeground(new Color(185, 28, 28));

        JButton btnOpenSettings = UITheme.createDangerButton("Configure MySQL");
        btnOpenSettings.setPreferredSize(new Dimension(140, 30));
        btnOpenSettings.setFont(UITheme.FONT_SMALL);
        btnOpenSettings.addActionListener(e -> new DatabaseConfigDialog(mainFrame).setVisible(true));

        offlineBanner.add(lblWarn, BorderLayout.CENTER);
        offlineBanner.add(btnOpenSettings, BorderLayout.EAST);
        offlineBanner.setVisible(false);

        centerPanel.add(offlineBanner);
        centerPanel.add(Box.createVerticalStrut(14));

        // 2. Quick Action Bar
        JPanel quickActionsCard = UITheme.createCardPanel();
        quickActionsCard.setLayout(new FlowLayout(FlowLayout.LEFT, 14, 0));
        quickActionsCard.setMaximumSize(new Dimension(Short.MAX_VALUE, 65));

        JLabel actionLabel = new JLabel("Quick Actions:");
        actionLabel.setFont(UITheme.FONT_SECTION);
        actionLabel.setForeground(UITheme.TEXT_PRIMARY);
        quickActionsCard.add(actionLabel);

        JButton btnAdd = UITheme.createPrimaryButton("+ Add New Student");
        btnAdd.addActionListener(e -> mainFrame.showView("ADD_STUDENT"));
        quickActionsCard.add(btnAdd);

        JButton btnView = UITheme.createSecondaryButton("View All Students");
        btnView.addActionListener(e -> mainFrame.showView("VIEW_STUDENTS"));
        quickActionsCard.add(btnView);

        JButton btnReports = UITheme.createSecondaryButton("Reports & Analytics");
        btnReports.addActionListener(e -> mainFrame.showView("REPORTS"));
        quickActionsCard.add(btnReports);

        centerPanel.add(quickActionsCard);
        centerPanel.add(Box.createVerticalStrut(20));

        // 3. Recent Students Card & Table
        JPanel recentPanel = UITheme.createCardPanel();
        recentPanel.setLayout(new BorderLayout(0, 12));

        JPanel recentHeader = new JPanel(new BorderLayout());
        recentHeader.setOpaque(false);
        JLabel recentTitle = new JLabel("Recently Added Students");
        recentTitle.setFont(UITheme.FONT_SUBTITLE);
        recentTitle.setForeground(UITheme.TEXT_PRIMARY);

        JLabel recentHint = new JLabel("Showing up to 8 most recently enrolled students");
        recentHint.setFont(UITheme.FONT_SMALL);
        recentHint.setForeground(UITheme.TEXT_MUTED);

        recentHeader.add(recentTitle, BorderLayout.WEST);
        recentHeader.add(recentHint, BorderLayout.EAST);
        recentPanel.add(recentHeader, BorderLayout.NORTH);

        String[] columns = {"ID", "Full Name", "USN", "Gender", "Department", "Semester", "Date of Birth", "Phone"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Integer.class;         // ID
                if (columnIndex == 6) return java.sql.Date.class;   // Date of Birth
                return String.class;
            }
        };

        recentTable = new JTable(tableModel);
        UITheme.styleTable(recentTable);

        // Double click to view/edit student in ViewStudents
        recentTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2 && recentTable.getSelectedRow() != -1) {
                    int id = (int) tableModel.getValueAt(recentTable.getSelectedRow(), 0);
                    mainFrame.openUpdateStudent(id);
                }
            }
        });

        JScrollPane scrollPane = UITheme.createModernScrollPane(recentTable);
        recentPanel.add(scrollPane, BorderLayout.CENTER);

        centerPanel.add(recentPanel);

        add(centerPanel, BorderLayout.CENTER);
    }

    private JPanel createStatCard(String title, JLabel valueLabel, String subtitle, Color accentColor) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.CARD_BG);
                g2.fill(new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2, 14, 14));
                g2.setColor(UITheme.CARD_BORDER);
                g2.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 3, getHeight() - 3, 14, 14));
                // Accent indicator line on top
                g2.setColor(accentColor);
                g2.fill(new RoundRectangle2D.Float(16, 1, 48, 4, 2, 2));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new GridLayout(3, 1, 0, 2));
        card.setBorder(new EmptyBorder(16, 20, 14, 20));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(UITheme.FONT_BODY_BOLD);
        lblTitle.setForeground(UITheme.TEXT_MUTED);

        valueLabel.setFont(UITheme.FONT_STAT_NUM);
        valueLabel.setForeground(UITheme.TEXT_PRIMARY);

        JLabel lblSub = new JLabel(subtitle);
        lblSub.setFont(UITheme.FONT_SMALL);
        lblSub.setForeground(UITheme.TEXT_MUTED);

        card.add(lblTitle);
        card.add(valueLabel);
        card.add(lblSub);

        return card;
    }

    /**
     * Loads live data from MySQL into the cards and recent table.
     */
    public void loadDashboardData() {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            int total = 0;
            int males = 0;
            int females = 0;
            int departments = 0;
            List<Student> recentStudents = null;
            boolean success = false;
            String errorMsg = null;

            @Override
            protected Void doInBackground() {
                try {
                    total = studentDAO.getTotalStudentsCount();
                    males = studentDAO.getMaleStudentsCount();
                    females = studentDAO.getFemaleStudentsCount();
                    departments = studentDAO.getTotalDepartmentsCount();
                    recentStudents = studentDAO.getRecentStudents(8);
                    success = true;
                } catch (SQLException e) {
                    errorMsg = e.getMessage();
                }
                return null;
            }

            @Override
            protected void done() {
                if (success) {
                    offlineBanner.setVisible(false);
                    lblTotalStudents.setText(String.valueOf(total));
                    lblMaleStudents.setText(String.valueOf(males));
                    lblFemaleStudents.setText(String.valueOf(females));
                    lblTotalDepartments.setText(String.valueOf(departments));

                    lblDbStatus.setText("● MySQL Connected");
                    lblDbStatus.setForeground(UITheme.SUCCESS_GREEN);
                    lblDbStatus.setToolTipText("Connected to MySQL (database: " + DatabaseConnection.getDbName() + ")");

                    tableModel.setRowCount(0);
                    if (recentStudents != null) {
                        for (Student s : recentStudents) {
                            tableModel.addRow(new Object[]{
                                    s.getStudentId(),
                                    s.getFullName(),
                                    s.getUsn(),
                                    s.getGender(),
                                    s.getDepartment(),
                                    "Sem " + s.getSemester(),
                                    s.getDob(),
                                    s.getPhone()
                            });
                        }
                    }
                } else {
                    offlineBanner.setVisible(true);
                    lblTotalStudents.setText("-");
                    lblMaleStudents.setText("-");
                    lblFemaleStudents.setText("-");
                    lblTotalDepartments.setText("-");

                    lblDbStatus.setText("● MySQL Offline (Click to Connect)");
                    lblDbStatus.setForeground(UITheme.DANGER_RED);
                    String cleanError = errorMsg != null ? errorMsg.replaceAll("\\R", " ") : "Connection refused";
                    lblDbStatus.setToolTipText("<html><b>MySQL Connection Failed:</b><br>" + cleanError + "<br><i>Click to configure database</i></html>");
                    tableModel.setRowCount(0);
                }
            }
        };
        worker.execute();
    }
}
