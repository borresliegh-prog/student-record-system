package com.srs.repository;

import com.srs.exception.DataPersistenceException;
import com.srs.model.Course;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * SQLite JDBC implementation of Repository for Course entities.
 */
public class SqliteCourseRepository implements Repository<Course, String> {
    private final DatabaseManager dbManager;

    public SqliteCourseRepository(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    @Override
    public void save(Course course) throws DataPersistenceException {
        String sql = "INSERT INTO courses (course_code, title, credits) VALUES (?, ?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, course.getCourseCode());
            ps.setString(2, course.getTitle());
            ps.setInt(3, course.getCredits());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataPersistenceException("Failed to save course " + course.getCourseCode() + ": " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Course course) throws DataPersistenceException {
        String sql = "UPDATE courses SET title = ?, credits = ? WHERE course_code = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, course.getTitle());
            ps.setInt(2, course.getCredits());
            ps.setString(3, course.getCourseCode());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataPersistenceException("Failed to update course " + course.getCourseCode() + ": " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Course> findById(String courseCode) throws DataPersistenceException {
        String sql = "SELECT course_code, title, credits FROM courses WHERE course_code = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, courseCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataPersistenceException("Failed to find course " + courseCode + ": " + e.getMessage(), e);
        }
    }

    @Override
    public List<Course> findAll() throws DataPersistenceException {
        String sql = "SELECT course_code, title, credits FROM courses ORDER BY course_code";
        List<Course> courses = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                courses.add(mapRow(rs));
            }
            return courses;
        } catch (SQLException e) {
            throw new DataPersistenceException("Failed to list courses: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteById(String courseCode) throws DataPersistenceException {
        String sql = "DELETE FROM courses WHERE course_code = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, courseCode);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataPersistenceException("Failed to delete course " + courseCode + ": " + e.getMessage(), e);
        }
    }

    private Course mapRow(ResultSet rs) throws SQLException {
        return new Course(
                rs.getString("course_code"),
                rs.getString("title"),
                rs.getInt("credits")
        );
    }
}
