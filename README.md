# Student Management System (SMS)
*A Modern Academic Administration Desktop Application built with Java Swing, JDBC, and MySQL.*

---

## 📌 Project Overview
The **Student Management System** is a complete, production-grade desktop application tailored for a **second-year engineering college mini-project**. It replaces outdated, clunky legacy interfaces with a clean, modern dashboard design featuring a dark blue sidebar, rounded analytical cards, responsive data tables, comprehensive input validation, and real-time MySQL database integration via JDBC.

---

## 🛠️ Technology Stack
- **Programming Language:** Java (JDK 11, 17, or 21)
- **GUI Framework:** Java Swing with FlatLaf (Modern Windows/macOS flat aesthetic)
- **Database:** MySQL 8.0+ / MariaDB / XAMPP
- **Connectivity:** JDBC (`mysql-connector-j` 8.3.0)
- **Architecture Pattern:** DAO (Data Access Object) + MVC (Model-View-Controller)
- **Build Tool:** Apache Maven
- **Supported IDEs:** IntelliJ IDEA, Eclipse, VS Code, NetBeans

---

## 📁 Project Directory Structure
```text
student-management-system/
├── pom.xml                                   # Maven dependencies & build configuration
├── README.md                                 # Complete documentation & guide
├── build.bat                                 # Windows one-click package script
├── run.bat                                   # Windows one-click execution script
├── database/
│   └── student_management.sql                # Complete SQL schema, constraints & 12 sample records
└── src/
    └── main/
        ├── resources/
        │   └── database.properties           # MySQL credentials & connection properties
        └── java/
            ├── Main.java                     # Application launcher & Look-and-Feel bootstrap
            ├── config/
            │   └── DatabaseConnection.java   # Singleton JDBC connection manager & schema initializer
            ├── model/
            │   └── Student.java              # Student entity model with getters/setters
            ├── dao/
            │   └── StudentDAO.java           # CRUD operations, searches, and statistical queries
            ├── ui/
            │   ├── MainFrame.java            # Main window hosting sidebar navigation & CardLayout
            │   ├── Dashboard.java            # KPI cards, recent additions table & live metrics
            │   ├── AddStudent.java           # Student enrollment form with validation
            │   ├── ViewStudents.java         # Sortable JTable, search filters, edit & delete
            │   ├── UpdateStudent.java        # Pre-populated record modification form
            │   ├── Reports.java              # Department/semester breakdown & CSV export
            │   ├── DatabaseConfigDialog.java # Interactive runtime MySQL credentials manager
            │   └── UITheme.java              # Colors, fonts, rounded cards & button styles
            └── utils/
                ├── Validation.java           # Input validators (Name, USN, Email, Phone, DOB)
                └── CSVExporter.java          # RFC-4180 compliant CSV export utility
```

---

## ✨ Core Features Implemented

### 1. 📊 Interactive Dashboard
- **Dynamic Metric Cards:**
  - **Total Enrolled Students:** Live count calculated directly from MySQL.
  - **Gender Breakdown:** Distinct counts for Male and Female students.
  - **Department Count:** Total active engineering branches.
- **Recently Added Students:** JTable showing up to 8 most recently enrolled students.
- **Quick Action Buttons:** One-click shortcuts to Add Student, View Directory, and Reports.
- **Live DB Connection Badge:** Real-time health indicator showing MySQL connectivity.

### 2. ➕ Add Student
- Form inputs:
  - **Student ID:** Auto-generated upon MySQL insert (`AUTO_INCREMENT`).
  - **Full Name:** Letters and spaces (2-100 characters).
  - **USN (University Seat Number):** Unique check, auto-converted to uppercase (e.g., `1MS22CS001`). Prevents duplicate entries.
  - **Gender:** Dropdown selector (Male, Female, Other).
  - **Date of Birth:** Format `YYYY-MM-DD` with age validation (15 to 60 years).
  - **Email Address:** Valid format regex (e.g., `aarav.sharma@college.edu`).
  - **Phone Number:** Valid 10-digit mobile number.
  - **Department:** Dropdown with 8 engineering branches.
  - **Semester:** Dropdown with Semesters 1 through 8.
  - **Address:** Multiline text area.
