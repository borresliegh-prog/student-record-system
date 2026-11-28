package com.srs.model;

/**
 * Represents an academic course/subject in the catalog.
 */
public class Course {
    private final String courseCode;
    private String title;
    private int credits;

    public Course(String courseCode, String title, int credits) {
        this.courseCode = courseCode;
        this.title = title;
        this.credits = credits;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    @Override
    public String toString() {
        return courseCode + " - " + title + " (" + credits + " units)";
    }
}
