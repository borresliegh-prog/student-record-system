package com.srs.model;

/**
 * Undergraduate student with standard 60.0 passing threshold and 2.00 good-standing GPA.
 */
public class UndergraduateStudent extends Student {
    public static final String TYPE = "UNDERGRADUATE";

    public UndergraduateStudent(String studentId, String fullName, String email, String program, int yearLevel) {
        super(studentId, fullName, email, program, yearLevel);
    }

    @Override
    public String getStudentType() {
        return TYPE;
    }

    @Override
    public double getPassingGrade() {
        return 60.0;
    }

    @Override
    public String computeAcademicStanding(double gpa) {
        if (gpa >= 3.50) {
            return "Dean's List";
        } else if (gpa >= 2.00) {
            return "Good Standing";
        } else if (gpa > 0.0) {
            return "Academic Probation";
        }
        return "No Graded Courses";
    }

    @Override
    public String getRoleDescription() {
        return "Undergraduate Student";
    }
}