- **Action Buttons:** `💾 Save Student`, `Clear Form`, and `Cancel`.

### 3. 📋 View & Manage Students
- Full tabular display with zebra row striping, customized headers, and selection highlighting.
- **Column Header Sorting:** Click any column header to sort ascending/descending (with proper numeric ordering for ID and chronological ordering for DOB).
- **Dedicated Sort Dropdown:** Quick-sort by ID (Newest/Oldest), Full Name (A-Z/Z-A), USN, or Department.
- **👁️ View Details Dialog:** One-click modal displaying all 10 student attributes, enrollment timestamps, and direct edit/delete shortcuts.
- **Double-Click Action:** Double-clicking any row instantly opens the student in the Edit view.
- **Table Refresh:** One-click refresh that queries the latest data from MySQL.

### 4. 🔍 Multi-Criteria Search & Filter
- **Sidebar One-Click Search:** Quick-jump from sidebar directly to search with auto-focus.
- **Instant Keyword Search:** Real-time search across **Student Name**, **USN**, or numeric **Student ID**.
- Filter dropdown by **Department** (All or specific branch).
- Filter dropdown by **Semester** (All or specific semester 1 to 8).
- **Reset Filters:** Resets all criteria and reloads the full student directory.

### 5. ✏️ Update Student
- Loads existing details into editable form fields.
- Student ID is preserved as the primary key.
- Validates all fields and ensures any changed USN is not already taken by another student.
- Persists changes to MySQL with instant success feedback.

### 6. 🗑️ Delete Student
- Select any student from the table and click **Delete Selected**.
- Displays a confirmation dialog showing the student's Name, USN, and ID.
- Removes the record from MySQL using parameterized `PreparedStatement`.
- Instantly updates both the table and the dashboard analytics.

### 7. 📑 Reports & CSV Export
- **Department Distribution:** Table displaying student count and calculated institutional percentage share per branch.
- **Semester Distribution:** Table showing active enrollment from Semester 1 through 8.
- **📥 Export Student Records (CSV):** Exports complete individual student records with RFC-4180 escaping for Microsoft Excel, Google Sheets, or LibreOffice.
- **📊 Export Summary (CSV):** Exports department-wise and semester-wise percentage breakdown report.

### 8. ⚙️ In-App Database Settings & Auto-Initialization
- If MySQL is running on a different port or password, configure credentials directly within the app without touching code.
- **Clickable Dashboard Status Badge:** Click the status pill on the dashboard anytime to view/change database credentials.
- **Test Connection Button:** Verifies credentials in real-time.
- **Auto-Create Tables Button:** Automatically runs `CREATE DATABASE IF NOT EXISTS student_management`, creates the `students` table, and automatically seeds **12 realistic sample records** if empty!

---

## 🗄️ Database Setup (MySQL)

### Step 1: Start MySQL Server
Ensure MySQL server is running (via MySQL Command Line, MySQL Workbench, or XAMPP / WampServer control panel).

### Step 2: Import Schema and Sample Data
Open your terminal or MySQL command line client and execute:
```bash
mysql -u root -p < database/student_management.sql
```
*(Enter your MySQL root password when prompted).*

Alternatively, open `database/student_management.sql` in **MySQL Workbench** or **phpMyAdmin** and execute the script.

### Step 3: Configure Credentials
Open `src/main/resources/database.properties` (or the runtime `database.properties` file in the project root) and verify your credentials:
```properties
db.host=localhost
db.port=3306
db.name=student_management
db.username=root
db.password=root
```
> **Tip for XAMPP users:** By default, XAMPP uses username `root` and an empty password. In that case, set `db.password=`.

---

## 🚀 How to Run the Application

