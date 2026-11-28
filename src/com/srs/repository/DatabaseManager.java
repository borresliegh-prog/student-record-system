package com.srs.repository;

import com.srs.exception.DataPersistenceException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages SQLite JDBC connections and schema initialization.
 */
public class DatabaseManager {
    private final String dbFilePath;
    private final String jdbcUrl;

    public DatabaseManager(String dbFilePath) {
        this.dbFilePath = dbFilePath;
        this.jdbcUrl = "jdbc:sqlite:" + dbFilePath;
    }

    /**
     * Creates a full contingency backup copy of the SQLite database file.
     */
    public Path backupDatabase(Path targetFile) throws DataPersistenceException {
        try {
            Path source = Path.of(dbFilePath);
            if (!Files.exists(source)) {
                throw new DataPersistenceException("Database file not found: " + source, null);
            }
            if (targetFile.getParent() != null) {
                Files.createDirectories(targetFile.getParent());
            }
            Files.copy(source, targetFile, StandardCopyOption.REPLACE_EXISTING);
            return targetFile;
        } catch (IOException e) {
            throw new DataPersistenceException("Failed to backup database: " + e.getMessage(), e);
        }
    }

    public Connection getConnection() throws DataPersistenceException {
        try {
            Connection conn = DriverManager.getConnection(jdbcUrl);
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON;");
            }
            return conn;
        } catch (SQLException e) {
            throw new DataPersistenceException("Failed to connect to SQLite database: " + e.getMessage(), e);
        }
    }

    /**
     * Creates required tables if they do not already exist.
     */
    public void initializeSchema() throws DataPersistenceException {
        String createStudents = """
                CREATE TABLE IF NOT EXISTS students (
                    student_id TEXT PRIMARY KEY,
                    full_name TEXT NOT NULL,
                    email TEXT NOT NULL,
                    program TEXT NOT NULL,
                    year_level INTEGER NOT NULL,
                    student_type TEXT NOT NULL CHECK (student_type IN ('UNDERGRADUATE', 'GRADUATE')),
                    status TEXT NOT NULL DEFAULT 'ACTIVE'
                );
                """;

        String createCourses = """
                CREATE TABLE IF NOT EXISTS courses (
                    course_code TEXT PRIMARY KEY,
                    title TEXT NOT NULL,
                    credits INTEGER NOT NULL CHECK (credits > 0)
                );
                """;

        String createEnrollments = """
                CREATE TABLE IF NOT EXISTS enrollments (
                    enrollment_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    student_id TEXT NOT NULL,
                    course_code TEXT NOT NULL,
                    semester TEXT NOT NULL,
                    numeric_grade REAL,
                    grade_status TEXT NOT NULL DEFAULT 'REGULAR',
                    UNIQUE (student_id, course_code, semester),
                    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
                    FOREIGN KEY (course_code) REFERENCES courses(course_code) ON DELETE CASCADE
                );
                """;

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(createStudents);
            stmt.execute(createCourses);
            stmt.execute(createEnrollments);
            // Safe migrations for existing databases
            try { stmt.execute("ALTER TABLE students ADD COLUMN status TEXT NOT NULL DEFAULT 'ACTIVE'"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE enrollments ADD COLUMN grade_status TEXT NOT NULL DEFAULT 'REGULAR'"); } catch (SQLException ignored) {}
        } catch (SQLException e) {
            throw new DataPersistenceException("Failed to initialize database schema: " + e.getMessage(), e);
        }
    }
}
