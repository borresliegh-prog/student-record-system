package com.srs.model;

import com.srs.service.GpaCalculator;

/**
 * Represents a student's enrollment in a course for a specific semester,
 * supporting REGULAR numeric grades as well as INC (Incomplete) and DRP (Dropped) statuses.
 */
public class Enrollment implements Gradable {
    public static final String STATUS_REGULAR = "REGULAR";
    public static final String STATUS_INC = "INC";
    public static final String STATUS_DRP = "DRP";

    private int enrollmentId;
    private final String studentId;
    private final Course course;
    private final String semester;
    private Double numericGrade;
    private String gradeStatus;

    public Enrollment(int enrollmentId, String studentId, Course course, String semester, Double numericGrade) {
        this(enrollmentId, studentId, course, semester, numericGrade, STATUS_REGULAR);
    }

    public Enrollment(int enrollmentId, String studentId, Course course, String semester,
                      Double numericGrade, String gradeStatus) {
        this.enrollmentId = enrollmentId;
        this.studentId = studentId;
        this.course = course;
        this.semester = semester;
        this.numericGrade = numericGrade;
        this.gradeStatus = (gradeStatus == null || gradeStatus.isBlank())
                ? STATUS_REGULAR : gradeStatus.trim().toUpperCase();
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

    public String getGradeStatus() {
        return gradeStatus;
    }

    public void setGradeStatus(String gradeStatus) {
        this.gradeStatus = (gradeStatus == null || gradeStatus.isBlank())
                ? STATUS_REGULAR : gradeStatus.trim().toUpperCase();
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
        return STATUS_REGULAR.equalsIgnoreCase(gradeStatus) && numericGrade != null;
    }

    @Override
    public String getLetterGrade() {
        if (STATUS_INC.equalsIgnoreCase(gradeStatus)) {
            return "Incomplete";
        }
        if (STATUS_DRP.equalsIgnoreCase(gradeStatus)) {
            return "Dropped";
        }
        if (!hasGrade()) {
            return "Pending";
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
