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

        service.recordGrade(e1.getEnrollmentId(), 95.0); // A = 4.00 * 3 = 12.0
        service.recordGrade(e2.getEnrollmentId(), 85.0); // B = 3.00 * 4 = 12.0

        double gpa = service.computeCumulativeGpa("S001");
        // (12.0 + 12.0) / 7 = 3.4285 -> 3.43
        assertEquals(3.43, gpa, 0.001);
        assertEquals("Good Standing", undergrad.computeAcademicStanding(gpa));
    }

    @Test
    void testPolymorphicPassingThresholds() {
        Student undergrad = new UndergraduateStudent("U1", "Undergrad", "u@univ.edu", "BS IT", 1);
        Student grad = new GraduateStudent("G1", "Grad", "g@univ.edu", "MS CS", 1);

        assertEquals(60.0, undergrad.getPassingGrade());
        assertEquals(75.0, grad.getPassingGrade());
        assertEquals("Dean's List", undergrad.computeAcademicStanding(3.60));
        assertEquals("Good Standing", grad.computeAcademicStanding(3.50));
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
        service.recordGrade(e.getEnrollmentId(), 93.0);

        Path exported = tempDir.resolve("dan_transcript.txt");
        service.exportTranscriptToFile("S005", exported);

        assertTrue(Files.exists(exported));
        String content = Files.readString(exported);
        assertTrue(content.contains("OFFICIAL ACADEMIC TRANSCRIPT"));
        assertTrue(content.contains("Dan Lee"));
        assertTrue(content.contains("4.00 / 4.00"));

        Path exportedPdf = tempDir.resolve("dan_transcript.pdf");
        service.exportTranscriptToPdf("S005", exportedPdf);
        assertTrue(Files.exists(exportedPdf));
        byte[] pdfBytes = Files.readAllBytes(exportedPdf);
        String pdfHeader = new String(pdfBytes, 0, Math.min(8, pdfBytes.length));
        assertTrue(pdfHeader.startsWith("%PDF-1.4"));
    }
}
