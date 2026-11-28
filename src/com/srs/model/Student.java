package com.srs.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Abstract Student entity extending Person and implementing Reportable.
 * Subclasses (UndergraduateStudent, GraduateStudent) define specific
 * passing thresholds and academic standing rules polymorphically.
 */
public abstract class Student extends Person implements Reportable {
    private final String studentId;
    private String program;
    private int yearLevel;
    private String status = "ACTIVE";
    private final List<Enrollment> enrollments;

    protected Student(String studentId, String fullName, String email, String program, int yearLevel) {
        super(fullName, email);
        this.studentId = studentId;
        this.program = program;
        this.yearLevel = yearLevel;
        this.enrollments = new ArrayList<>();
    }

    public String getStudentId() {
        return studentId;
    }

    public String getProgram() {
        return program;
    }

    public void setProgram(String program) {
        this.program = program;
    }

    public int getYearLevel() {
        return yearLevel;
    }

    public void setYearLevel(int yearLevel) {
        this.yearLevel = yearLevel;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = (status == null || status.isBlank()) ? "ACTIVE" : status.trim().toUpperCase();
    }

    public boolean isActive() {
        return "ACTIVE".equalsIgnoreCase(status);
    }

    public List<Enrollment> getEnrollments() {
        return Collections.unmodifiableList(enrollments);
    }

    public void setEnrollments(List<Enrollment> enrollments) {
        this.enrollments.clear();
        if (enrollments != null) {
            this.enrollments.addAll(enrollments);
        }
    }

    public void addEnrollment(Enrollment enrollment) {
        if (enrollment != null) {
            this.enrollments.add(enrollment);
        }
    }

    /**
     * Returns the student level type identifier ("UNDERGRADUATE" or "GRADUATE").
     */
    public abstract String getStudentType();

    /**
     * Minimum numeric grade required to pass a course.
     */
    public abstract double getPassingGrade();

    /**
     * Computes academic standing label based on cumulative GPA.
     */
    public abstract String computeAcademicStanding(double gpa);

    @Override
    public String generateReport() {
        return String.format("%s (%s) - %s | Year %d | %s",
                getFullName(), studentId, program, yearLevel, getRoleDescription());
    }

    @Override
    public String toString() {
        return studentId + " - " + getFullName();
    }
}
