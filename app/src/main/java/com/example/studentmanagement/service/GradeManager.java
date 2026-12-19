package com.example.studentmanagement.service;

import com.example.studentmanagement.model.Course;
import com.example.studentmanagement.model.Grade;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Records grades and calculates averages.
 *
 * <p>It depends on {@link CourseManager} so that credit-weighted averages can
 * use each course's credit value (constructor injection).
 */
public class GradeManager {
    private final Map<String, Grade> grades = new LinkedHashMap<>();
    private final CourseManager courses;

    public GradeManager(CourseManager courses) {
        this.courses = courses;
    }

    /** Adds a grade, or updates the score if the student already has one for the course. */
    public Grade record(String studentId, String courseCode, double score, String semester) {
        Course course = courses.getByCode(courseCode);
        String key = key(studentId, course.getCode());
        Grade grade = grades.get(key);
        if (grade == null) {
            grade = new Grade(studentId, course.getCode(), score, semester);
            grades.put(key, grade);
        } else {
            grade.setScore(score);
            grade.setSemester(semester);
        }
        return grade;
    }

    public List<Grade> gradesForStudent(String studentId) {
        String id = normalize(studentId);
        return grades.values().stream()
                .filter(g -> g.getStudentId().equals(id))
                .collect(Collectors.toList());
    }

    public List<Grade> gradesForCourse(String courseCode) {
        String code = normalize(courseCode);
        return grades.values().stream()
                .filter(g -> g.getCourseCode().equals(code))
                .collect(Collectors.toList());
    }

    public List<Grade> getAllGrades() {
        return new ArrayList<>(grades.values());
    }

    public boolean hasGradesForCourse(String courseCode) {
        return !gradesForCourse(courseCode).isEmpty();
    }

    /** Credit-weighted average percentage for one student. */
    public double averageForStudent(String studentId) {
        List<Grade> list = gradesForStudent(studentId);
        double total = 0;
        double weight = 0;
        for (Grade g : list) {
            int credits = creditsOf(g.getCourseCode());
            total += g.getScore() * credits;
            weight += credits;
        }
        return weight == 0 ? 0 : total / weight;
    }

    /** Credit-weighted GPA on the 4.0 scale for one student. */
    public double gradePointAverageForStudent(String studentId) {
        List<Grade> list = gradesForStudent(studentId);
        double total = 0;
        double weight = 0;
        for (Grade g : list) {
            int credits = creditsOf(g.getCourseCode());
            total += g.getGradePoint() * credits;
            weight += credits;
        }
        return weight == 0 ? 0 : total / weight;
    }

    /** Plain average percentage for one course. */
    public double averageForCourse(String courseCode) {
        List<Grade> list = gradesForCourse(courseCode);
        if (list.isEmpty()) {
            return 0;
        }
        double sum = 0;
        for (Grade g : list) {
            sum += g.getScore();
        }
        return sum / list.size();
    }

    /** Removes every grade belonging to a student. Returns how many were removed. */
    public int deleteByStudent(String studentId) {
        String id = normalize(studentId);
        int before = grades.size();
        grades.values().removeIf(g -> g.getStudentId().equals(id));
        return before - grades.size();
    }

    public boolean delete(String studentId, String courseCode) {
        return grades.remove(key(studentId, courseCode)) != null;
    }

    /** Removes every grade (used by the settings screen). */
    public void clear() {
        grades.clear();
    }

    private int creditsOf(String courseCode) {
        return courses.findByCode(courseCode).map(Course::getCredits).orElse(1);
    }

    private static String key(String studentId, String courseCode) {
        return normalize(studentId) + "|" + normalize(courseCode);
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toUpperCase(Locale.ROOT);
    }
}
