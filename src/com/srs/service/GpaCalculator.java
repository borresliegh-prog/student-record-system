package com.srs.service;

import com.srs.model.Enrollment;

import java.util.List;

/**
 * Utility/service class for converting numeric grades (0-100) to letter grades
 * and 4.0-scale grade points, and computing credit-weighted semester/cumulative GPA.
 */
public class GpaCalculator {

    public static String toLetterGrade(double numericGrade) {
        if (numericGrade >= 93.0) return "A";
        if (numericGrade >= 90.0) return "A-";
        if (numericGrade >= 87.0) return "B+";
        if (numericGrade >= 83.0) return "B";
        if (numericGrade >= 80.0) return "B-";
        if (numericGrade >= 77.0) return "C+";
        if (numericGrade >= 73.0) return "C";
        if (numericGrade >= 70.0) return "C-";
        if (numericGrade >= 65.0) return "D+";
        if (numericGrade >= 60.0) return "D";
        return "F";
    }

    public static double toGradePoints(double numericGrade) {
        if (numericGrade >= 93.0) return 4.00;
        if (numericGrade >= 90.0) return 3.70;
        if (numericGrade >= 87.0) return 3.30;
        if (numericGrade >= 83.0) return 3.00;
        if (numericGrade >= 80.0) return 2.70;
        if (numericGrade >= 77.0) return 2.30;
        if (numericGrade >= 73.0) return 2.00;
        if (numericGrade >= 70.0) return 1.70;
        if (numericGrade >= 65.0) return 1.30;
        if (numericGrade >= 60.0) return 1.00;
        return 0.00;
    }

    /**
     * Computes credit-weighted cumulative GPA across all graded enrollments.
     */
    public double computeCumulativeGpa(List<Enrollment> enrollments) {
        if (enrollments == null || enrollments.isEmpty()) {
            return 0.0;
        }
        double totalWeightedPoints = 0.0;
        int totalCredits = 0;

        for (Enrollment enrollment : enrollments) {
            if (enrollment.hasGrade()) {
                int credits = enrollment.getCourse().getCredits();
                totalWeightedPoints += enrollment.getGradePoints() * credits;
                totalCredits += credits;
            }
        }
        if (totalCredits == 0) {
            return 0.0;
        }
        return Math.round((totalWeightedPoints / totalCredits) * 100.0) / 100.0;
    }

    /**
     * Computes credit-weighted GPA for a specific semester.
     */
    public double computeSemesterGpa(List<Enrollment> enrollments, String semester) {
        if (enrollments == null || semester == null) {
            return 0.0;
        }
        List<Enrollment> semesterEnrollments = enrollments.stream()
                .filter(e -> semester.equalsIgnoreCase(e.getSemester()))
                .toList();
        return computeCumulativeGpa(semesterEnrollments);
    }

    /**
     * Counts total credits from graded enrollments.
     */
    public int computeEarnedCredits(List<Enrollment> enrollments, double passingThreshold) {
        if (enrollments == null) {
            return 0;
        }
        int earned = 0;
        for (Enrollment enrollment : enrollments) {
            if (enrollment.isPassing(passingThreshold)) {
                earned += enrollment.getCourse().getCredits();
            }
        }
        return earned;
    }
}
