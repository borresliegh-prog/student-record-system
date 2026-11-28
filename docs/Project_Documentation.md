# Student Record System — Project Documentation

## 1. Project Description
The **Student Record System (SRS)** is a desktop Java application built with **Java Swing** and **SQLite (via JDBC)** to manage academic student records, course catalogs, course enrollments, numeric/letter grading, credit-weighted GPA computation, and official academic transcript generation.

The system is designed following strict Object-Oriented Programming (OOP) principles—abstraction, inheritance, interfaces, polymorphism, and encapsulation—paired with robust input validation, custom checked exceptions, and automated JUnit 5 unit tests.

---

## 2. Core Features
1. **Student Management (CRUD + Search)**
   - Register, update, search/filter (by ID, name, or program), and delete students.
   - Supports two distinct student levels: **Undergraduate** and **Graduate**.
2. **Course Catalog Management**
   - Add and remove courses with unique course codes, titles, and credit units (1–12).
3. **Course Enrollment & Duplicate Prevention**
   - Enroll students in courses per semester (e.g., `2026-1st Sem`).
   - Prevents duplicate enrollments for the same student, course, and semester via both service validation and database `UNIQUE` constraints.
4. **Grade Entry & Validation**
   - Record and update numeric grades (`0.00` to `100.00`).
   - Automatically converts numeric grades into letter grades (`A` through `F`) and 4.0-scale grade points.
5. **Credit-Weighted GPA & Academic Standing**
   - Computes both **Semester GPA** and **Cumulative GPA** weighted by course credit units.
   - Evaluates **Academic Standing** polymorphically based on student level (Undergraduate vs. Graduate).
6. **Official Transcript Report & Export**
   - Generates a formatted official academic transcript grouped by semester.
   - Exports transcripts directly to UTF-8 `.txt` files in the `exports/` directory.
7. **SQLite Database Persistence**
   - Stores all students, courses, and enrollments in `student_records.db` using JDBC prepared statements with foreign key constraints (`ON DELETE CASCADE`).

---

## 3. Class Design & OOP Architecture

### Package Structure
- `com.srs` — Application entry point (`Main`)
- `com.srs.model` — Domain entities and contracts (`Person`, `Student`, `UndergraduateStudent`, `GraduateStudent`, `Course`, `Enrollment`, `Gradable`, `Reportable`)
- `com.srs.exception` — Custom checked exceptions (`StudentRecordException`, `ValidationException`, `InvalidGradeException`, `DuplicateEnrollmentException`, `StudentNotFoundException`, `CourseNotFoundException`, `DataPersistenceException`)
- `com.srs.repository` — Persistence layer (`Repository<T, ID>`, `DatabaseManager`, `SqliteStudentRepository`, `SqliteCourseRepository`, `SqliteEnrollmentRepository`)
- `com.srs.service` — Business logic (`GpaCalculator`, `StudentRecordService`)
- `com.srs.ui` — Java Swing GUI (`MainFrame`)

### OOP Principles Applied
1. **Abstraction & Inheritance**:
   - `Person` is an abstract base class holding common identity fields (`fullName`, `email`) and declaring `getRoleDescription()`.
   - `Student` extends `Person` and adds academic attributes (`studentId`, `program`, `yearLevel`, `enrollments`).
   - `UndergraduateStudent` and `GraduateStudent` extend `Student`.
2. **Interfaces**:
   - `Gradable`: Implemented by `Enrollment` to standardize `getNumericGrade()`, `getLetterGrade()`, `getGradePoints()`, and `isPassing(double)`.
   - `Reportable`: Implemented by `Student` to provide formatted summary reports.
   - `Repository<T, ID>`: Generic persistence interface implemented by SQLite repositories.
3. **Polymorphism**:
   - `UndergraduateStudent` defines a `75.0` passing grade (CHED `3.00`) and Dean's List threshold at `<= 1.75` GWA (`<= 3.00` Good Standing).
   - `GraduateStudent` defines an `85.0` passing grade (CHED `2.00`) and Graduate Distinction at `<= 1.50` GWA (`<= 2.00` Good Standing).
   - `StudentRecordService` operates on the abstract `Student` reference while `getPassingGrade()` and `computeAcademicStanding(gwa)` execute the appropriate subclass behavior at runtime.
4. **Error Handling & Custom Exceptions**:
   - All domain and database errors throw checked subclasses of `StudentRecordException`.
   - The Swing UI catches these exceptions and displays user-friendly `JOptionPane` dialogs so invalid input never crashes the application.

### Grading Scale (Philippine CHED 1.00–5.00 Collegiate Scale)
| Numeric Range | CHED Grade | Remark | Status |
|---|---|---|---|
| 97.0 – 100.0 | 1.00 | Excellent | Passing |
| 94.0 – 96.99 | 1.25 | Excellent | Passing |
| 91.0 – 93.99 | 1.50 | Very Good | Passing |
| 88.0 – 90.99 | 1.75 | Very Good | Passing |
| 85.0 – 87.99 | 2.00 | Good | Passing |
| 82.0 – 84.99 | 2.25 | Good | Passing |
| 79.0 – 81.99 | 2.50 | Satisfactory | Passing |
| 76.0 – 78.99 | 2.75 | Satisfactory | Passing |
| 75.0 – 75.99 | 3.00 | Passing | Lowest Passing |
| Below 75.0 | 5.00 | Failed | Failing |

---

## 4. How to Run

### Prerequisites
- **Java Development Kit (JDK) 17** or higher
- Libraries included in `lib/`:
  - `sqlite-jdbc-3.47.1.0.jar`
  - `slf4j-api-2.0.16.jar` & `slf4j-nop-2.0.16.jar`
  - `junit-platform-console-standalone-1.11.4.jar`

### Option A: Quick Run (Windows Scripts)
- Double-click or run `run.bat` to compile and launch the Swing GUI.
- Run `run-tests.bat` to compile and execute all JUnit 5 unit tests.

### Option B: Manual Command Line (PowerShell)
**Compile & Run GUI:**
```powershell
mkdir out -Force
$src = Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName }
javac -cp "lib\*" -d out $src
java -cp "out;lib\*" com.srs.Main
```

**Run JUnit 5 Tests:**
```powershell
mkdir out-test -Force
$tests = Get-ChildItem -Recurse -Filter *.java test | ForEach-Object { $_.FullName }
javac -cp "out;lib\*" -d out-test $tests
java -jar lib\junit-platform-console-standalone-1.11.4.jar execute --class-path "out;out-test;lib\sqlite-jdbc-3.47.1.0.jar;lib\slf4j-api-2.0.16.jar;lib\slf4j-nop-2.0.16.jar" --scan-class-path
```

---

## 5. Limitations & Future Improvements
- **Single-User Desktop Scope**: SQLite is embedded locally (`student_records.db`), which is ideal for single-workstation use but not concurrent multi-user network access.
- **No Role-Based Login**: Currently opens directly to the registrar/instructor dashboard without authentication.
- **Plain-Text Transcript Export**: Transcripts export to `.txt` format; future versions could add PDF export or direct printing.
- **Fixed Grading Scale**: Uses a standard 4.0 US/international scale; future versions could allow configurable institution grading tables.
