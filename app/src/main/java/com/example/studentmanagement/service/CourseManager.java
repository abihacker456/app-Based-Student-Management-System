package com.example.studentmanagement.service;

import com.example.studentmanagement.exception.DuplicateRecordException;
import com.example.studentmanagement.exception.RecordNotFoundException;
import com.example.studentmanagement.model.Course;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/** Stores courses and exposes every operation on them. */
public class CourseManager {
    private final Map<String, Course> courses = new LinkedHashMap<>();

    /** Adds a new course. Throws if the code is already taken. */
    public Course register(Course course) {
        if (courses.containsKey(course.getCode())) {
            throw new DuplicateRecordException(
                    "A course with code " + course.getCode() + " already exists.");
        }
        courses.put(course.getCode(), course);
        return course;
    }

    public Optional<Course> findByCode(String code) {
        if (code == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(courses.get(code.trim().toUpperCase(Locale.ROOT)));
    }

    public Course getByCode(String code) {
        return findByCode(code).orElseThrow(() ->
                new RecordNotFoundException("No course found with code " + code + "."));
    }

    /** Case-insensitive search over code, title and instructor. */
    public List<Course> search(String keyword) {
        String needle = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        if (needle.isEmpty()) {
            return getAll();
        }
        return courses.values().stream()
                .filter(c -> matches(c.getCode(), needle)
                        || matches(c.getTitle(), needle)
                        || matches(c.getInstructor(), needle))
                .collect(Collectors.toList());
    }

    /** Updates a course. A null argument keeps the current value. */
    public Course update(String code, String title, Integer credits, String instructor) {
        Course course = getByCode(code);
        if (title != null) {
            course.setTitle(title);
        }
        if (credits != null) {
            course.setCredits(credits);
        }
        if (instructor != null) {
            course.setInstructor(instructor);
        }
        return course;
    }

    public boolean delete(String code) {
        if (code == null) {
            return false;
        }
        return courses.remove(code.trim().toUpperCase(Locale.ROOT)) != null;
    }

    public List<Course> getAll() {
        return Collections.unmodifiableList(new ArrayList<>(courses.values()));
    }

    /** Removes every course (used by the settings screen). */
    public void clear() {
        courses.clear();
    }

    public int count() {
        return courses.size();
    }

    private static boolean matches(String value, String needle) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(needle);
    }
}
