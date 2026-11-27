-- ===================================================================
-- DATABASE SCHEMA: Student Management System
-- Database Name: student_management
-- Author: Senior Java Full-Stack Engineer
-- Description: Complete schema, constraints, indexes and sample records
-- ===================================================================

-- 1. Create database if it does not already exist
CREATE DATABASE IF NOT EXISTS student_management
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE student_management;

-- 2. Create students table
DROP TABLE IF EXISTS students;

CREATE TABLE students (
    student_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    usn VARCHAR(20) NOT NULL UNIQUE,
    gender ENUM('Male', 'Female', 'Other') NOT NULL,
    dob DATE NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(15) NOT NULL,
    department VARCHAR(60) NOT NULL,
    semester INT NOT NULL CHECK (semester >= 1 AND semester <= 8),
    address TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    -- Performance and lookup indexes
    INDEX idx_students_usn (usn),
    INDEX idx_students_name (full_name),
    INDEX idx_students_dept (department),
    INDEX idx_students_sem (semester)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ===================================================================
-- SAMPLE DATA INSERTION
-- Realistic student records across various departments, semesters & genders
-- ===================================================================

INSERT INTO students (full_name, usn, gender, dob, email, phone, department, semester, address) VALUES
('Aarav Sharma', '1MS22CS001', 'Male', '2004-05-14', 'aarav.sharma@college.edu', '9845123456', 'Computer Science & Engineering', 5, '#102, 4th Cross, Malleshwaram, Bengaluru, Karnataka'),
('Ananya Iyer', '1MS22CS014', 'Female', '2004-09-22', 'ananya.iyer@college.edu', '9876543210', 'Computer Science & Engineering', 5, 'Flat 3B, Sunshine Apts, Indiranagar, Bengaluru, Karnataka'),
('Rohan Verma', '1MS22IS035', 'Male', '2003-12-08', 'rohan.verma@college.edu', '9811223344', 'Information Science & Engineering', 5, '#45, Rajajinagar 2nd Block, Bengaluru, Karnataka'),
('Priya Kulkarni', '1MS23AI007', 'Female', '2005-03-19', 'priya.kulkarni@college.edu', '9741556677', 'Artificial Intelligence & Machine Learning', 3, '#78, Green Glen Layout, Bellandur, Bengaluru, Karnataka'),
('Aditya Patel', '1MS21EC042', 'Male', '2003-07-11', 'aditya.patel@college.edu', '9900112233', 'Electronics & Communication', 7, 'Plot 12, Sector 4, HSR Layout, Bengaluru, Karnataka'),
('Sneha Rao', '1MS21EC088', 'Female', '2003-11-25', 'sneha.rao@college.edu', '9880224466', 'Electronics & Communication', 7, '#512, 8th Main, Koramangala, Bengaluru, Karnataka'),
('Karthik Nair', '1MS22ME019', 'Male', '2004-01-30', 'karthik.nair@college.edu', '9611335577', 'Mechanical Engineering', 5, '#20, 1st Stage, BTM Layout, Bengaluru, Karnataka'),
('Meera Deshmukh', '1MS23DS012', 'Female', '2005-08-16', 'meera.deshmukh@college.edu', '9535446688', 'Data Science', 3, 'Villa 4, Palm Meadows, Whitefield, Bengaluru, Karnataka'),
('Vikram Singh', '1MS24CV005', 'Male', '2006-02-10', 'vikram.singh@college.edu', '9448113355', 'Civil Engineering', 1, '#89, Vijayanagar Club Road, Bengaluru, Karnataka'),
('Tanvi Hegde', '1MS23IS049', 'Female', '2005-06-28', 'tanvi.hegde@college.edu', '9739002244', 'Information Science & Engineering', 3, '#33, 14th Cross, Jayanagar 4th Block, Bengaluru, Karnataka'),
('Darshan Gowda', '1MS22ME054', 'Male', '2004-04-03', 'darshan.gowda@college.edu', '9844778899', 'Mechanical Engineering', 5, '#15, Nagarbhavi 2nd Stage, Bengaluru, Karnataka'),
('Pooja Reddy', '1MS24CS021', 'Female', '2006-10-05', 'pooja.reddy@college.edu', '9980665544', 'Computer Science & Engineering', 1, '#67, Electronic City Phase 1, Bengaluru, Karnataka');

-- ===================================================================
-- VERIFICATION QUERIES (Optional checks)
-- ===================================================================
-- SELECT COUNT(*) AS total_students FROM students;
-- SELECT gender, COUNT(*) AS count FROM students GROUP BY gender;
-- SELECT department, COUNT(*) AS count FROM students GROUP BY department;
-- SELECT semester, COUNT(*) AS count FROM students GROUP BY semester;
