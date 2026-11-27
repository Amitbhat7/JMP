package ui;

import dao.StudentDAO;
import model.Student;
import utils.CSVExporter;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Reports Panel.
 * Visualizes department-wise breakdown, semester-wise breakdown,
 * and provides one-click CSV report export.
 */
public class Reports extends JPanel {

    private final StudentDAO studentDAO;
    private final MainFrame mainFrame;

    private DefaultTableModel deptTableModel;
    private DefaultTableModel semTableModel;
    private JLabel lblTotalReportStudents;

    public Reports(StudentDAO studentDAO, MainFrame mainFrame) {
        this.studentDAO = studentDAO;
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(0, 18));
        setBackground(UITheme.BG_LIGHT);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        initComponents();
        loadReportsData();
    }

    private void initComponents() {
        // 1. Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JPanel titleBlock = new JPanel(new GridLayout(2, 1, 0, 4));
        titleBlock.setOpaque(false);
        JLabel title = new JLabel("Enrollment Reports & Statistics");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Department distribution, semester breakdown, and institutional export tools.");
        subtitle.setFont(UITheme.FONT_BODY);
        subtitle.setForeground(UITheme.TEXT_MUTED);

        titleBlock.add(title);
        titleBlock.add(subtitle);
        headerPanel.add(titleBlock, BorderLayout.WEST);

        // Header Actions
        JPanel headerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        headerActions.setOpaque(false);

        JButton btnRefresh = UITheme.createSecondaryButton("🔄 Refresh");
        btnRefresh.addActionListener(e -> loadReportsData());

        JButton btnExportSummary = UITheme.createSecondaryButton("📊 Export Summary (CSV)");
        btnExportSummary.addActionListener(e -> exportSummaryCsv());

        JButton btnExport = UITheme.createSuccessButton("📥 Export All Students (CSV)");
        btnExport.addActionListener(e -> exportCsv());

        headerActions.add(btnRefresh);
        headerActions.add(btnExportSummary);
        headerActions.add(btnExport);
        headerPanel.add(headerActions, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // 2. Center Content inside a split/grid layout
        JPanel centerGrid = new JPanel(new GridLayout(1, 2, 20, 0));
        centerGrid.setOpaque(false);

        // Left Panel: Department Breakdown
        JPanel deptCard = UITheme.createCardPanel();
        deptCard.setLayout(new BorderLayout(0, 12));

        JLabel deptTitle = new JLabel("Department-wise Student Count");
        deptTitle.setFont(UITheme.FONT_SUBTITLE);
        deptTitle.setForeground(UITheme.TEXT_PRIMARY);
        deptCard.add(deptTitle, BorderLayout.NORTH);

        String[] deptCols = {"Department Name", "Students", "Share (%)"};
        deptTableModel = new DefaultTableModel(deptCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable deptTable = new JTable(deptTableModel);
        UITheme.styleTable(deptTable);

        // Right align counts and percentages
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        deptTable.getColumnModel().getColumn(1).setCellRenderer(rightRenderer);
        deptTable.getColumnModel().getColumn(2).setCellRenderer(rightRenderer);

        deptCard.add(UITheme.createModernScrollPane(deptTable), BorderLayout.CENTER);
        centerGrid.add(deptCard);

        // Right Panel: Semester Breakdown
        JPanel semCard = UITheme.createCardPanel();
        semCard.setLayout(new BorderLayout(0, 12));

        JLabel semTitle = new JLabel("Semester-wise Student Count");
        semTitle.setFont(UITheme.FONT_SUBTITLE);
        semTitle.setForeground(UITheme.TEXT_PRIMARY);
        semCard.add(semTitle, BorderLayout.NORTH);

        String[] semCols = {"Semester", "Enrolled Students", "Percentage (%)"};
        semTableModel = new DefaultTableModel(semCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable semTable = new JTable(semTableModel);
        UITheme.styleTable(semTable);

        semTable.getColumnModel().getColumn(1).setCellRenderer(rightRenderer);
        semTable.getColumnModel().getColumn(2).setCellRenderer(rightRenderer);

        semCard.add(UITheme.createModernScrollPane(semTable), BorderLayout.CENTER);
        centerGrid.add(semCard);

        add(centerGrid, BorderLayout.CENTER);

        // Bottom Summary Bar
        JPanel bottomBar = UITheme.createCardPanel();
        bottomBar.setLayout(new BorderLayout());
        lblTotalReportStudents = new JLabel("Total Active Students in Database: Calculating...");
        lblTotalReportStudents.setFont(UITheme.FONT_BODY_BOLD);
        lblTotalReportStudents.setForeground(UITheme.TEXT_PRIMARY);
        bottomBar.add(lblTotalReportStudents, BorderLayout.WEST);

        add(bottomBar, BorderLayout.SOUTH);
    }

    /**
     * Loads live data from MySQL and computes percentages.
     */
    public void loadReportsData() {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            int total = 0;
            Map<String, Integer> deptCounts;
            Map<Integer, Integer> semCounts;

            @Override
            protected Void doInBackground() throws Exception {
                total = studentDAO.getTotalStudentsCount();
                deptCounts = studentDAO.getStudentCountByDepartment();
                semCounts = studentDAO.getStudentCountBySemester();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    lblTotalReportStudents.setText("Total Active Students in Database: " + total);

                    // Update Dept Table
                    deptTableModel.setRowCount(0);
                    for (Map.Entry<String, Integer> entry : deptCounts.entrySet()) {
                        double pct = total > 0 ? (entry.getValue() * 100.0 / total) : 0;
                        deptTableModel.addRow(new Object[]{
                                entry.getKey(),
                                entry.getValue(),
                                String.format("%.1f%%", pct)
                        });
                    }

                    // Update Sem Table
                    semTableModel.setRowCount(0);
                    for (Map.Entry<Integer, Integer> entry : semCounts.entrySet()) {
                        double pct = total > 0 ? (entry.getValue() * 100.0 / total) : 0;
                        semTableModel.addRow(new Object[]{
                                "Semester " + entry.getKey(),
                                entry.getValue(),
                                String.format("%.1f%%", pct)
                        });
                    }
                } catch (Exception e) {
                    lblTotalReportStudents.setText("Error generating reports: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void exportCsv() {
        SwingWorker<List<Student>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Student> doInBackground() throws SQLException {
                return studentDAO.getAllStudents();
            }

            @Override
            protected void done() {
                try {
                    List<Student> students = get();
                    if (students.isEmpty()) {
                        JOptionPane.showMessageDialog(Reports.this,
                                "No student records found to export.",
                                "Empty Database",
                                JOptionPane.WARNING_MESSAGE);
                        return;
                    }

                    JFileChooser chooser = new JFileChooser();
                    chooser.setDialogTitle("Save Students Report as CSV");
                    chooser.setSelectedFile(new File("student_management_report.csv"));

                    int result = chooser.showSaveDialog(Reports.this);
                    if (result == JFileChooser.APPROVE_OPTION) {
                        File targetFile = chooser.getSelectedFile();
                        int count = CSVExporter.exportToCSV(students, targetFile);
                        JOptionPane.showMessageDialog(Reports.this,
                                "Report exported successfully!\n\n" +
                                        "• Total Records: " + count + "\n" +
                                        "• Saved Location: " + targetFile.getAbsolutePath(),
                                "Export Complete",
                                JOptionPane.INFORMATION_MESSAGE);
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(Reports.this,
                            "Failed to export CSV: " + e.getMessage(),
                            "Export Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void exportSummaryCsv() {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            int total = 0;
            Map<String, Integer> deptCounts;
            Map<Integer, Integer> semCounts;

            @Override
            protected Void doInBackground() throws Exception {
                total = studentDAO.getTotalStudentsCount();
                deptCounts = studentDAO.getStudentCountByDepartment();
                semCounts = studentDAO.getStudentCountBySemester();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JFileChooser chooser = new JFileChooser();
                    chooser.setDialogTitle("Save Department & Semester Summary as CSV");
                    chooser.setSelectedFile(new File("student_enrollment_summary.csv"));

                    int result = chooser.showSaveDialog(Reports.this);
                    if (result == JFileChooser.APPROVE_OPTION) {
                        File targetFile = chooser.getSelectedFile();
                        CSVExporter.exportSummaryToCSV(deptCounts, semCounts, total, targetFile);
                        JOptionPane.showMessageDialog(Reports.this,
                                "Institutional summary report exported successfully!\n\n" +
                                        "• Saved Location: " + targetFile.getAbsolutePath(),
                                "Export Complete",
                                JOptionPane.INFORMATION_MESSAGE);
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(Reports.this,
                            "Failed to export summary report: " + e.getMessage(),
                            "Export Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
}
