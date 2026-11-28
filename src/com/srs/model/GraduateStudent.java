package com.srs.model;

/**
 * Graduate student with stricter 85.0% passing threshold (2.00)
 * on the inverted 1.00-5.00 Philippine collegiate grading scale.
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
        return 85.0;
    }

    @Override
    public String computeAcademicStanding(double gwa) {
        if (gwa <= 0.0) {
            return "No Graded Courses";
        } else if (gwa <= 1.50) {
            return "Graduate Distinction";
        } else if (gwa <= 2.00) {
            return "Good Standing";
        }
        return "Academic Probation";
    }

    @Override
    public String getRoleDescription() {
        return "Graduate Student";
    }
}
