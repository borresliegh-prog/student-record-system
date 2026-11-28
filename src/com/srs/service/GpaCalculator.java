package com.srs.service;

import com.srs.model.Enrollment;

import java.util.List;

/**
 * Utility/service class for converting numeric grades (0-100) to the
 * Philippine CHED-aligned 1.00-5.00 collegiate grading scale (1.00 highest,
 * 3.00 passing at 75%, 5.00 failed) and computing credit-weighted GWA.
 */
public class GpaCalculator {

    /**
     * Converts a 0-100 numeric grade to a CHED descriptive remark.
     */
    public static String toLetterGrade(double numericGrade) {
        if (numericGrade >= 94.0) return "Excellent";
        if (numericGrade >= 88.0) return "Very Good";
        if (numericGrade >= 82.0) return "Good";
        if (numericGrade >= 76.0) return "Satisfactory";
        if (numericGrade >= 75.0) return "Passing";
        return "Failed";
    }

    /**
     * Converts a 0-100 numeric grade to the Philippine 1.00-5.00 grade point scale.
     */
    public static double toGradePoints(double numericGrade) {
        if (numericGrade >= 97.0) return 1.00;
        if (numericGrade >= 94.0) return 1.25;
        if (numericGrade >= 91.0) return 1.50;
        if (numericGrade >= 88.0) return 1.75;
        if (numericGrade >= 85.0) return 2.00;
        if (numericGrade >= 82.0) return 2.25;
        if (numericGrade >= 79.0) return 2.50;
        if (numericGrade >= 76.0) return 2.75;
        if (numericGrade >= 75.0) return 3.00;
        return 5.00;
    }

    /**
     * Computes credit-weighted cumulative GWA across all graded enrollments.
     * Applies best-grade retake policy: if a course is retaken across semesters,
     * only the best (lowest CHED grade point) attempt counts toward cumulative GWA.
     * INC and DRP enrollments are excluded from GWA computation.
     */
    public double computeCumulativeGpa(List<Enrollment> enrollments) {
        if (enrollments == null || enrollments.isEmpty()) {
            return 0.0;
        }
        java.util.Map<String, Enrollment> bestByCourse = new java.util.LinkedHashMap<>();
        for (Enrollment enrollment : enrollments) {
            if (!enrollment.hasGrade()) {
                continue;
            }
            String code = enrollment.getCourse().getCourseCode();
            Enrollment existing = bestByCourse.get(code);
            // Inverted scale: lower CHED grade point is better (1.00 < 5.00)
            if (existing == null || enrollment.getGradePoints() < existing.getGradePoints()) {
                bestByCourse.put(code, enrollment);
            }
        }
        return computeWeightedAverage(new java.util.ArrayList<>(bestByCourse.values()));
    }

    /**
     * Computes credit-weighted GWA for a specific semester.
     */
    public double computeSemesterGpa(List<Enrollment> enrollments, String semester) {
        if (enrollments == null || semester == null) {
            return 0.0;
        }
        List<Enrollment> semesterEnrollments = enrollments.stream()
                .filter(e -> semester.equalsIgnoreCase(e.getSemester()))
                .toList();
        return computeWeightedAverage(semesterEnrollments);
    }

    private double computeWeightedAverage(List<Enrollment> enrollments) {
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
     * Counts total credits from passing graded enrollments.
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
