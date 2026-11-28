package com.srs;

import com.srs.exception.DuplicateEnrollmentException;
import com.srs.exception.InvalidGradeException;
import com.srs.exception.StudentNotFoundException;
import com.srs.exception.ValidationException;
import com.srs.model.Course;
import com.srs.model.Enrollment;
import com.srs.model.GraduateStudent;
import com.srs.model.Student;
import com.srs.model.UndergraduateStudent;
import com.srs.repository.DatabaseManager;
import com.srs.repository.SqliteCourseRepository;
import com.srs.repository.SqliteEnrollmentRepository;
import com.srs.repository.SqliteStudentRepository;
import com.srs.service.GpaCalculator;
import com.srs.service.StudentRecordService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 unit tests for the Student Record System.
 */
class StudentRecordSystemTest {

    @TempDir
    Path tempDir;

    private StudentRecordService service;

    @BeforeEach
    void setUp() throws Exception {
        Path dbFile = tempDir.resolve("test_records.db");
        DatabaseManager dbManager = new DatabaseManager(dbFile.toString());
        dbManager.initializeSchema();

        service = new StudentRecordService(
                new SqliteStudentRepository(dbManager),
                new SqliteCourseRepository(dbManager),
                new SqliteEnrollmentRepository(dbManager),
                new GpaCalculator()
        );
    }

    @Test
    void testWeightedGpaCalculationAndStanding() throws Exception {
        Student undergrad = new UndergraduateStudent(
                "S001", "Alice Cruz", "alice@univ.edu", "BS CS", 2);
        service.registerStudent(undergrad);
        service.addCourse(new Course("CS101", "OOP", 3));
        service.addCourse(new Course("CS102", "Databases", 4));

        Enrollment e1 = service.enrollStudent("S001", "CS101", "2026-1st");
        Enrollment e2 = service.enrollStudent("S001", "CS102", "2026-1st");

        service.recordGrade(e1.getEnrollmentId(), 95.0); // 1.25 * 3 = 3.75
        service.recordGrade(e2.getEnrollmentId(), 85.0); // 2.00 * 4 = 8.00

        double gwa = service.computeCumulativeGpa("S001");
        // (3.75 + 8.00) / 7 = 1.6785 -> 1.68
        assertEquals(1.68, gwa, 0.001);
        assertEquals("Dean's List", undergrad.computeAcademicStanding(gwa));
    }

    @Test
    void testPolymorphicPassingThresholds() {
        Student undergrad = new UndergraduateStudent("U1", "Undergrad", "u@univ.edu", "BS IT", 1);
        Student grad = new GraduateStudent("G1", "Grad", "g@univ.edu", "MS CS", 1);

        assertEquals(75.0, undergrad.getPassingGrade());
        assertEquals(85.0, grad.getPassingGrade());
        assertEquals("Dean's List", undergrad.computeAcademicStanding(1.50));
        assertEquals("Good Standing", grad.computeAcademicStanding(1.75));
    }

    @Test
    void testDuplicateEnrollmentThrowsException() throws Exception {
        service.registerStudent(new UndergraduateStudent("S002", "Bob Tan", "bob@univ.edu", "BS IS", 1));
        service.addCourse(new Course("IT101", "Intro to IT", 3));

        service.enrollStudent("S002", "IT101", "2026-1st");
        assertThrows(DuplicateEnrollmentException.class,
                () -> service.enrollStudent("S002", "IT101", "2026-1st"));
    }

    @Test
    void testInvalidGradeThrowsException() throws Exception {
        service.registerStudent(new UndergraduateStudent("S003", "Cara Lim", "cara@univ.edu", "BS CS", 3));
        service.addCourse(new Course("CS201", "Algorithms", 3));
        Enrollment e = service.enrollStudent("S003", "CS201", "2026-1st");

        assertThrows(InvalidGradeException.class, () -> service.recordGrade(e.getEnrollmentId(), 105.0));
        assertThrows(InvalidGradeException.class, () -> service.recordGrade(e.getEnrollmentId(), -2.0));
    }

    @Test
    void testValidationAndNotFoundExceptions() {
        assertThrows(ValidationException.class, () ->
                service.registerStudent(new UndergraduateStudent("S004", "Bad Email", "not-an-email", "BS CS", 1)));

        assertThrows(StudentNotFoundException.class, () ->
                service.generateTranscript("UNKNOWN-ID"));
    }

