package com.srs.model;

/**
 * Contract for any academic record that can be graded and contribute to GPA.
 */
public interface Gradable {
    Double getNumericGrade();

    String getLetterGrade();

    double getGradePoints();

    boolean isPassing(double passingThreshold);

    boolean hasGrade();
}
