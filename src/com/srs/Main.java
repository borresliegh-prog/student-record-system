package com.srs;

import com.srs.exception.StudentRecordException;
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
}
