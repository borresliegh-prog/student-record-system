package com.srs.repository;

import com.srs.exception.DataPersistenceException;
import com.srs.model.Course;
import com.srs.model.Enrollment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * SQLite JDBC repository for Enrollment records (joining Course metadata).
 */
public class SqliteEnrollmentRepository {
    private final DatabaseManager dbManager;

    public SqliteEnrollmentRepository(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public Enrollment save(Enrollment enrollment) throws DataPersistenceException {
        String sql = "INSERT INTO enrollments (student_id, course_code, semester, numeric_grade, grade_status) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, enrollment.getStudentId());
            ps.setString(2, enrollment.getCourse().getCourseCode());
            ps.setString(3, enrollment.getSemester());
            if (enrollment.getNumericGrade() == null) {
                ps.setNull(4, Types.REAL);
            } else {
                ps.setDouble(4, enrollment.getNumericGrade());
            }
            ps.setString(5, enrollment.getGradeStatus());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    enrollment.setEnrollmentId(keys.getInt(1));
                }
            }
            return enrollment;
        } catch (SQLException e) {
            throw new DataPersistenceException("Failed to save enrollment: " + e.getMessage(), e);
        }
    }

    public void updateGrade(int enrollmentId, Double numericGrade, String gradeStatus) throws DataPersistenceException {
        String sql = "UPDATE enrollments SET numeric_grade = ?, grade_status = ? WHERE enrollment_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (numericGrade == null) {
                ps.setNull(1, Types.REAL);
            } else {
                ps.setDouble(1, numericGrade);
            }
            ps.setString(2, gradeStatus);
            ps.setInt(3, enrollmentId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataPersistenceException("Failed to update grade for enrollment " + enrollmentId + ": " + e.getMessage(), e);
        }
    }

    public boolean exists(String studentId, String courseCode, String semester) throws DataPersistenceException {
        String sql = "SELECT 1 FROM enrollments WHERE student_id = ? AND course_code = ? AND LOWER(semester) = LOWER(?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ps.setString(2, courseCode);
            ps.setString(3, semester);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataPersistenceException("Failed to check duplicate enrollment: " + e.getMessage(), e);
        }
    }

    public Optional<Enrollment> findById(int enrollmentId) throws DataPersistenceException {
        String sql = """
                SELECT e.enrollment_id, e.student_id, e.semester, e.numeric_grade, e.grade_status,
                       c.course_code, c.title, c.credits
                FROM enrollments e
                JOIN courses c ON e.course_code = c.course_code
                WHERE e.enrollment_id = ?
                """;
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, enrollmentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataPersistenceException("Failed to find enrollment " + enrollmentId + ": " + e.getMessage(), e);
        }
    }

    public List<Enrollment> findByStudentId(String studentId) throws DataPersistenceException {
        String sql = """
                SELECT e.enrollment_id, e.student_id, e.semester, e.numeric_grade, e.grade_status,
                       c.course_code, c.title, c.credits
                FROM enrollments e
                JOIN courses c ON e.course_code = c.course_code
                WHERE e.student_id = ?
                ORDER BY e.semester, c.course_code
                """;
        List<Enrollment> list = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DataPersistenceException("Failed to list enrollments for student " + studentId + ": " + e.getMessage(), e);
        }
    }

    public List<Enrollment> findAll() throws DataPersistenceException {
        String sql = """
                SELECT e.enrollment_id, e.student_id, e.semester, e.numeric_grade, e.grade_status,
                       c.course_code, c.title, c.credits
                FROM enrollments e
                JOIN courses c ON e.course_code = c.course_code
                ORDER BY e.student_id, e.semester, c.course_code
                """;
        List<Enrollment> list = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DataPersistenceException("Failed to list all enrollments: " + e.getMessage(), e);
        }
    }

    public boolean deleteById(int enrollmentId) throws DataPersistenceException {
        String sql = "DELETE FROM enrollments WHERE enrollment_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, enrollmentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataPersistenceException("Failed to delete enrollment " + enrollmentId + ": " + e.getMessage(), e);
        }
    }

    private Enrollment mapRow(ResultSet rs) throws SQLException {
        Course course = new Course(
                rs.getString("course_code"),
                rs.getString("title"),
                rs.getInt("credits")
        );
        Object gradeObj = rs.getObject("numeric_grade");
        Double numericGrade = gradeObj == null ? null : ((Number) gradeObj).doubleValue();
        String gradeStatus = rs.getString("grade_status");
        return new Enrollment(
                rs.getInt("enrollment_id"),
                rs.getString("student_id"),
                course,
                rs.getString("semester"),
                numericGrade,
                gradeStatus
        );
    }
}
