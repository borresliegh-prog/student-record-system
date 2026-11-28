package com.srs.model;

/**
 * Abstract base class representing a person in the academic system.
 * Demonstrates abstraction and encapsulation.
 */
public abstract class Person {
    private String fullName;
    private String email;

    protected Person(String fullName, String email) {
        this.fullName = fullName;
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Returns a human-readable role description (implemented polymorphically by subclasses).
     */
    public abstract String getRoleDescription();
}
