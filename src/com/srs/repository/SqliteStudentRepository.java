package com.srs.repository;

import com.srs.exception.DataPersistenceException;
import com.srs.model.GraduateStudent;
import com.srs.model.Student;
import com.srs.model.UndergraduateStudent;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * SQLite JDBC implementation of Repository for Student entities.
 */
public class SqliteStudentRepository implements Repository<Student, String> {
    private final DatabaseManager dbManager;

    public SqliteStudentRepository(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    @Override
    public void save(Student student) throws DataPersistenceException {
        String sql = "INSERT INTO students (student_id, full_name, email, program, year_level, student_type, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, student.getStudentId());
            ps.setString(2, student.getFullName());
            ps.setString(3, student.getEmail());
            ps.setString(4, student.getProgram());
            ps.setInt(5, student.getYearLevel());
            ps.setString(6, student.getStudentType());
            ps.setString(7, student.getStatus());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataPersistenceException("Failed to save student " + student.getStudentId() + ": " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Student student) throws DataPersistenceException {
        String sql = "UPDATE students SET full_name = ?, email = ?, program = ?, year_level = ?, student_type = ?, status = ? WHERE student_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, student.getFullName());
            ps.setString(2, student.getEmail());
            ps.setString(3, student.getProgram());
            ps.setInt(4, student.getYearLevel());
            ps.setString(5, student.getStudentType());
            ps.setString(6, student.getStatus());
            ps.setString(7, student.getStudentId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataPersistenceException("Failed to update student " + student.getStudentId() + ": " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Student> findById(String studentId) throws DataPersistenceException {
        String sql = "SELECT student_id, full_name, email, program, year_level, student_type, status FROM students WHERE student_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataPersistenceException("Failed to find student " + studentId + ": " + e.getMessage(), e);
        }
    }

    @Override
    public List<Student> findAll() throws DataPersistenceException {
        String sql = "SELECT student_id, full_name, email, program, year_level, student_type, status FROM students ORDER BY status, student_id";
        List<Student> students = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                students.add(mapRow(rs));
            }
            return students;
        } catch (SQLException e) {
            throw new DataPersistenceException("Failed to list students: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteById(String studentId) throws DataPersistenceException {
        String sql = "DELETE FROM students WHERE student_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataPersistenceException("Failed to delete student " + studentId + ": " + e.getMessage(), e);
        }
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        String id = rs.getString("student_id");
        String name = rs.getString("full_name");
        String email = rs.getString("email");
        String program = rs.getString("program");
        int yearLevel = rs.getInt("year_level");
        String type = rs.getString("student_type");
        String status = rs.getString("status");

        Student student = GraduateStudent.TYPE.equalsIgnoreCase(type)
                ? new GraduateStudent(id, name, email, program, yearLevel)
                : new UndergraduateStudent(id, name, email, program, yearLevel);
        student.setStatus(status);
        return student;
    }
}
