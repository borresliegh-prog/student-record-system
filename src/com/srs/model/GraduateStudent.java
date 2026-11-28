package com.srs.model;

/**
 * Graduate student with stricter 75.0 passing threshold and 3.00 good-standing GPA.
 */
public class GraduateStudent extends Student {
    public static final String TYPE = "GRADUATE";

    public GraduateStudent(String studentId, String fullName, String email, String program, int yearLevel) {
        super(studentId, fullName, email, program, yearLevel);
    }

    @Override
    public String getStudentType() {
        return TYPE;
    }

    @Override
    public double getPassingGrade() {
        return 75.0;
    }

    @Override
    public String computeAcademicStanding(double gpa) {
        if (gpa >= 3.70) {
            return "Graduate Distinction";
        } else if (gpa >= 3.00) {
            return "Good Standing";
        } else if (gpa > 0.0) {
            return "Academic Probation";
        }
        return "No Graded Courses";
    }

    @Override
    public String getRoleDescription() {
        return "Graduate Student";
    }
}
