package ui;

import dao.StudentDAO;
import model.Student;
import utils.CSVExporter;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.io.File;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * View Students Panel.
 * Features comprehensive search, department/semester filtering,
 * column sorting, table refresh, record editing, and deletion.
 */
public class ViewStudents extends JPanel {

    private final StudentDAO studentDAO;
    private final MainFrame mainFrame;

    private JTable studentTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;

    // Search & Filter controls
    private JTextField txtSearch;
    private JComboBox<String> cmbDeptFilter;
    private JComboBox<String> cmbSemFilter;
    private JComboBox<String> cmbSortBy;
    private JLabel lblRecordCount;

    // Cache of loaded students
    private List<Student> currentStudentList = new ArrayList<>();

    public ViewStudents(StudentDAO studentDAO, MainFrame mainFrame) {
        this.studentDAO = studentDAO;
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(0, 16));
        setBackground(UITheme.BG_LIGHT);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        initComponents();
        loadStudents();
    }

    private void initComponents() {
        // 1. Header & Filter Bar
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setOpaque(false);

        // Header Title Row
        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);

        JPanel titleBlock = new JPanel(new GridLayout(2, 1, 0, 4));
        titleBlock.setOpaque(false);
        JLabel title = new JLabel("Student Directory & Records");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Browse, search, sort, update, and manage all student enrollments.");
        subtitle.setFont(UITheme.FONT_BODY);
        subtitle.setForeground(UITheme.TEXT_MUTED);

        titleBlock.add(title);
        titleBlock.add(subtitle);
        headerRow.add(titleBlock, BorderLayout.WEST);

        // Action Buttons on Top Right
        JPanel actionBtnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionBtnRow.setOpaque(false);

        JButton btnAdd = UITheme.createPrimaryButton("+ Add Student");
        btnAdd.addActionListener(e -> mainFrame.showView("ADD_STUDENT"));

        JButton btnViewDetails = UITheme.createSecondaryButton("👁️ View Details");
        btnViewDetails.addActionListener(e -> viewSelectedStudentDetails());

        JButton btnEdit = UITheme.createSecondaryButton("✏️ Edit Selected");
        btnEdit.addActionListener(e -> editSelectedStudent());

        JButton btnDelete = UITheme.createDangerButton("🗑️ Delete Selected");
        btnDelete.addActionListener(e -> deleteSelectedStudent());

        JButton btnRefresh = UITheme.createSecondaryButton("🔄 Refresh");
        btnRefresh.addActionListener(e -> {
            clearFilters();
            loadStudents();
        });

        JButton btnExport = UITheme.createSuccessButton("📥 Export CSV");
        btnExport.addActionListener(e -> exportToCsv());

        actionBtnRow.add(btnAdd);
        actionBtnRow.add(btnViewDetails);
        actionBtnRow.add(btnEdit);
        actionBtnRow.add(btnDelete);
        actionBtnRow.add(btnRefresh);
        actionBtnRow.add(btnExport);

        headerRow.add(actionBtnRow, BorderLayout.EAST);
        topPanel.add(headerRow);
        topPanel.add(Box.createVerticalStrut(14));

        // 2. Filter Bar Card
        JPanel filterCard = UITheme.createCardPanel();
        filterCard.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 4));

        JLabel lblSearch = new JLabel("Search:");
        lblSearch.setFont(UITheme.FONT_BODY_BOLD);
        lblSearch.setForeground(UITheme.TEXT_PRIMARY);

        txtSearch = UITheme.createTextField();
        txtSearch.setPreferredSize(new Dimension(220, 36));
        txtSearch.setToolTipText("Enter Name, USN, or Student ID");

        JLabel lblDept = new JLabel("Department:");
        lblDept.setFont(UITheme.FONT_BODY_BOLD);
        lblDept.setForeground(UITheme.TEXT_PRIMARY);

        List<String> deptList = new ArrayList<>();
        deptList.add("All Departments");
        for (int i = 1; i < AddStudent.DEPARTMENTS.length; i++) {
            deptList.add(AddStudent.DEPARTMENTS[i]);
        }
        cmbDeptFilter = new JComboBox<>(deptList.toArray(new String[0]));
        styleComboBox(cmbDeptFilter);

        JLabel lblSem = new JLabel("Semester:");
        lblSem.setFont(UITheme.FONT_BODY_BOLD);
        lblSem.setForeground(UITheme.TEXT_PRIMARY);

        List<String> semList = new ArrayList<>();
        semList.add("All Semesters");
        for (int i = 1; i <= 8; i++) {
            semList.add("Semester " + i);
        }
        cmbSemFilter = new JComboBox<>(semList.toArray(new String[0]));
        styleComboBox(cmbSemFilter);

        JButton btnSearch = UITheme.createPrimaryButton("Search");
        btnSearch.addActionListener(e -> performSearch());

        JButton btnClear = UITheme.createSecondaryButton("Reset Filters");
        btnClear.addActionListener(e -> {
            clearFilters();
            loadStudents();
        });

        // Trigger search on Enter press in text field
        txtSearch.addActionListener(e -> performSearch());

        filterCard.add(lblSearch);
        filterCard.add(txtSearch);
        filterCard.add(lblDept);
        filterCard.add(cmbDeptFilter);
        filterCard.add(lblSem);
        filterCard.add(cmbSemFilter);
        filterCard.add(btnSearch);
        filterCard.add(btnClear);

        topPanel.add(filterCard);
        add(topPanel, BorderLayout.NORTH);

        // 3. Center Table Card
        JPanel tableCard = UITheme.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 10));

        // Table Info bar
        JPanel tableHeaderInfo = new JPanel(new BorderLayout());
        tableHeaderInfo.setOpaque(false);

        lblRecordCount = new JLabel("Loading student records...");
        lblRecordCount.setFont(UITheme.FONT_BODY_BOLD);
        lblRecordCount.setForeground(UITheme.TEXT_MUTED);

        JPanel sortPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        sortPanel.setOpaque(false);
        JLabel lblSort = new JLabel("Sort by:");
        lblSort.setFont(UITheme.FONT_SMALL);
        lblSort.setForeground(UITheme.TEXT_MUTED);

        cmbSortBy = new JComboBox<>(new String[]{
                "ID (Newest First)", "ID (Oldest First)", "Name (A-Z)", "Name (Z-A)", "USN (A-Z)", "Department"
        });
        styleComboBox(cmbSortBy);
        cmbSortBy.setPreferredSize(new Dimension(160, 32));
        cmbSortBy.addActionListener(e -> applySort());

        sortPanel.add(lblSort);
        sortPanel.add(cmbSortBy);

        tableHeaderInfo.add(lblRecordCount, BorderLayout.WEST);
        tableHeaderInfo.add(sortPanel, BorderLayout.EAST);
        tableCard.add(tableHeaderInfo, BorderLayout.NORTH);

        String[] columns = {
                "Student ID", "Full Name", "USN", "Gender", "Date of Birth",
                "Email Address", "Phone", "Department", "Semester", "Address"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Integer.class;         // Student ID
                if (columnIndex == 4) return java.sql.Date.class;   // Date of Birth
                if (columnIndex == 8) return Integer.class;         // Semester
                return String.class;
            }
        };

        studentTable = new JTable(tableModel);
        UITheme.styleTable(studentTable);

        rowSorter = new TableRowSorter<>(tableModel);
        studentTable.setRowSorter(rowSorter);

        // Double click on row to edit
        studentTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2 && studentTable.getSelectedRow() != -1) {
                    editSelectedStudent();
                }
            }
        });

        JScrollPane scrollPane = UITheme.createModernScrollPane(studentTable);
        tableCard.add(scrollPane, BorderLayout.CENTER);

        add(tableCard, BorderLayout.CENTER);
    }

    private void styleComboBox(JComboBox<?> box) {
        box.setFont(UITheme.FONT_BODY);
        box.setBackground(Color.WHITE);
        box.setForeground(UITheme.TEXT_PRIMARY);
        box.setBorder(new CompoundBorder(
                new LineBorder(new Color(203, 213, 225), 1, true),
                new EmptyBorder(4, 8, 4, 8)
        ));
    }

    /**
     * Loads all students from MySQL.
     */
    public void loadStudents() {
        SwingWorker<List<Student>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Student> doInBackground() throws Exception {
                return studentDAO.getAllStudents();
            }

            @Override
            protected void done() {
                try {
                    currentStudentList = get();
                    populateTable(currentStudentList);
                } catch (Exception e) {
                    lblRecordCount.setText("Error loading students: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    /**
     * Populates JTable with students list.
     */
    private void populateTable(List<Student> students) {
        tableModel.setRowCount(0);
        for (Student s : students) {
            tableModel.addRow(new Object[]{
                    s.getStudentId(),
                    s.getFullName(),
                    s.getUsn(),
                    s.getGender(),
                    s.getDob(),
                    s.getEmail(),
                    s.getPhone(),
                    s.getDepartment(),
                    s.getSemester(),
                    s.getAddress()
            });
        }
        lblRecordCount.setText("Showing " + students.size() + " student record(s)");
    }

    /**
     * Executes filtered search against MySQL using StudentDAO.
     */
    private void performSearch() {
        String query = txtSearch.getText().trim();
        String dept = (String) cmbDeptFilter.getSelectedItem();
        int semIndex = cmbSemFilter.getSelectedIndex(); // 0 is "All Semesters"
        Integer semester = semIndex > 0 ? semIndex : null;

        SwingWorker<List<Student>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Student> doInBackground() throws Exception {
                return studentDAO.searchStudents(query, dept, semester);
            }

            @Override
            protected void done() {
                try {
                    currentStudentList = get();
                    populateTable(currentStudentList);
                    lblRecordCount.setText("Found " + currentStudentList.size() + " matching student record(s)");
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(ViewStudents.this,
                            "Search failed: " + e.getMessage(),
                            "Search Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void clearFilters() {
        txtSearch.setText("");
        cmbDeptFilter.setSelectedIndex(0);
        cmbSemFilter.setSelectedIndex(0);
    }

    private void applySort() {
        int index = cmbSortBy.getSelectedIndex();
        List<RowSorter.SortKey> sortKeys = new ArrayList<>();
        switch (index) {
            case 0: // ID Newest First (Desc)
                sortKeys.add(new RowSorter.SortKey(0, SortOrder.DESCENDING));
                break;
            case 1: // ID Oldest First (Asc)
                sortKeys.add(new RowSorter.SortKey(0, SortOrder.ASCENDING));
                break;
            case 2: // Name A-Z
                sortKeys.add(new RowSorter.SortKey(1, SortOrder.ASCENDING));
                break;
            case 3: // Name Z-A
                sortKeys.add(new RowSorter.SortKey(1, SortOrder.DESCENDING));
                break;
            case 4: // USN A-Z
                sortKeys.add(new RowSorter.SortKey(2, SortOrder.ASCENDING));
                break;
            case 5: // Department
                sortKeys.add(new RowSorter.SortKey(7, SortOrder.ASCENDING));
                break;
        }
        rowSorter.setSortKeys(sortKeys);
    }

    public void focusSearch() {
        SwingUtilities.invokeLater(() -> {
            txtSearch.requestFocusInWindow();
            txtSearch.selectAll();
        });
    }

    private void viewSelectedStudentDetails() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a student record from the table to view details.",
                    "No Student Selected",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = studentTable.convertRowIndexToModel(selectedRow);
        int studentId = (int) tableModel.getValueAt(modelRow, 0);

        SwingWorker<Student, Void> worker = new SwingWorker<>() {
            @Override
            protected Student doInBackground() throws Exception {
                return studentDAO.getStudentById(studentId);
            }

            @Override
            protected void done() {
                try {
                    Student s = get();
                    if (s != null) {
                        showStudentDetailsDialog(s);
                    } else {
                        JOptionPane.showMessageDialog(ViewStudents.this, "Student record not found.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(ViewStudents.this, "Failed to load details: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void showStudentDetailsDialog(Student s) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Student Details - " + s.getFullName(), true);
        dialog.setSize(520, 560);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);
        dialog.setLayout(new BorderLayout());

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(24, 28, 20, 28));

        // Header
        JLabel lblName = new JLabel(s.getFullName());
        lblName.setFont(UITheme.FONT_TITLE);
        lblName.setForeground(UITheme.TEXT_PRIMARY);

        JLabel lblUsnDept = new JLabel("USN: " + s.getUsn() + "  |  " + s.getDepartment());
        lblUsnDept.setFont(UITheme.FONT_BODY_BOLD);
        lblUsnDept.setForeground(UITheme.ACCENT_BLUE);

        card.add(lblName);
        card.add(Box.createVerticalStrut(4));
        card.add(lblUsnDept);
        card.add(Box.createVerticalStrut(18));

        // Detail items
        card.add(createDetailRow("Student ID (DB PK):", String.valueOf(s.getStudentId())));
        card.add(createDetailRow("Gender:", s.getGender()));
        card.add(createDetailRow("Date of Birth:", s.getDob() != null ? s.getDob().toString() : "N/A"));
        card.add(createDetailRow("Email Address:", s.getEmail()));
        card.add(createDetailRow("Phone Number:", s.getPhone()));
        card.add(createDetailRow("Enrolled Department:", s.getDepartment()));
        card.add(createDetailRow("Current Semester:", "Semester " + s.getSemester()));
        card.add(createDetailRow("Permanent Address:", s.getAddress()));
        card.add(createDetailRow("Enrolled On:", s.getCreatedAt() != null ? s.getCreatedAt().toString() : "N/A"));

        dialog.add(new JScrollPane(card), BorderLayout.CENTER);

        // Dialog Footer Buttons
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        footer.setBackground(UITheme.BG_LIGHT);

        JButton btnEdit = UITheme.createPrimaryButton("✏️ Edit Record");
        btnEdit.addActionListener(e -> {
            dialog.dispose();
            mainFrame.openUpdateStudent(s.getStudentId());
        });

        JButton btnClose = UITheme.createSecondaryButton("Close");
        btnClose.addActionListener(e -> dialog.dispose());

        footer.add(btnEdit);
        footer.add(btnClose);
        dialog.add(footer, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private JPanel createDetailRow(String label, String value) {
        JPanel row = new JPanel(new BorderLayout(8, 2));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Short.MAX_VALUE, 44));

        JLabel lblKey = new JLabel(label);
        lblKey.setFont(UITheme.FONT_SMALL);
        lblKey.setForeground(UITheme.TEXT_MUTED);

        JLabel lblVal = new JLabel("<html>" + (value != null ? value : "") + "</html>");
        lblVal.setFont(UITheme.FONT_BODY);
        lblVal.setForeground(UITheme.TEXT_PRIMARY);

        row.add(lblKey, BorderLayout.NORTH);
        row.add(lblVal, BorderLayout.CENTER);
        row.add(Box.createVerticalStrut(6), BorderLayout.SOUTH);
        return row;
    }

    private void editSelectedStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a student record from the table to edit.",
                    "No Student Selected",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = studentTable.convertRowIndexToModel(selectedRow);
        int studentId = (int) tableModel.getValueAt(modelRow, 0);
        mainFrame.openUpdateStudent(studentId);
    }

    private void deleteSelectedStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a student record from the table to delete.",
                    "No Student Selected",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = studentTable.convertRowIndexToModel(selectedRow);
        int studentId = (int) tableModel.getValueAt(modelRow, 0);
        String studentName = (String) tableModel.getValueAt(modelRow, 1);
        String usn = (String) tableModel.getValueAt(modelRow, 2);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this student record?\n\n" +
                        "• Name: " + studentName + "\n" +
                        "• USN: " + usn + "\n" +
                        "• Student ID: " + studentId + "\n\n" +
                        "This action cannot be undone.",
                "Confirm Student Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
                String errorMsg = null;

                @Override
                protected Boolean doInBackground() {
                    try {
                        return studentDAO.deleteStudent(studentId);
                    } catch (SQLException e) {
                        errorMsg = e.getMessage();
                        return false;
                    }
                }

                @Override
                protected void done() {
                    try {
                        if (get()) {
                            JOptionPane.showMessageDialog(ViewStudents.this,
                                    "Student record (" + usn + ") deleted successfully.",
                                    "Record Deleted",
                                    JOptionPane.INFORMATION_MESSAGE);
                            loadStudents();
                            mainFrame.refreshAllData();
                        } else {
                            JOptionPane.showMessageDialog(ViewStudents.this,
                                    "Failed to delete student: " + (errorMsg != null ? errorMsg : "Unknown error"),
                                    "Deletion Failed",
                                    JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(ViewStudents.this,
                                "Error during deletion: " + ex.getMessage(),
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        }
    }

    private void exportToCsv() {
        if (currentStudentList == null || currentStudentList.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No student records available to export.",
                    "Export Empty",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export Students to CSV");
        fileChooser.setSelectedFile(new File("student_records.csv"));

        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            try {
                int count = CSVExporter.exportToCSV(currentStudentList, fileToSave);
                JOptionPane.showMessageDialog(this,
                        "Successfully exported " + count + " student record(s) to:\n" + fileToSave.getAbsolutePath(),
                        "Export Successful",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Failed to export CSV: " + ex.getMessage(),
                        "Export Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
