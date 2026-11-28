# Student Record System (Topic #2)

A modern **Java Swing** desktop application backed by **SQLite (JDBC)** and **JUnit 5**, built following Object-Oriented Programming (OOP) principles and the **Philippine CHED 1.00–5.00 collegiate grading scale**.

---

## Full Features

### 1. Student Management (`Students` Tab)
- **Complete CRUD**: Register, update, and delete students.
- **Search & Filter**: Real-time filtering by Student ID, Full Name, or Program.
- **Philippine Degree & Year Level Dropdowns**: Built-in PH college programs (`BS Information Technology`, `BS Computer Science`, `BS Accountancy`, `BS Nursing`, etc.) and `1st Year`–`5th Year` levels.
- **Polymorphic Student Levels**: Supports `UNDERGRADUATE` (75.0% / `3.00` passing, Dean's List `<= 1.75`) and `GRADUATE` (85.0% / `2.00` passing, Distinction `<= 1.50`).

### 2. Course Catalog (`Courses` Tab)
- **Complete CRUD**: Add, update, and delete academic subjects with Course Code, Title, and Credit Units (`1–12`).

### 3. Enrollments & Grading (`Enrollments & Grades` Tab)
- **Searchable Dropdowns**: Type to filter Students and Courses when enrolling.
- **PH Academic Terms**: Supports `1st Semester`, `2nd Semester`, `3rd Term (Trimester)`, `4th Term (Quarter)`, and `Midyear / Summer`.
- **Duplicate Prevention**: Prevents enrolling a student in the same course and semester twice (`DuplicateEnrollmentException`).
- **Enrollment Table Filter**: Filter enrollments by Student ID, Full Name, Course, or Semester.
- **CHED 1.00–5.00 Transmutation**: Enter `0–100` numeric grades (`InvalidGradeException` on out-of-range input) and automatically transmute to `1.00`–`5.00` with descriptive remarks (`Excellent`, `Very Good`, `Good`, `Satisfactory`, `Passing`, `Failed`).

### 4. Official Transcript & GWA Report (`Transcript & GWA` Tab)
- **Credit-Weighted GWA**: Computes both **Semester GWA** and **Cumulative GWA** weighted by credit units.
- **Official TOR PDF Export**: Generates and opens a styled **Official Academic Transcript of Records** `.pdf` in `exports/` using pure Java (no external PDF dependencies).

### 5. Architecture, Persistence & Testing
- **Offline SQLite Database**: Embedded persistence in `student_records.db` via JDBC prepared statements and `ON DELETE CASCADE` foreign keys.
- **Custom Exceptions & Validation**: Domain-specific checked exceptions (`StudentRecordException` hierarchy) with user-friendly dialogs.
- **Modern University Portal UI**: Bundled **Poppins** fonts, smooth text anti-aliasing, sidebar navigation, and card-based layout.
- **Automated Unit Tests**: 7 **JUnit 5** tests covering GWA math, polymorphism, validation, exceptions, course updates, and PDF export.

---

## Installation & Setup

### Prerequisites
- **Java Development Kit (JDK) 17** or higher (`java` and `javac` on `PATH`)
- **Git** (optional, for cloning)

*(All required JARs—`sqlite-jdbc`, `slf4j`, `junit-platform-console-standalone`—and `Poppins` fonts are already included in `lib/` and `resources/fonts/`.)*

### 1. Clone the Repository
```powershell
git clone https://github.com/borresliegh-prog/student-record-system.git
cd student-record-system
```

### 2. Run the Application (Windows)
Double-click **`run.bat`** or run in PowerShell:
```powershell
.\run.bat
```
On first launch, `student_records.db` is created automatically and populated with sample Philippine university records.

### 3. Run Unit Tests (JUnit 5)
Double-click **`run-tests.bat`** or run in PowerShell:
```powershell
.\run-tests.bat
```

### 4. Manual Compile & Run (Any OS / Terminal)
```powershell
mkdir out -Force
$src = Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName }
javac -cp "lib/*" -d out $src
java -cp "out;lib/*" com.srs.Main
```

---

## Documentation & Deliverables
- [Project Documentation (3–5 pages)](docs/Project_Documentation.md)
- [UML Class & Use Case Diagrams](docs/UML_Diagrams.md)
- [Demo Presentation & Contribution Statements](docs/Presentation_and_Contributions.md)
