package com.srs;

import com.srs.exception.StudentRecordException;
import com.srs.model.Course;
import com.srs.model.Enrollment;
import com.srs.model.GraduateStudent;
import com.srs.model.UndergraduateStudent;
import com.srs.repository.DatabaseManager;
import com.srs.repository.SqliteCourseRepository;
import com.srs.repository.SqliteEnrollmentRepository;
import com.srs.repository.SqliteStudentRepository;
import com.srs.service.GpaCalculator;
import com.srs.service.StudentRecordService;
import com.srs.ui.MainFrame;
import com.srs.ui.Theme;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Application entry point for the Student Record System.
 */
public class Main {
    public static void main(String[] args) {
        // Enable smooth text anti-aliasing before initializing AWT/Swing
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Swing Look & Feel
        }

        Theme.init();

        DatabaseManager dbManager = new DatabaseManager("student_records.db");
        try {
            dbManager.initializeSchema();
            StudentRecordService service = new StudentRecordService(
                    new SqliteStudentRepository(dbManager),
                    new SqliteCourseRepository(dbManager),
                    new SqliteEnrollmentRepository(dbManager),
                    new GpaCalculator()
            );
            seedSampleDataIfEmpty(service);

            SwingUtilities.invokeLater(() -> {
                MainFrame frame = new MainFrame(service);
                frame.setVisible(true);
            });
        } catch (StudentRecordException ex) {
            JOptionPane.showMessageDialog(null,
                    "Failed to start Student Record System:\n" + ex.getMessage(),
                    "Startup Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void seedSampleDataIfEmpty(StudentRecordService service) throws StudentRecordException {
        if (!service.getAllStudents().isEmpty()) {
            return;
        }

        // Sample Philippine University Students (FEU/CHED-style BSIT, BSCS, MSCS)
        service.registerStudent(new UndergraduateStudent(
                "2026-1001", "Althea Marie Villanueva", "althea.villanueva@univ.edu.ph", "BS Information Technology", 2));
        service.registerStudent(new UndergraduateStudent(
                "2026-1002", "Marco Paolo Mendoza", "marco.mendoza@univ.edu.ph", "BS Computer Science", 3));
        service.registerStudent(new UndergraduateStudent(
                "2026-1003", "Kyla Denise Bautista", "kyla.bautista@univ.edu.ph", "BS Information Technology", 1));
        service.registerStudent(new GraduateStudent(
                "2026-2001", "Rafael Antonio Soriano", "rafael.soriano@univ.edu.ph", "MS Computer Science", 1));

        // Sample Philippine University Courses
        service.addCourse(new Course("CCS0001", "Introduction to Computing", 3));
        service.addCourse(new Course("CCS0003", "Computer Programming 1", 3));
        service.addCourse(new Course("CCS0021", "Information Management", 3));
        service.addCourse(new Course("GED0001", "Purposive Communication", 3));
        service.addCourse(new Course("GED0011", "Science, Technology, and Society", 3));
        service.addCourse(new Course("MCS701", "Advanced Algorithms and Complexity", 3));

        // Althea (Dean's List - 1.25 GWA)
        Enrollment a1 = service.enrollStudent("2026-1001", "CCS0001", "2026 - 1st Semester");
        Enrollment a2 = service.enrollStudent("2026-1001", "CCS0003", "2026 - 1st Semester");
        Enrollment a3 = service.enrollStudent("2026-1001", "GED0001", "2026 - 1st Semester");
        Enrollment a4 = service.enrollStudent("2026-1001", "CCS0021", "2026 - 2nd Semester");
        service.recordGrade(a1.getEnrollmentId(), 97.5);
        service.recordGrade(a2.getEnrollmentId(), 94.0);
        service.recordGrade(a3.getEnrollmentId(), 91.5);
        service.recordGrade(a4.getEnrollmentId(), 95.0);

        // Marco (Good Standing - 2.00 GWA)
        Enrollment m1 = service.enrollStudent("2026-1002", "CCS0001", "2026 - 1st Semester");
        Enrollment m2 = service.enrollStudent("2026-1002", "CCS0021", "2026 - 1st Semester");
        Enrollment m3 = service.enrollStudent("2026-1002", "GED0011", "2026 - 1st Semester");
        service.recordGrade(m1.getEnrollmentId(), 86.0);
        service.recordGrade(m2.getEnrollmentId(), 83.5);
        service.recordGrade(m3.getEnrollmentId(), 89.0);

        // Kyla (Has 1 failed grade < 75 -> Academic Probation)
        Enrollment k1 = service.enrollStudent("2026-1003", "CCS0001", "2026 - 1st Semester");
        Enrollment k2 = service.enrollStudent("2026-1003", "CCS0003", "2026 - 1st Semester");
        Enrollment k3 = service.enrollStudent("2026-1003", "GED0001", "2026 - 1st Semester");
        service.recordGrade(k1.getEnrollmentId(), 76.5);
        service.recordGrade(k2.getEnrollmentId(), 71.0);
        service.recordGrade(k3.getEnrollmentId(), 80.0);

        // Rafael (Graduate student - 85.0 passing threshold)
        Enrollment r1 = service.enrollStudent("2026-2001", "MCS701", "2026 - 1st Semester");
        Enrollment r2 = service.enrollStudent("2026-2001", "CCS0021", "2026 - 1st Semester");
        service.recordGrade(r1.getEnrollmentId(), 95.0);
        service.recordGrade(r2.getEnrollmentId(), 82.0);
    }
}
