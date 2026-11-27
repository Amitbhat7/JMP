package utils;

import java.sql.Date;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/**
 * Input validation utility class for the Student Management System.
 * Ensures data integrity and provides clear feedback messages for form validation.
 */
public class Validation {

    // Regex patterns
    private static final Pattern NAME_PATTERN = Pattern.compile("^[A-Za-z\\s.'\\-]{2,100}$");
    private static final Pattern USN_PATTERN = Pattern.compile("^[A-Za-z0-9]{4,20}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,63}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[6-9]\\d{9}$|^\\+?\\d{10,13}$");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * Validates student full name.
     */
    public static boolean isValidName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        return NAME_PATTERN.matcher(name.trim()).matches();
    }

    /**
     * Validates University Seat Number (USN).
     */
    public static boolean isValidUsn(String usn) {
        if (usn == null || usn.trim().isEmpty()) {
            return false;
        }
        return USN_PATTERN.matcher(usn.trim()).matches();
    }

    /**
     * Validates email address format.
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Validates 10-digit mobile number.
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        String cleanPhone = phone.replaceAll("[\\s\\-()]", "");
        return PHONE_PATTERN.matcher(cleanPhone).matches();
    }

    /**
     * Validates Date of Birth string format (yyyy-MM-dd) and checks age constraint (15 - 60 years).
     */
    public static boolean isValidDob(String dobStr) {
        if (dobStr == null || dobStr.trim().isEmpty()) {
            return false;
        }
        try {
            LocalDate birthDate = LocalDate.parse(dobStr.trim(), DATE_FORMATTER);
            LocalDate now = LocalDate.now();
            if (birthDate.isAfter(now)) {
                return false;
            }
            int age = Period.between(birthDate, now).getYears();
            return age >= 15 && age <= 60;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    /**
     * Parses a validated yyyy-MM-dd string into java.sql.Date.
     */
    public static Date parseDate(String dobStr) {
        try {
            LocalDate localDate = LocalDate.parse(dobStr.trim(), DATE_FORMATTER);
            return Date.valueOf(localDate);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Formats java.sql.Date into yyyy-MM-dd string.
     */
    public static String formatDate(Date date) {
        if (date == null) return "";
        return date.toLocalDate().format(DATE_FORMATTER);
    }

    /**
     * Validates semester range (1 to 8).
     */
    public static boolean isValidSemester(int semester) {
        return semester >= 1 && semester <= 8;
    }

    /**
     * Validates department selection.
     */
    public static boolean isValidDepartment(String department) {
        return department != null && !department.trim().isEmpty() && !department.equalsIgnoreCase("Select Department");
    }

    /**
     * Validates gender selection.
     */
    public static boolean isValidGender(String gender) {
        return gender != null && (gender.equalsIgnoreCase("Male") ||
                gender.equalsIgnoreCase("Female") ||
                gender.equalsIgnoreCase("Other"));
    }

    /**
     * Comprehensive validation method that checks all fields and returns an error description if invalid.
     * Returns null if all inputs are valid.
     */
    public static String validateStudentInput(String name, String usn, String gender, String dob,
                                              String email, String phone, String department, int semester, String address) {
        if (!isValidName(name)) {
            return "Please enter a valid Full Name (2-100 characters, letters only).";
        }
        if (!isValidUsn(usn)) {
            return "Please enter a valid USN (alphanumeric, 4-20 characters, e.g., 1MS22CS001).";
        }
        if (!isValidGender(gender)) {
            return "Please select a valid Gender (Male, Female, or Other).";
        }
        if (!isValidDob(dob)) {
            return "Please enter a valid Date of Birth in YYYY-MM-DD format (Student age must be between 15 and 60).";
        }
        if (!isValidEmail(email)) {
            return "Please enter a valid Email Address (e.g., student@college.edu).";
        }
        if (!isValidPhone(phone)) {
            return "Please enter a valid 10-digit Phone Number (e.g., 9845123456).";
        }
        if (!isValidDepartment(department)) {
            return "Please choose a valid Department.";
        }
        if (!isValidSemester(semester)) {
            return "Please select a valid Semester (1 through 8).";
        }
        if (address == null || address.trim().isEmpty()) {
            return "Address cannot be empty.";
        }
        return null; // Valid
    }
}
