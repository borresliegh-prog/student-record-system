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

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Application entry point for the Student Record System.
 */
public class Main {
    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            // Fall back to default Swing Look & Feel
        }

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

    private static void seedSampleDataIfEmpty(StudentRecordService service) throws StudentRecordException {
        if (!service.getAllStudents().isEmpty()) {
            return;
        }
        service.registerStudent(new UndergraduateStudent(
                "2026-001", "Maria Clara Santos", "maria.santos@univ.edu", "BS Computer Science", 2));
        service.registerStudent(new GraduateStudent(
                "2026-101", "Juan Miguel Reyes", "juan.reyes@univ.edu", "MS Data Science", 1));

        service.addCourse(new Course("CS101", "Object-Oriented Programming", 3));
        service.addCourse(new Course("CS102", "Database Systems", 3));
        service.addCourse(new Course("MATH201", "Discrete Mathematics", 3));

        Enrollment e1 = service.enrollStudent("2026-001", "CS101", "2026-1st Sem");
        Enrollment e2 = service.enrollStudent("2026-001", "CS102", "2026-1st Sem");
        service.recordGrade(e1.getEnrollmentId(), 94.5);
        service.recordGrade(e2.getEnrollmentId(), 88.0);

        Enrollment g1 = service.enrollStudent("2026-101", "CS102", "2026-1st Sem");
        service.recordGrade(g1.getEnrollmentId(), 72.0); // Failing for graduate (threshold 75.0)
    }
}
