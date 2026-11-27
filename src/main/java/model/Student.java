package model;

import java.sql.Date;
import java.sql.Timestamp;

/**
 * Model class representing a Student entity in the Student Management System.
 * Matches the 'students' table schema in MySQL.
 */
public class Student {
    private int studentId;
    private String fullName;
    private String usn;
    private String gender;
    private Date dob;
    private String email;
    private String phone;
    private String department;
    private int semester;
    private String address;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Default constructor
    public Student() {
    }

    // Constructor without ID and Timestamps (for creating a new student record)
    public Student(String fullName, String usn, String gender, Date dob,
                   String email, String phone, String department, int semester, String address) {
        this.fullName = fullName;
        this.usn = usn;
        this.gender = gender;
        this.dob = dob;
        this.email = email;
        this.phone = phone;
        this.department = department;
        this.semester = semester;
        this.address = address;
    }

    // Full constructor including ID (for editing or loading from database)
    public Student(int studentId, String fullName, String usn, String gender, Date dob,
                   String email, String phone, String department, int semester, String address) {
        this.studentId = studentId;
        this.fullName = fullName;
        this.usn = usn;
        this.gender = gender;
        this.dob = dob;
        this.email = email;
        this.phone = phone;
        this.department = department;
        this.semester = semester;
        this.address = address;
    }

    // Full constructor with timestamps
    public Student(int studentId, String fullName, String usn, String gender, Date dob,
                   String email, String phone, String department, int semester, String address,
                   Timestamp createdAt, Timestamp updatedAt) {
        this.studentId = studentId;
        this.fullName = fullName;
        this.usn = usn;
        this.gender = gender;
        this.dob = dob;
        this.email = email;
        this.phone = phone;
        this.department = department;
        this.semester = semester;
        this.address = address;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters and Setters
    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getUsn() {
        return usn;
    }

    public void setUsn(String usn) {
        this.usn = usn;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public Date getDob() {
        return dob;
    }

    public void setDob(Date dob) {
        this.dob = dob;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "Student{" +
                "studentId=" + studentId +
                ", fullName='" + fullName + '\'' +
                ", usn='" + usn + '\'' +
                ", gender='" + gender + '\'' +
                ", dob=" + dob +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", department='" + department + '\'' +
                ", semester=" + semester +
                ", address='" + address + '\'' +
                '}';
    }
}
