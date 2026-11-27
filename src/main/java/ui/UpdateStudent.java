package ui;

import dao.StudentDAO;
import model.Student;
import utils.Validation;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.sql.Date;
import java.sql.SQLException;

/**
 * Update Student Panel.
 * Loads an existing student's data, allows editing, validates inputs,
 * and persists the updated record to MySQL.
 */
public class UpdateStudent extends JPanel {

    private final StudentDAO studentDAO;
    private final MainFrame mainFrame;

    private int currentStudentId = -1;
    private Student originalStudent = null;

    // Form Components
    private JTextField txtStudentId;
    private JTextField txtFullName;
    private JTextField txtUsn;
    private JComboBox<String> cmbGender;
    private JTextField txtDob;
    private JTextField txtEmail;
    private JTextField txtPhone;
    private JComboBox<String> cmbDepartment;
    private JComboBox<String> cmbSemester;
    private JTextArea txtAddress;
    private JLabel lblHeaderSubtitle;

    public UpdateStudent(StudentDAO studentDAO, MainFrame mainFrame) {
        this.studentDAO = studentDAO;
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(0, 20));
        setBackground(UITheme.BG_LIGHT);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        initComponents();
    }

    private void initComponents() {
        // 1. Header
        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 0, 4));
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("Update Student Record");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);

        lblHeaderSubtitle = new JLabel("Modify student details and save updates to MySQL database.");
        lblHeaderSubtitle.setFont(UITheme.FONT_BODY);
        lblHeaderSubtitle.setForeground(UITheme.TEXT_MUTED);

        headerPanel.add(title);
        headerPanel.add(lblHeaderSubtitle);
        add(headerPanel, BorderLayout.NORTH);

        // 2. Main Form Card
        JPanel formCard = UITheme.createCardPanel();
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 12, 8, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0: Student ID
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.5;
        formCard.add(createFieldGroup("Student ID (Primary Key)", txtStudentId = UITheme.createTextField(), "Student ID is immutable", false), gbc);
        txtStudentId.setEditable(false);
        txtStudentId.setBackground(new Color(241, 245, 249));
        txtStudentId.setForeground(UITheme.TEXT_MUTED);

        // Row 0, Col 1: USN
        gbc.gridx = 1; gbc.gridy = 0;
        formCard.add(createFieldGroup("University Seat Number (USN) *", txtUsn = UITheme.createTextField(), "e.g., 1MS22CS001", true), gbc);

        // Row 1: Full Name
        gbc.gridx = 0; gbc.gridy = 1;
        formCard.add(createFieldGroup("Full Name *", txtFullName = UITheme.createTextField(), "e.g., Aarav Sharma", true), gbc);

        // Row 1, Col 1: Gender
        gbc.gridx = 1; gbc.gridy = 1;
        cmbGender = new JComboBox<>(new String[]{"Select Gender", "Male", "Female", "Other"});
        styleComboBox(cmbGender);
        formCard.add(createFieldGroup("Gender *", cmbGender, null, true), gbc);

        // Row 2: Date of Birth
        gbc.gridx = 0; gbc.gridy = 2;
        formCard.add(createFieldGroup("Date of Birth (YYYY-MM-DD) *", txtDob = UITheme.createTextField(), "e.g., 2004-05-14", true), gbc);

        // Row 2, Col 1: Email
        gbc.gridx = 1; gbc.gridy = 2;
        formCard.add(createFieldGroup("Email Address *", txtEmail = UITheme.createTextField(), "e.g., aarav.sharma@college.edu", true), gbc);

        // Row 3: Phone
        gbc.gridx = 0; gbc.gridy = 3;
        formCard.add(createFieldGroup("Phone Number *", txtPhone = UITheme.createTextField(), "e.g., 9845123456", true), gbc);

        // Row 3, Col 1: Department
        gbc.gridx = 1; gbc.gridy = 3;
        cmbDepartment = new JComboBox<>(AddStudent.DEPARTMENTS);
        styleComboBox(cmbDepartment);
        formCard.add(createFieldGroup("Department *", cmbDepartment, null, true), gbc);

        // Row 4: Semester
        gbc.gridx = 0; gbc.gridy = 4;
        cmbSemester = new JComboBox<>(AddStudent.SEMESTERS);
        styleComboBox(cmbSemester);
        formCard.add(createFieldGroup("Semester *", cmbSemester, null, true), gbc);

        // Row 5: Address (spanning both columns)
        gbc.gridx = 0; gbc.gridy = 5;
        gbc.gridwidth = 2;
        txtAddress = new JTextArea(3, 20);
        txtAddress.setFont(UITheme.FONT_BODY);
        txtAddress.setLineWrap(true);
        txtAddress.setWrapStyleWord(true);
        txtAddress.setBorder(new CompoundBorder(
                new LineBorder(new Color(203, 213, 225), 1, true),
                new EmptyBorder(8, 12, 8, 12)
        ));
        JScrollPane addressScroll = new JScrollPane(txtAddress);
        addressScroll.setBorder(null);

        JPanel addressGroup = new JPanel(new BorderLayout(0, 4));
        addressGroup.setOpaque(false);
        addressGroup.add(UITheme.createFieldLabel("Permanent Address *"), BorderLayout.NORTH);
        addressGroup.add(addressScroll, BorderLayout.CENTER);
        formCard.add(addressGroup, gbc);

        // Row 6: Buttons Bar
        gbc.gridx = 0; gbc.gridy = 6;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 12, 8, 12);

        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        buttonBar.setOpaque(false);

        JButton btnBack = UITheme.createSecondaryButton("← Back to List");
        btnBack.addActionListener(e -> mainFrame.showView("VIEW_STUDENTS"));

        JButton btnReset = UITheme.createSecondaryButton("Reset Changes");
        btnReset.addActionListener(e -> resetToOriginal());

        JButton btnUpdate = UITheme.createPrimaryButton("💾 Save Changes");
        btnUpdate.addActionListener(e -> updateStudent());

        buttonBar.add(btnBack);
        buttonBar.add(btnReset);
        buttonBar.add(btnUpdate);

        formCard.add(buttonBar, gbc);

        JScrollPane formScroll = UITheme.createModernScrollPane(formCard);
        add(formScroll, BorderLayout.CENTER);
    }

    private JPanel createFieldGroup(String labelText, JComponent field, String tooltip, boolean required) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);
        JLabel label = UITheme.createFieldLabel(labelText);
        if (tooltip != null) {
            field.setToolTipText(tooltip);
        }
        panel.add(label, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private void styleComboBox(JComboBox<?> box) {
        box.setFont(UITheme.FONT_BODY);
        box.setBackground(Color.WHITE);
        box.setForeground(UITheme.TEXT_PRIMARY);
        box.setPreferredSize(new Dimension(box.getPreferredSize().width, 38));
        box.setBorder(new CompoundBorder(
                new LineBorder(new Color(203, 213, 225), 1, true),
                new EmptyBorder(4, 8, 4, 8)
        ));
    }

    /**
     * Loads student record by ID and populates fields.
     */
    public void loadStudent(int studentId) {
        this.currentStudentId = studentId;

        SwingWorker<Student, Void> worker = new SwingWorker<>() {
            @Override
            protected Student doInBackground() throws Exception {
                return studentDAO.getStudentById(studentId);
            }

            @Override
            protected void done() {
                try {
                    originalStudent = get();
                    if (originalStudent != null) {
                        populateFields(originalStudent);
                        lblHeaderSubtitle.setText("Editing Student ID #" + originalStudent.getStudentId() + " (" + originalStudent.getUsn() + ")");
                    } else {
                        JOptionPane.showMessageDialog(UpdateStudent.this,
                                "Student record not found.",
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                        mainFrame.showView("VIEW_STUDENTS");
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(UpdateStudent.this,
                            "Failed to load student: " + e.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void populateFields(Student student) {
        txtStudentId.setText(String.valueOf(student.getStudentId()));
        txtFullName.setText(student.getFullName());
        txtUsn.setText(student.getUsn());
        cmbGender.setSelectedItem(student.getGender());
        txtDob.setText(Validation.formatDate(student.getDob()));
        txtEmail.setText(student.getEmail());
        txtPhone.setText(student.getPhone());
        cmbDepartment.setSelectedItem(student.getDepartment());
        if (student.getSemester() >= 1 && student.getSemester() <= 8) {
            cmbSemester.setSelectedIndex(student.getSemester());
        }
        txtAddress.setText(student.getAddress());
    }

    private void resetToOriginal() {
        if (originalStudent != null) {
            populateFields(originalStudent);
        }
    }

    private void updateStudent() {
        if (currentStudentId <= 0) {
            JOptionPane.showMessageDialog(this, "No student loaded to update.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String name = txtFullName.getText().trim();
        String usn = txtUsn.getText().trim().toUpperCase();
        String gender = (String) cmbGender.getSelectedItem();
        String dobStr = txtDob.getText().trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();
        String department = (String) cmbDepartment.getSelectedItem();
        int semIndex = cmbSemester.getSelectedIndex();
        String address = txtAddress.getText().trim();

        // 1. Validation
        String validationError = Validation.validateStudentInput(
                name, usn, gender, dobStr, email, phone, department, semIndex, address
        );

        if (validationError != null) {
            JOptionPane.showMessageDialog(this, validationError, "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Date dob = Validation.parseDate(dobStr);
        Student updated = new Student(currentStudentId, name, usn, gender, dob, email, phone, department, semIndex, address);

        // 2. Persist to MySQL
        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            String errorMsg = null;

            @Override
            protected Boolean doInBackground() {
                try {
                    return studentDAO.updateStudent(updated);
                } catch (SQLException e) {
                    errorMsg = e.getMessage();
                    return false;
                }
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(UpdateStudent.this,
                                "Student record updated successfully!",
                                "Update Successful",
                                JOptionPane.INFORMATION_MESSAGE);
                        mainFrame.refreshAllData();
                        mainFrame.showView("VIEW_STUDENTS");
                    } else {
                        JOptionPane.showMessageDialog(UpdateStudent.this,
                                "Update failed: " + (errorMsg != null ? errorMsg : "Unknown error"),
                                "Database Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(UpdateStudent.this,
                            "An unexpected error occurred: " + ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
}
