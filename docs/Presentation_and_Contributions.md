# Demo Presentation Guide & Individual Contribution Statements

## 1. Demo & Presentation Outline (8–10 Minutes + Q&A)

| Time | Section | Presenter Focus |
|---|---|---|
| 0:00 – 1:30 | **Introduction & Problem Statement** | Introduce Topic #2 (Student Record System), target users (Registrar/Instructor), and core goals. |
| 1:30 – 3:30 | **OOP Architecture & UML Walkthrough** | Show `docs/UML_Diagrams.md`: explain `Person` -> `Student` -> `UndergraduateStudent` / `GraduateStudent`, interfaces (`Gradable`, `Reportable`, `Repository`), and custom exceptions. |
| 3:30 – 6:30 | **Live GUI Demo (Java Swing + SQLite)** | 1. Add/search a student.<br>2. Add a course.<br>3. Enroll student & test duplicate-enrollment error handling.<br>4. Enter an invalid grade (`105`) to show validation, then a valid grade.<br>5. Generate & export the official transcript showing GPA and standing. |
| 6:30 – 8:00 | **Database Persistence & JUnit Tests** | Show `student_records.db` persistence across restart and run `run-tests.bat` to demonstrate all 6 passing JUnit 5 tests. |
| 8:00 – 9:30 | **Limitations & Conclusion** | Briefly cover current limitations and wrap up for Q&A. |

### Likely Q&A Questions & Answers
- **Q: How did you use polymorphism?**
  - *A*: `UndergraduateStudent` and `GraduateStudent` both extend `Student` and override `getPassingGrade()` (60.0 vs 75.0) and `computeAcademicStanding(double gpa)` with different GPA thresholds.
- **Q: How is GPA calculated?**
  - *A*: Credit-weighted average: `Sum(gradePoints * credits) / Sum(credits)` across all graded enrollments, handled by `GpaCalculator`.
- **Q: What happens if a user enters invalid data?**
  - *A*: `StudentRecordService` validates inputs and throws custom checked exceptions (`ValidationException`, `InvalidGradeException`, `DuplicateEnrollmentException`), which `MainFrame` catches and displays in `JOptionPane` dialogs without crashing.

---

## 2. Individual Contribution Statement (Template — One Paragraph Per Member)

> **Instructions**: Replace the bracketed placeholders with your actual team members' names and GitHub handles before final submission.

**Member 1 — [Full Name] (`@github-username`):**
Designed the domain model and Object-Oriented architecture (`Person`, `Student`, `UndergraduateStudent`, `GraduateStudent`, `Course`, `Enrollment`), defined the `Gradable` and `Reportable` interfaces, and created the UML Class and Use Case diagrams in `docs/UML_Diagrams.md`. Also implemented the `GpaCalculator` logic for numeric-to-letter grade conversion and credit-weighted semester and cumulative GPA computation.

**Member 2 — [Full Name] (`@github-username`):**
Implemented the SQLite JDBC persistence layer (`DatabaseManager`, `Repository`, `SqliteStudentRepository`, `SqliteCourseRepository`, `SqliteEnrollmentRepository`) including foreign key constraints and prepared statements. Built the `StudentRecordService` validation rules and custom exception hierarchy (`StudentRecordException`, `ValidationException`, `InvalidGradeException`, `DuplicateEnrollmentException`, `StudentNotFoundException`, `CourseNotFoundException`, `DataPersistenceException`).

**Member 3 — [Full Name] (`@github-username`):**
Developed the Java Swing graphical user interface (`MainFrame` and `Main`), connecting all four tabs (Students, Courses, Enrollments & Grades, Transcript & GPA Report) with live table filtering, error dialogs, and `.txt` transcript export. Wrote the JUnit 5 unit test suite (`StudentRecordSystemTest`), compiled the 3–5 page project documentation, and coordinated the final demo presentation.
