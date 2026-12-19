package com.example.studentmanagement.service;

import com.example.studentmanagement.exception.DuplicateRecordException;
import com.example.studentmanagement.exception.RecordNotFoundException;
import com.example.studentmanagement.model.Student;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/** Stores students and exposes every operation on them. */
public class StudentManager {
    private final Map<String, Student> students = new LinkedHashMap<>();

    /** Adds a new student. Throws if the ID is already taken. */
    public Student register(Student student) {
        if (students.containsKey(student.getId())) {
            throw new DuplicateRecordException(
                    "A student with ID " + student.getId() + " already exists.");
        }
        students.put(student.getId(), student);
        return student;
    }

    public Optional<Student> findById(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(students.get(id.trim().toUpperCase(Locale.ROOT)));
    }

    public Student getById(String id) {
        return findById(id).orElseThrow(() ->
                new RecordNotFoundException("No student found with ID " + id + "."));
    }

    /** Case-insensitive search over ID, name, email and department. */
    public List<Student> search(String keyword) {
        String needle = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        if (needle.isEmpty()) {
            return getAll();
        }
        return students.values().stream()
                .filter(s -> matches(s.getId(), needle)
                        || matches(s.getName(), needle)
                        || matches(s.getEmail(), needle)
                        || matches(s.getDepartment(), needle))
                .collect(Collectors.toList());
    }

    /**
     * Updates a student's details. A null argument keeps the current value.
     *
     * @return the updated student
     */
    public Student update(String id, String name, String email, String phone,
                          String department, Integer yearOfStudy, Boolean active) {
        Student student = getById(id);
        if (name != null) {
            student.setName(name);
        }
        if (email != null) {
            student.setEmail(email);
        }
        if (phone != null) {
            student.setPhone(phone);
        }
        if (department != null) {
            student.setDepartment(department);
        }
        if (yearOfStudy != null) {
            student.setYearOfStudy(yearOfStudy);
        }
        if (active != null) {
            student.setActive(active);
        }
        return student;
    }

    public boolean delete(String id) {
        if (id == null) {
            return false;
        }
        return students.remove(id.trim().toUpperCase(Locale.ROOT)) != null;
    }

    public List<Student> getAll() {
        return Collections.unmodifiableList(new ArrayList<>(students.values()));
    }

    /** Removes every student (used by the settings screen). */
    public void clear() {
        students.clear();
    }

    public int count() {
        return students.size();
    }

    private static boolean matches(String value, String needle) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(needle);
    }
}
