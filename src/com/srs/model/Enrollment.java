package com.srs.model;

import com.srs.service.GpaCalculator;

/**
 * Represents a student's enrollment in a course for a specific semester,
 * implementing Gradable to support grade conversion and GPA calculation.
 */
public class Enrollment implements Gradable {
    private int enrollmentId;
    private final String studentId;
    private final Course course;
    private final String semester;
    private Double numericGrade;

    public Enrollment(int enrollmentId, String studentId, Course course, String semester, Double numericGrade) {
        this.enrollmentId = enrollmentId;
        this.studentId = studentId;
        this.course = course;
        this.semester = semester;
        this.numericGrade = numericGrade;
    }

    public int getEnrollmentId() {
        return enrollmentId;
    }

    public void setEnrollmentId(int enrollmentId) {
        this.enrollmentId = enrollmentId;
    }

    public String getStudentId() {
        return studentId;
    }

    public Course getCourse() {
        return course;
    }

    public String getSemester() {
        return semester;
    }

    @Override
    public Double getNumericGrade() {
        return numericGrade;
    }

    public void setNumericGrade(Double numericGrade) {
        this.numericGrade = numericGrade;
    }

    @Override
    public boolean hasGrade() {
        return numericGrade != null;
    }

    @Override
    public String getLetterGrade() {
        if (!hasGrade()) {
            return "N/A";
        }
        return GpaCalculator.toLetterGrade(numericGrade);
    }

    @Override
    public double getGradePoints() {
        if (!hasGrade()) {
            return 0.0;
        }
        return GpaCalculator.toGradePoints(numericGrade);
    }

    @Override
    public boolean isPassing(double passingThreshold) {
        return hasGrade() && numericGrade >= passingThreshold;
    }
}
