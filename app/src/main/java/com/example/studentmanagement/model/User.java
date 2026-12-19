package com.example.studentmanagement.model;

import java.util.Locale;

/** A local account that can sign in to the app. */
public class User {
    private final String username;
    private final String displayName;
    private final Role role;
    private final String linkedStudentId;
    private final String passwordHash;

    public User(String username, String displayName, Role role,
                String linkedStudentId, String passwordHash) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        if (role == null) {
            throw new IllegalArgumentException("Role cannot be empty.");
        }
        this.username = username.trim().toLowerCase(Locale.ROOT);
        this.displayName = displayName == null || displayName.trim().isEmpty()
                ? this.username
                : displayName.trim();
        this.role = role;
        this.linkedStudentId = linkedStudentId == null || linkedStudentId.trim().isEmpty()
                ? null
                : linkedStudentId.trim().toUpperCase(Locale.ROOT);
        this.passwordHash = passwordHash;
    }

    public String getUsername() {
        return username;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Role getRole() {
        return role;
    }

    /** Student record this account belongs to, or null for staff accounts. */
    public String getLinkedStudentId() {
        return linkedStudentId;
    }

    public String getPasswordHash() {
        return passwordHash;
    }
}
