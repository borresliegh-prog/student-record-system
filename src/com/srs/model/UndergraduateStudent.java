package com.srs.model;

/**
 * Undergraduate student following CHED 75.0% minimum passing threshold (3.00)
 * on the inverted 1.00-5.00 Philippine collegiate grading scale.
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
        return 75.0;
    }

    @Override
    public String computeAcademicStanding(double gwa) {
        if (gwa <= 0.0) {
            return "No Graded Courses";
        } else if (gwa <= 1.75) {
            return "Dean's List";
        } else if (gwa <= 3.00) {
            return "Good Standing";
        }
        return "Academic Probation";
    }

    @Override
    public String getRoleDescription() {
        return "Undergraduate Student";
    }
}
