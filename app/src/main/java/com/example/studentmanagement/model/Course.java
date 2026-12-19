package com.example.studentmanagement.model;

import java.util.Locale;
import java.util.Objects;

/** A course that students can be graded in. */
public class Course {
    private final String code;
    private String title;
    private int credits;
    private String instructor;

    public Course(String code, String title, int credits, String instructor) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("Course code cannot be empty.");
        }
        this.code = code.trim().toUpperCase(Locale.ROOT);
        setTitle(title);
        setCredits(credits);
        setInstructor(instructor);
    }

    public String getCode() {
        return code;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Course title cannot be empty.");
        }
        this.title = title.trim();
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        if (credits < 1 || credits > 10) {
            throw new IllegalArgumentException("Credits must be between 1 and 10.");
        }
        this.credits = credits;
    }

    public String getInstructor() {
        return instructor;
    }

    public void setInstructor(String instructor) {
        this.instructor = instructor == null ? "" : instructor.trim();
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, "%s - %s", code, title);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Course)) {
            return false;
        }
        return code.equals(((Course) other).code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }
}