### Option A: Using Maven (Terminal / Command Prompt)
Navigate to the project root directory:
```bash
cd "c:\Users\Amit Bhat\Desktop\JMP"
```

1. **Compile and Run directly:**
   ```bash
   mvn compile exec:java
   ```

2. **Package into an Executable Fat JAR:**
   ```bash
   mvn clean package
   ```
   Run the generated standalone JAR:
   ```bash
   java -jar target/student-management-system.jar
   ```

### Option B: Using Windows Scripts
- Double-click **`run.bat`** to compile and launch the application.
- Double-click **`build.bat`** to build the standalone `.jar` file.

### Option C: In IntelliJ IDEA
1. Open IntelliJ IDEA -> **File** -> **Open...**
2. Select the `JMP` project directory.
3. IntelliJ will automatically detect `pom.xml` and download dependencies.
4. Navigate to `src/main/java/Main.java`.
5. Right-click `Main.java` and select **Run 'Main.main()'**.

### Option D: In Eclipse IDE
1. Open Eclipse -> **File** -> **Import...**
2. Choose **Maven** -> **Existing Maven Projects** and click **Next**.
3. Browse to the project folder and click **Finish**.
4. Right-click the project -> **Run As** -> **Java Application** -> select `Main`.

### Option E: In Visual Studio Code
1. Open the project folder in VS Code.
2. Install the **Extension Pack for Java** if not already installed.
3. Open `src/main/java/Main.java`.
4. Click the **Run** button at the top right, or press `F5`.

---

## 🧪 Testing Checklist
To verify the application for your college demonstration:
- [x] **Launch Application:** Frame opens with clean dark blue sidebar and white/light grey canvas.
- [x] **Dashboard Cards:** Display dynamic counts from MySQL (`12` total students with sample data).
- [x] **Add Student:** Enroll a new student (e.g. `1MS24CS099`), verify success dialog, and check that the new record appears immediately.
- [x] **Duplicate USN Prevention:** Attempt to add an existing USN; verify the system rejects it with an informative message.
- [x] **Search:** Type a name or USN into the search bar and verify results filter in real-time.
- [x] **Update Student:** Select a row, modify the phone number or department, save, and confirm updates in the table.
- [x] **Delete Student:** Select a record, click Delete, verify confirmation prompt, and confirm deletion from MySQL.
- [x] **Export CSV:** Go to Reports or View Students, click **Export CSV**, choose a destination, and open the generated file in Excel.
- [x] **Database Settings:** Open Settings, change port/password, test connection, and save.

---

## 🎓 College Mini-Project Viva Q&A Guide

| Question | Answer for Project Guide / Examiner |
| :--- | :--- |
| **Why did you use the DAO pattern?** | The Data Access Object (DAO) pattern separates business/UI logic from database access operations. This ensures modularity, clean code, and makes it easy to switch or update the underlying database without altering UI classes. |
| **How did you prevent SQL Injection?** | All database queries use JDBC `PreparedStatement` with parameterized placeholders (`?`). Values are bound using typed setters (`setString`, `setInt`, `setDate`), preventing any malicious SQL string concatenation. |
| **How is the modern UI achieved in Java Swing?** | We utilized the `FlatLaf` (Flat Look and Feel) library combined with a custom `UITheme` class featuring rounded panels, antialiasing rendering hints, custom mouse rollover adapters, and modern typography (`Segoe UI`). |
| **How is database connectivity maintained?** | `DatabaseConnection` implements the Singleton pattern. It checks connection validity with `isValid(2)` before queries and provides automatic reconnection and externalized credential loading via `database.properties`. |
| **How are transactions and exceptions handled?** | Operations are wrapped in `try-with-resources` blocks to guarantee automatic closure of `PreparedStatement`, `ResultSet`, and `Connection` instances, preventing connection leaks. |

---

## 📄 License & Academic Integrity
This project is developed for educational purposes as an Engineering College Mini-Project. Feel free to customize and expand it for your academic presentation!
