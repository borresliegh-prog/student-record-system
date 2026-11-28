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
                MainFrame frame = new MainFrame(service, dbManager);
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

        // 8 Sample Philippine University Students
        service.registerStudent(new UndergraduateStudent(
                "2026-1001", "Althea Marie Villanueva", "althea.villanueva@univ.edu.ph", "BS Information Technology", 2));
        service.registerStudent(new UndergraduateStudent(
                "2026-1002", "Marco Paolo Mendoza", "marco.mendoza@univ.edu.ph", "BS Computer Science", 3));
        service.registerStudent(new UndergraduateStudent(
                "2026-1003", "Kyla Denise Bautista", "kyla.bautista@univ.edu.ph", "BS Information Technology", 1));
        service.registerStudent(new UndergraduateStudent(
                "2026-1004", "Joshua Gabriel Navarro", "joshua.navarro@univ.edu.ph", "BS Information Systems", 2));
        service.registerStudent(new UndergraduateStudent(
                "2026-1005", "Bianca Isabel Mercado", "bianca.mercado@univ.edu.ph", "BS Accountancy", 3));
        service.registerStudent(new UndergraduateStudent(
                "2026-1006", "Christian Lloyd Ramos", "christian.ramos@univ.edu.ph", "BS Computer Engineering", 4));
        service.registerStudent(new UndergraduateStudent(
                "2026-1007", "Samantha Nicole Aquino", "samantha.aquino@univ.edu.ph", "BS Nursing", 2));
        service.registerStudent(new GraduateStudent(
                "2026-2001", "Rafael Antonio Soriano", "rafael.soriano@univ.edu.ph", "MS Computer Science", 1));

        // 10 Sample Philippine University Courses
        service.addCourse(new Course("CCS0001", "Introduction to Computing", 3));
        service.addCourse(new Course("CCS0003", "Computer Programming 1", 3));
        service.addCourse(new Course("CCS0021", "Information Management", 3));
        service.addCourse(new Course("IT0011", "Networking & Data Comm", 3));
        service.addCourse(new Course("CS0025", "Data Structures & Algorithms", 3));
        service.addCourse(new Course("GED0001", "Purposive Communication", 3));
        service.addCourse(new Course("GED0011", "Science, Technology, & Society", 3));
        service.addCourse(new Course("GED0019", "Understanding the Self", 3));
        service.addCourse(new Course("ACT0010", "Financial Accounting", 3));
        service.addCourse(new Course("MCS701", "Advanced Algorithms & Complexity", 3));

        // Althea (Dean's List)
        enrollAndGrade(service, "2026-1001", "CCS0001", "2026 - 1st Semester", 97.5);
        enrollAndGrade(service, "2026-1001", "CCS0003", "2026 - 1st Semester", 94.0);
        enrollAndGrade(service, "2026-1001", "GED0001", "2026 - 1st Semester", 91.5);
        enrollAndGrade(service, "2026-1001", "CCS0021", "2026 - 2nd Semester", 95.0);
        enrollAndGrade(service, "2026-1001", "IT0011", "2026 - 2nd Semester", 93.0);

        // Marco (Good Standing)
        enrollAndGrade(service, "2026-1002", "CCS0001", "2026 - 1st Semester", 86.0);
        enrollAndGrade(service, "2026-1002", "CCS0021", "2026 - 1st Semester", 83.5);
        enrollAndGrade(service, "2026-1002", "CS0025", "2026 - 2nd Semester", 89.0);
        enrollAndGrade(service, "2026-1002", "GED0011", "2026 - 2nd Semester", 87.0);

        // Kyla (Probation example)
        enrollAndGrade(service, "2026-1003", "CCS0001", "2026 - 1st Semester", 76.5);
        enrollAndGrade(service, "2026-1003", "CCS0003", "2026 - 1st Semester", 71.0);
        enrollAndGrade(service, "2026-1003", "GED0001", "2026 - 1st Semester", 80.0);

        // Joshua
        enrollAndGrade(service, "2026-1004", "CCS0001", "2026 - 1st Semester", 88.5);
        enrollAndGrade(service, "2026-1004", "CCS0021", "2026 - 1st Semester", 91.0);
        enrollAndGrade(service, "2026-1004", "GED0019", "2026 - 2nd Semester", 94.5);

        // Bianca
        enrollAndGrade(service, "2026-1005", "ACT0010", "2026 - 1st Semester", 96.0);
        enrollAndGrade(service, "2026-1005", "GED0001", "2026 - 1st Semester", 92.0);
        enrollAndGrade(service, "2026-1005", "GED0019", "2026 - 2nd Semester", 90.0);

        // Christian
        enrollAndGrade(service, "2026-1006", "CS0025", "2026 - 1st Semester", 84.0);
        enrollAndGrade(service, "2026-1006", "IT0011", "2026 - 1st Semester", 81.5);

        // Samantha (1 pending grade)
        enrollAndGrade(service, "2026-1007", "GED0011", "2026 - 1st Semester", 92.5);
        service.enrollStudent("2026-1007", "GED0019", "2026 - 2nd Semester");

        // Rafael (Graduate student)
        enrollAndGrade(service, "2026-2001", "MCS701", "2026 - 1st Semester", 95.0);
        enrollAndGrade(service, "2026-2001", "CCS0021", "2026 - 1st Semester", 82.0);
    }

    private static void enrollAndGrade(StudentRecordService service, String studentId,
                                       String courseCode, String semester, double grade) throws StudentRecordException {
        Enrollment e = service.enrollStudent(studentId, courseCode, semester);
        service.recordGrade(e.getEnrollmentId(), grade);
    }
}
