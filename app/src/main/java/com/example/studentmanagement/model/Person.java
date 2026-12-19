package com.example.studentmanagement.model;

import java.util.Locale;
import java.util.Objects;

/**
 * Abstract base class for people in the system.
 *
 * <p>OOP concepts demonstrated here:
 * <ul>
 *   <li><b>Abstraction</b> - Person cannot be instantiated; it only describes
 *       what every person has in common.</li>
 *   <li><b>Encapsulation</b> - fields are private and only reachable through
 *       getters and validating setters.</li>
 *   <li><b>Inheritance</b> - Student extends Person.</li>
 * </ul>
 */
public abstract class Person {
    private final String id;
    private String name;
    private String email;
    private String phone;

    protected Person(String id, String name, String email, String phone) {
        this.id = requireText(id, "ID").toUpperCase(Locale.ROOT);
        setName(name);
        setEmail(email);
        setPhone(phone);
    }

    public final String getId() {
        return id;
    }

    public final String getName() {
        return name;
    }

    public final void setName(String name) {
        this.name = requireText(name, "Name");
    }

    public final String getEmail() {
        return email;
    }

    public final void setEmail(String email) {
        String value = email == null ? "" : email.trim();
        if (!value.isEmpty() && !value.contains("@")) {
            throw new IllegalArgumentException("Invalid email address: " + email);
        }
        this.email = value;
    }

    public final String getPhone() {
        return phone;
    }

    public final void setPhone(String phone) {
        this.phone = phone == null ? "" : phone.trim();
    }

    /** Describes the concrete type of person, used in listings. */
    public abstract String getRole();

    protected static String requireText(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " cannot be empty.");
        }
        return value.trim();
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, "%s %s (%s)", getRole(), name, id);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Person)) {
            return false;
        }
        return id.equals(((Person) other).id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