    @Test
    void testTranscriptGenerationAndExport() throws Exception {
        service.registerStudent(new UndergraduateStudent("S005", "Dan Lee", "dan@univ.edu", "BS CS", 4));
        service.addCourse(new Course("CS301", "Software Engineering", 3));
        Enrollment e = service.enrollStudent("S005", "CS301", "2026-1st");
        service.recordGrade(e.getEnrollmentId(), 97.0);

        Path exported = tempDir.resolve("dan_transcript.txt");
        service.exportTranscriptToFile("S005", exported);

        assertTrue(Files.exists(exported));
        String content = Files.readString(exported);
        assertTrue(content.contains("OFFICIAL ACADEMIC TRANSCRIPT"));
        assertTrue(content.contains("Dan Lee"));
        assertTrue(content.contains("1.00"));

        Path exportedPdf = tempDir.resolve("dan_transcript.pdf");
        service.exportTranscriptToPdf("S005", exportedPdf);
        assertTrue(Files.exists(exportedPdf));
        byte[] pdfBytes = Files.readAllBytes(exportedPdf);
        String pdfHeader = new String(pdfBytes, 0, Math.min(8, pdfBytes.length));
        assertTrue(pdfHeader.startsWith("%PDF-1.4"));
    }

    @Test
    void testUpdateCourse() throws Exception {
        service.addCourse(new Course("IT101", "Intro to Computing", 3));
        service.updateCourse(new Course("IT101", "Introduction to Computing", 4));
        Course updated = service.getAllCourses().stream()
                .filter(c -> "IT101".equals(c.getCourseCode()))
                .findFirst()
                .orElseThrow();
        assertEquals("Introduction to Computing", updated.getTitle());
        assertEquals(4, updated.getCredits());
    }

    @Test
    void testDatabaseBackup() throws Exception {
        Path dbFile = tempDir.resolve("test_records.db");
        DatabaseManager dbManager = new DatabaseManager(dbFile.toString());
        Path backupFile = tempDir.resolve("backups").resolve("backup_test.db");
        dbManager.backupDatabase(backupFile);
        assertTrue(Files.exists(backupFile));
        assertTrue(Files.size(backupFile) > 0);
    }

    @Test
    void testRetakeBestGradeAndIncDrpAndArchiving() throws Exception {
        service.registerStudent(new UndergraduateStudent("S010", "John Lei De Borja", "john@univ.edu", "BS IT", 2));
        service.addCourse(new Course("IT201", "Data Structures", 3));
        service.addCourse(new Course("IT202", "Web Systems", 3));

        // Failed first attempt (5.00), then retaken with 95.0 (1.25)
        Enrollment failAttempt = service.enrollStudent("S010", "IT201", "2026 - 1st Sem");
        service.recordGrade(failAttempt.getEnrollmentId(), 70.0);
        Enrollment retakeAttempt = service.enrollStudent("S010", "IT201", "2026 - 2nd Sem");
        service.recordGrade(retakeAttempt.getEnrollmentId(), 95.0);

        // INC should not pull down GWA
        Enrollment incCourse = service.enrollStudent("S010", "IT202", "2026 - 2nd Sem");
        service.markGradeStatus(incCourse.getEnrollmentId(), Enrollment.STATUS_INC);

        assertEquals(1.25, service.computeCumulativeGpa("S010"), 0.001);

        // Soft-delete / archive toggle
        assertEquals("ARCHIVED", service.toggleStudentArchive("S010"));
        assertEquals("ACTIVE", service.toggleStudentArchive("S010"));

        // YouTube-style fuzzy search
        assertTrue(com.srs.util.SearchUtil.matchesFuzzy("jldb", "John Lei De Borja"));
        assertTrue(com.srs.util.SearchUtil.matchesFuzzy("S10", "S010"));
        assertFalse(com.srs.util.SearchUtil.matchesFuzzy("xyz", "John Lei De Borja"));

        // Batch promotion (S010 is Year 2, Good/Dean's List -> promotes to Year 3)
        int promoted = service.promoteEligibleStudents();
        assertEquals(1, promoted);
        assertEquals(3, service.getStudentWithEnrollments("S010").getYearLevel());
    }
}
