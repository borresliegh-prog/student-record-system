# PowerPoint Presentation Template — Student Record System

> **Target Duration:** 8–10 Minutes (+ Q&A)  
> **Recommended Theme:** Deep Navy (`#0F172A`), Royal Blue (`#2563EB`), White (`#FFFFFF`) — matches the app UI.

---

## Slide 1 — Title Slide
- **Title:** Student Record System
- **Subtitle:** Java Swing Desktop Application with SQLite (JDBC) & Philippine CHED 1.00–5.00 GWA Computation
- **Topic:** Project Topic #2
- **Presenters:** Laliegh Grace Borres, Jelica Dacumos, Jiro Estojero
- **Repository:** `https://github.com/borresliegh-prog/student-record-system`
- **Visual / Image:** App logo or screenshot of the **Student Directory** main screen.

---

## Slide 2 — Problem Statement & Objectives
- **Problem:** Manual grade computation, duplicate enrollments, and formatting official student transcripts are slow and error-prone.
- **Objectives:**
  1. Manage Undergraduate & Graduate student records and course catalogs.
  2. Prevent duplicate enrollments and validate numeric grades (`0–100`).
  3. Automatically transmute grades to the **Philippine CHED 1.00–5.00** scale and compute credit-weighted GWA.
  4. Persist data offline in **SQLite** and export official **Transcript of Records (PDF)**.
- **Visual / Image:** Simple 4-step workflow icon/diagram (Enroll → Grade → Compute GWA → Export PDF).

---

## Slide 3 — Core Features Overview
- **Students Tab:** Add, Update, Delete, Search/Filter; PH Program & Year Level dropdowns.
- **Courses Tab:** Add, Update, Delete subjects with Credit Units (`1–12`).
- **Enrollments & Grades Tab:** Searchable Student/Course dropdowns, PH Semesters/Terms, live table filter, auto CHED transmutation.
- **Transcript & GWA Tab:** Semester & Cumulative GWA, Academic Standing, one-click **Export to PDF**.
- **Visual / Image:** Collage of 2–3 screenshots from the app (`Students` and `Enrollments & Grades` tabs).

---

## Slide 4 — OOP Design & Architecture (20 pts Rubric)
- **Inheritance:** `Person` (abstract) → `Student` (abstract) → `UndergraduateStudent` / `GraduateStudent`.
- **Interfaces:** `Gradable` (`Enrollment`), `Reportable` (`Student`), `Repository<T, ID>` (SQLite repositories).
- **Polymorphism:**
  - `UndergraduateStudent`: `75.0%` (`3.00`) passing | Dean's List `<= 1.75`
  - `GraduateStudent`: `85.0%` (`2.00`) passing | Distinction `<= 1.50`
- **Visual / Image:** Exported PNG of the **UML Class Diagram** from `docs/UML_Diagrams.md` *(paste the Mermaid code into `mermaid.live` → Export PNG)*.

---

## Slide 5 — Philippine CHED 1.00–5.00 Grading & GWA Logic
- **Automatic Transmutation (`GpaCalculator.java`):**
  - `97–100` → `1.00` (Excellent) | `94–96` → `1.25` | `91–93` → `1.50`
  - `88–90` → `1.75` | `85–87` → `2.00` | `82–84` → `2.25`
  - `79–81` → `2.50` | `76–78` → `2.75` | `75` → `3.00` (Passing) | `< 75` → `5.00` (Failed)
- **Weighted GWA Formula:**
  - `GWA = Sum(CHED Grade × Credits) / Sum(Credits)`
- **Visual / Image:** Screenshot of the **Enrollments & Grades** table showing `Numeric`, `Remark`, and `CHED (1.0-5.0)` columns.

---

## Slide 6 — Database Design & Error Handling
- **SQLite (`student_records.db`) via JDBC:**
  - 3 tables: `students`, `courses`, `enrollments` with `FOREIGN KEY ... ON DELETE CASCADE` and `UNIQUE(student_id, course_code, semester)`.
- **Custom Checked Exceptions:**
  - `ValidationException`, `InvalidGradeException`, `DuplicateEnrollmentException`, `StudentNotFoundException`, `CourseNotFoundException`, `DataPersistenceException`.
- **Visual / Image:** Screenshot of an error dialog (e.g., entering grade `105` or duplicate enrollment) proving the app never crashes.

---

## Slide 7 — Official PDF Transcript Output
- Built with a custom pure-Java PDF writer (`SimplePdfExporter.java`, zero external PDF libraries).
- Displays Student Info Card, Per-Semester tables, `PASSED`/`FAILED` status, Semester GWA, Cumulative GWA, and Academic Standing.
- **Visual / Image:** Screenshot of `exports/transcript_2026-1001.pdf` opened in your PDF viewer!

---

## Slide 8 — Automated Testing (JUnit 5 Bonus)
- **7/7 JUnit 5 Tests Passing** (`run-tests.bat`):
  1. `testWeightedGpaCalculationAndStanding`
  2. `testPolymorphicPassingThresholds`
  3. `testDuplicateEnrollmentThrowsException`
  4. `testInvalidGradeThrowsException`
  5. `testValidationAndNotFoundExceptions`
  6. `testUpdateCourse`
  7. `testTranscriptGenerationAndExport` (verifies `.txt` and `%PDF-1.4` output)
- **Visual / Image:** Screenshot of the PowerShell/terminal output showing `7 tests successful, 0 tests failed`.

---

## Slide 9 — Live Demo Flow (Switch to App)
*(Presenter switches to the live `Student Record System` app)*
1. Show `Students` & `Courses` tabs.
2. Enroll a student + trigger duplicate enrollment error.
3. Enter an invalid grade (`105`) → then a valid grade (`95`).
4. Generate & Export Official Transcript PDF.
5. Run `run-tests.bat`.

---

## Slide 10 — Limitations, Team Contributions & Q&A
- **Limitations:** Single-user desktop SQLite database; fixed CHED 1.00–5.00 scale; no login authentication.
- **Team Contributions:**
  - **Laliegh Grace Borres (`@borresliegh-prog`)** — OOP Model, UML Diagrams, GWA Logic
  - **Jelica Dacumos** — SQLite JDBC Repositories, Validation, Custom Exceptions
  - **Jiro Estojero** — Java Swing UI, PDF Export, JUnit 5 Tests, Documentation
- **Thank You & Q&A!**
