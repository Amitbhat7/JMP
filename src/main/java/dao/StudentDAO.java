package dao;

import config.DatabaseConnection;
import model.Student;

import java.sql.*;
import java.util.*;

/**
 * Data Access Object (DAO) for Student entities.
 * Handles all CRUD operations, searches, and statistical aggregations via JDBC PreparedStatements.
 */
public class StudentDAO {

    /**
     * Adds a new student record to the MySQL database.
     * Sets the auto-generated student_id on the student object upon success.
     */
    public boolean addStudent(Student student) throws SQLException {
        if (isUsnExists(student.getUsn())) {
            throw new SQLException("USN '" + student.getUsn() + "' already exists! Please use a unique USN.");
        }

        String sql = "INSERT INTO students (full_name, usn, gender, dob, email, phone, department, semester, address) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, student.getFullName().trim());
            pstmt.setString(2, student.getUsn().trim().toUpperCase());
            pstmt.setString(3, student.getGender());
            pstmt.setDate(4, student.getDob());
            pstmt.setString(5, student.getEmail().trim().toLowerCase());
            pstmt.setString(6, student.getPhone().trim());
            pstmt.setString(7, student.getDepartment().trim());
            pstmt.setInt(8, student.getSemester());
            pstmt.setString(9, student.getAddress() != null ? student.getAddress().trim() : "");

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        student.setStudentId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    /**
     * Retrieves all students ordered by student_id descending.
     */
    public List<Student> getAllStudents() throws SQLException {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students ORDER BY student_id DESC";

        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToStudent(rs));
            }
        }
        return list;
    }

    /**
     * Retrieves the top N recently added students for the Dashboard.
     */
    public List<Student> getRecentStudents(int limit) throws SQLException {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students ORDER BY student_id DESC LIMIT ?";

        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, limit);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToStudent(rs));
                }
            }
        }
        return list;
    }

    /**
     * Finds a student by their unique student_id.
     */
    public Student getStudentById(int studentId) throws SQLException {
        String sql = "SELECT * FROM students WHERE student_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToStudent(rs);
                }
            }
        }
        return null;
    }

    /**
     * Finds a student by their USN.
     */
    public Student getStudentByUsn(String usn) throws SQLException {
        String sql = "SELECT * FROM students WHERE UPPER(usn) = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, usn.trim().toUpperCase());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToStudent(rs);
                }
            }
        }
        return null;
    }

    /**
     * Updates an existing student record.
     */
    public boolean updateStudent(Student student) throws SQLException {
        if (isUsnExistsForOther(student.getUsn(), student.getStudentId())) {
            throw new SQLException("USN '" + student.getUsn() + "' is already in use by another student!");
        }

        String sql = "UPDATE students SET full_name = ?, usn = ?, gender = ?, dob = ?, " +
                "email = ?, phone = ?, department = ?, semester = ?, address = ? WHERE student_id = ?";

        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, student.getFullName().trim());
            pstmt.setString(2, student.getUsn().trim().toUpperCase());
            pstmt.setString(3, student.getGender());
            pstmt.setDate(4, student.getDob());
            pstmt.setString(5, student.getEmail().trim().toLowerCase());
            pstmt.setString(6, student.getPhone().trim());
            pstmt.setString(7, student.getDepartment().trim());
            pstmt.setInt(8, student.getSemester());
            pstmt.setString(9, student.getAddress() != null ? student.getAddress().trim() : "");
            pstmt.setInt(10, student.getStudentId());

            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * Deletes a student record by student_id.
     */
    public boolean deleteStudent(int studentId) throws SQLException {
        String sql = "DELETE FROM students WHERE student_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * Search students dynamically by query string (matching name, USN, or ID)
     * and optional department and semester filters.
     */
    public List<Student> searchStudents(String query, String department, Integer semester) throws SQLException {
        List<Student> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM students WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (query != null && !query.trim().isEmpty()) {
            String q = "%" + query.trim() + "%";
            // Check if query is numeric ID
            boolean isNumeric = query.trim().matches("\\d+");
            if (isNumeric) {
                sql.append("AND (student_id = ? OR full_name LIKE ? OR usn LIKE ? OR email LIKE ?) ");
                params.add(Integer.parseInt(query.trim()));
                params.add(q);
                params.add(q);
                params.add(q);
            } else {
                sql.append("AND (full_name LIKE ? OR usn LIKE ? OR email LIKE ?) ");
                params.add(q);
                params.add(q);
                params.add(q);
            }
        }

        if (department != null && !department.trim().isEmpty() && !department.equalsIgnoreCase("All Departments")) {
            sql.append("AND department = ? ");
            params.add(department.trim());
        }

        if (semester != null && semester > 0) {
            sql.append("AND semester = ? ");
            params.add(semester);
        }

        sql.append("ORDER BY student_id DESC");

        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                Object p = params.get(i);
                if (p instanceof Integer) {
                    pstmt.setInt(i + 1, (Integer) p);
                } else {
                    pstmt.setString(i + 1, (String) p);
                }
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToStudent(rs));
                }
            }
        }
        return list;
    }

    /**
     * Checks if a USN already exists.
     */
    public boolean isUsnExists(String usn) throws SQLException {
        String sql = "SELECT COUNT(*) FROM students WHERE UPPER(usn) = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, usn.trim().toUpperCase());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    /**
     * Checks if a USN is used by another student (excluding current studentId).
     */
    public boolean isUsnExistsForOther(String usn, int currentStudentId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM students WHERE UPPER(usn) = ? AND student_id != ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, usn.trim().toUpperCase());
            pstmt.setInt(2, currentStudentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    // ===================================================================
    // DASHBOARD & REPORT STATISTICS
    // ===================================================================

    public int getTotalStudentsCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM students";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    public int getMaleStudentsCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM students WHERE gender = 'Male'";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    public int getFemaleStudentsCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM students WHERE gender = 'Female'";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    public int getTotalDepartmentsCount() throws SQLException {
        String sql = "SELECT COUNT(DISTINCT department) FROM students";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    /**
     * Returns student count grouped by Department.
     */
    public Map<String, Integer> getStudentCountByDepartment() throws SQLException {
        Map<String, Integer> map = new LinkedHashMap<>();
        String sql = "SELECT department, COUNT(*) AS cnt FROM students GROUP BY department ORDER BY cnt DESC, department ASC";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("department"), rs.getInt("cnt"));
            }
        }
        return map;
    }

    /**
     * Returns student count grouped by Semester (1 through 8).
     */
    public Map<Integer, Integer> getStudentCountBySemester() throws SQLException {
        Map<Integer, Integer> map = new TreeMap<>();
        for (int sem = 1; sem <= 8; sem++) {
            map.put(sem, 0);
        }
        String sql = "SELECT semester, COUNT(*) AS cnt FROM students GROUP BY semester ORDER BY semester ASC";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getInt("semester"), rs.getInt("cnt"));
            }
        }
        return map;
    }

    /**
     * Helper to map a SQL ResultSet row to a Student object.
     */
    private Student mapResultSetToStudent(ResultSet rs) throws SQLException {
        return new Student(
                rs.getInt("student_id"),
                rs.getString("full_name"),
                rs.getString("usn"),
                rs.getString("gender"),
                rs.getDate("dob"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("department"),
                rs.getInt("semester"),
                rs.getString("address"),
                rs.getTimestamp("created_at"),
                rs.getTimestamp("updated_at")
        );
    }
}
