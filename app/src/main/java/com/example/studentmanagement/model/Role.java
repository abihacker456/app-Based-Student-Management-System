package com.example.studentmanagement.model;

/** Who is using the app, and what they are allowed to do. */
public enum Role {
    ADMIN("Administrator"),
    REGISTRAR("Registrar"),
    INSTRUCTOR("Instructor"),
    STUDENT("Student");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public boolean canManageStudents() {
        return this == ADMIN || this == REGISTRAR;
    }

    public boolean canManageCourses() {
        return this == ADMIN || this == REGISTRAR;
    }

    public boolean canRecordGrades() {
        return this == ADMIN || this == REGISTRAR || this == INSTRUCTOR;
    }

    public boolean canResetData() {
        return this == ADMIN;
    }

    public boolean canManageUsers() {
        return this == ADMIN;
    }

    public boolean isStudent() {
        return this == STUDENT;
    }
}
