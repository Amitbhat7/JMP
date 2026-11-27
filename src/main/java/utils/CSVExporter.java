package utils;

import model.Student;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Utility class for exporting student data to CSV (Comma-Separated Values) format.
 * Fully RFC 4180 compliant with proper field escaping.
 */
public class CSVExporter {

    private static final String[] HEADERS = {
            "Student ID", "Full Name", "USN", "Gender", "Date of Birth",
            "Email Address", "Phone Number", "Department", "Semester", "Address", "Created At"
    };

    /**
     * Exports a list of Student objects to the specified destination file.
     *
     * @param students List of students to export
     * @param file     Destination .csv file
     * @return Number of records exported
     * @throws Exception if writing fails
     */
    public static int exportToCSV(List<Student> students, File file) throws Exception {
        // Ensure .csv extension
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getParentFile(), file.getName() + ".csv");
        }

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {

            // Write CSV Header
            for (int i = 0; i < HEADERS.length; i++) {
                writer.write(escapeSpecialCharacters(HEADERS[i]));
                if (i < HEADERS.length - 1) {
                    writer.write(",");
                }
            }
            writer.newLine();

            // Write Records
            int count = 0;
            for (Student s : students) {
                writer.write(String.valueOf(s.getStudentId()));
                writer.write(",");
                writer.write(escapeSpecialCharacters(s.getFullName()));
                writer.write(",");
                writer.write(escapeSpecialCharacters(s.getUsn()));
                writer.write(",");
                writer.write(escapeSpecialCharacters(s.getGender()));
                writer.write(",");
                writer.write(escapeSpecialCharacters(Validation.formatDate(s.getDob())));
                writer.write(",");
                writer.write(escapeSpecialCharacters(s.getEmail()));
                writer.write(",");
                writer.write(escapeSpecialCharacters(s.getPhone()));
                writer.write(",");
                writer.write(escapeSpecialCharacters(s.getDepartment()));
                writer.write(",");
                writer.write(String.valueOf(s.getSemester()));
                writer.write(",");
                writer.write(escapeSpecialCharacters(s.getAddress()));
                writer.write(",");
                writer.write(escapeSpecialCharacters(s.getCreatedAt() != null ? s.getCreatedAt().toString() : ""));
                writer.newLine();
                count++;
            }

            writer.flush();
            return count;
        }
    }

    /**
     * Exports institutional statistical summary (Department & Semester distribution) to CSV.
     */
    public static void exportSummaryToCSV(java.util.Map<String, Integer> deptCounts,
                                          java.util.Map<Integer, Integer> semCounts,
                                          int totalStudents,
                                          File file) throws Exception {
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getParentFile(), file.getName() + ".csv");
        }

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {

            writer.write("STUDENT MANAGEMENT SYSTEM - ENROLLMENT SUMMARY REPORT");
            writer.newLine();
            writer.write("Generated on," + java.time.LocalDateTime.now().toString());
            writer.newLine();
            writer.write("Total Enrolled Students," + totalStudents);
            writer.newLine();
            writer.newLine();

            // Department Breakdown
            writer.write("DEPARTMENT-WISE ENROLLMENT BREAKDOWN");
            writer.newLine();
            writer.write("Department Name,Student Count,Percentage (%)");
            writer.newLine();

            for (java.util.Map.Entry<String, Integer> entry : deptCounts.entrySet()) {
                double pct = totalStudents > 0 ? (entry.getValue() * 100.0 / totalStudents) : 0;
                writer.write(escapeSpecialCharacters(entry.getKey()) + "," +
                        entry.getValue() + "," +
                        String.format("%.2f%%", pct));
                writer.newLine();
            }

            writer.newLine();

            // Semester Breakdown
            writer.write("SEMESTER-WISE ENROLLMENT BREAKDOWN");
            writer.newLine();
            writer.write("Semester,Student Count,Percentage (%)");
            writer.newLine();

            for (java.util.Map.Entry<Integer, Integer> entry : semCounts.entrySet()) {
                double pct = totalStudents > 0 ? (entry.getValue() * 100.0 / totalStudents) : 0;
                writer.write("Semester " + entry.getKey() + "," +
                        entry.getValue() + "," +
                        String.format("%.2f%%", pct));
                writer.newLine();
            }

            writer.flush();
        }
    }

    /**
     * Escapes field content according to CSV rules:
     * - Encloses with quotes if containing comma, quote, or newline
     * - Doubles any internal quotes
     */
    private static String escapeSpecialCharacters(String data) {
        if (data == null) {
            return "";
        }
        String escaped = data.replaceAll("\\R", " ");
        if (escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n") || escaped.contains("\r")) {
            escaped = escaped.replace("\"", "\"\"");
            escaped = "\"" + escaped + "\"";
        }
        return escaped;
    }
}
