package com.example.studentmanagement.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.studentmanagement.model.Course;
import com.example.studentmanagement.model.Grade;
import com.example.studentmanagement.model.Student;
import com.example.studentmanagement.service.AuthManager;
import com.example.studentmanagement.service.CourseManager;
import com.example.studentmanagement.service.GradeManager;
import com.example.studentmanagement.service.StudentManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

/**
 * Single access point to the data for the UI.
 *
 * <p>It wraps the three manager classes and saves every change to
 * SharedPreferences as JSON, so records survive app restarts.
 */
public final class SmsRepository {
    public static final String PREFS_NAME = "student_management";
    public static final String KEY_THEME_MODE = "theme_mode";

    private static final String KEY_STUDENTS = "students";
    private static final String KEY_COURSES = "courses";
    private static final String KEY_GRADES = "grades";

    private static SmsRepository instance;

    private final SharedPreferences preferences;
    private final AuthManager auth;
    private final StudentManager students = new StudentManager();
    private final CourseManager courses = new CourseManager();
    private final GradeManager grades = new GradeManager(courses);

    public static synchronized SmsRepository getInstance(Context context) {
        if (instance == null) {
            instance = new SmsRepository(context.getApplicationContext());
        }
        return instance;
    }

    private SmsRepository(Context context) {
        preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        auth = AuthManager.getInstance(context);
        load();
    }

    // ------------------------------------------------------------------
    // Students
    // ------------------------------------------------------------------

    public List<Student> getStudents() {
        return students.getAll();
    }

    public List<Student> searchStudents(String keyword) {
        return students.search(keyword);
    }

    public Student findStudent(String id) {
        return students.findById(id).orElse(null);
    }

    public Student registerStudent(Student student) {
        requireCanManageStudents();
        Student saved = students.register(student);
        save();
        return saved;
    }

    public Student updateStudent(String id, String name, String email, String phone,
                                 String department, Integer yearOfStudy, Boolean active) {
        requireCanManageStudents();
        Student saved = students.update(id, name, email, phone, department, yearOfStudy, active);
        save();
        return saved;
    }

    /** Deletes a student together with all of their grades. */
    public void deleteStudent(String id) {
        requireCanManageStudents();
        students.delete(id);
        grades.deleteByStudent(id);
        save();
    }

    // ------------------------------------------------------------------
    // Courses
    // ------------------------------------------------------------------

    public List<Course> getCourses() {
        return courses.getAll();
    }

    public List<Course> searchCourses(String keyword) {
        return courses.search(keyword);
    }

    public Course findCourse(String code) {
        return courses.findByCode(code).orElse(null);
    }

    public Course registerCourse(Course course) {
        requireCanManageCourses();
        Course saved = courses.register(course);
        save();
        return saved;
    }

    public Course updateCourse(String code, String title, Integer credits, String instructor) {
        requireCanManageCourses();
        Course saved = courses.update(code, title, credits, instructor);
        save();
        return saved;
    }

    /** Deletes a course, unless grades still reference it. */
    public void deleteCourse(String code) {
        requireCanManageCourses();
        if (grades.hasGradesForCourse(code)) {
            throw new IllegalStateException(
                    "This course has recorded grades. Delete those grades first.");
        }
        courses.delete(code);
        save();
    }

    // ------------------------------------------------------------------
    // Grades
    // ------------------------------------------------------------------

    public Grade recordGrade(String studentId, String courseCode, double score, String semester) {
        requireCanChangeGrades();
        Grade saved = grades.record(studentId, courseCode, score, semester);
        save();
        return saved;
    }

    public List<Grade> getGradesForStudent(String studentId) {
        return grades.gradesForStudent(studentId);
    }

    public List<Grade> getGradesForCourse(String courseCode) {
        return grades.gradesForCourse(courseCode);
    }

    public List<Grade> getAllGrades() {
        return grades.getAllGrades();
    }

    public boolean deleteGrade(String studentId, String courseCode) {
        requireCanChangeGrades();
        boolean removed = grades.delete(studentId, courseCode);
        if (removed) {
            save();
        }
        return removed;
    }

    public int getGradeCount() {
        return grades.getAllGrades().size();
    }

    public double getStudentAverage(String studentId) {
        return grades.averageForStudent(studentId);
    }

    public double getStudentGpa(String studentId) {
        return grades.gradePointAverageForStudent(studentId);
    }

    public double getCourseAverage(String courseCode) {
        return grades.averageForCourse(courseCode);
    }

    /** Credit-weighted average of every recorded grade. */
    public double getOverallAverage() {
        double total = 0;
        double weight = 0;
        for (Grade g : grades.getAllGrades()) {
            int credits = creditsOf(g.getCourseCode());
            total += g.getScore() * credits;
            weight += credits;
        }
        return weight == 0 ? 0 : total / weight;
    }

    /** Credit-weighted GPA of every recorded grade. */
    public double getOverallGpa() {
        double total = 0;
        double weight = 0;
        for (Grade g : grades.getAllGrades()) {
            int credits = creditsOf(g.getCourseCode());
            total += g.getGradePoint() * credits;
            weight += credits;
        }
        return weight == 0 ? 0 : total / weight;
    }

    /** Student with the highest average, or null when no grades exist. */
    public Student getTopStudent() {
        Student best = null;
        double bestAverage = -1;
        for (Student s : students.getAll()) {
            if (grades.gradesForStudent(s.getId()).isEmpty()) {
                continue;
            }
            double average = grades.averageForStudent(s.getId());
            if (average > bestAverage) {
                bestAverage = average;
                best = s;
            }
        }
        return best;
    }

    // ------------------------------------------------------------------
    // Demo / reset actions (settings screen)
    // ------------------------------------------------------------------

    /** Replaces everything with a small set of demo records. */
    public void replaceWithSampleData() {
        requireCanResetData();
        students.clear();
        courses.clear();
        grades.clear();

        students.register(new Student("S001", "Abebe Kebede", "abebe@example.com",
                "0911111111", "Software Engineering", 2));
        students.register(new Student("S002", "Hana Tesfaye", "hana@example.com",
                "0922222222", "Computer Science", 3));
        students.register(new Student("S003", "Dawit Alemu", "dawit@example.com",
                "0933333333", "Information Systems", 1));

        courses.register(new Course("SE201", "Object-Oriented Programming", 4, "Dr. Tadesse"));
        courses.register(new Course("CS101", "Introduction to Programming", 3, "Ms. Girma"));
        courses.register(new Course("MATH201", "Discrete Mathematics", 3, "Mr. Bekele"));

        grades.record("S001", "SE201", 92, "2026-Fall");
        grades.record("S001", "CS101", 85, "2026-Fall");
        grades.record("S002", "SE201", 78, "2026-Fall");
        grades.record("S002", "MATH201", 88, "2026-Fall");
        grades.record("S003", "CS101", 65, "2026-Fall");

        save();
    }

    /** Removes every student, course and grade. */
    public void clearAllData() {
        requireCanResetData();
        students.clear();
        courses.clear();
        grades.clear();
        save();
    }

    private int creditsOf(String courseCode) {
        return courses.findByCode(courseCode).map(Course::getCredits).orElse(1);
    }

    // ------------------------------------------------------------------
    // Authorization (defense in depth: the UI also hides these actions)
    // ------------------------------------------------------------------

    private void requireCanManageStudents() {
        if (!auth.canManageStudents()) {
            throw new SecurityException(
                    "Only administrators and registrars can manage student records.");
        }
    }

    private void requireCanManageCourses() {
        if (!auth.canManageCourses()) {
            throw new SecurityException(
                    "Only administrators and registrars can manage courses.");
        }
    }

    private void requireCanChangeGrades() {
        if (!auth.canRecordGrades()) {
            throw new SecurityException(
                    "Only administrators and instructors can change grades.");
        }
    }

    private void requireCanResetData() {
        if (!auth.canResetData()) {
            throw new SecurityException("Only administrators can change system data.");
        }
    }

    // ------------------------------------------------------------------
    // Persistence
    // ------------------------------------------------------------------

    private void save() {
        JSONArray studentArray = new JSONArray();
        for (Student s : students.getAll()) {
            JSONObject object = new JSONObject();
            try {
                object.put("id", s.getId());
                object.put("name", s.getName());
                object.put("email", s.getEmail());
                object.put("phone", s.getPhone());
                object.put("department", s.getDepartment());
                object.put("year", s.getYearOfStudy());
                object.put("active", s.isActive());
            } catch (JSONException e) {
                throw new IllegalStateException("Could not save student " + s.getId(), e);
            }
            studentArray.put(object);
        }

        JSONArray courseArray = new JSONArray();
        for (Course c : courses.getAll()) {
            JSONObject object = new JSONObject();
            try {
                object.put("code", c.getCode());
                object.put("title", c.getTitle());
                object.put("credits", c.getCredits());
                object.put("instructor", c.getInstructor());
            } catch (JSONException e) {
                throw new IllegalStateException("Could not save course " + c.getCode(), e);
            }
            courseArray.put(object);
        }

        JSONArray gradeArray = new JSONArray();
        for (Grade g : grades.getAllGrades()) {
            JSONObject object = new JSONObject();
            try {
                object.put("studentId", g.getStudentId());
                object.put("courseCode", g.getCourseCode());
                object.put("score", g.getScore());
                object.put("semester", g.getSemester());
            } catch (JSONException e) {
                throw new IllegalStateException("Could not save a grade", e);
            }
            gradeArray.put(object);
        }

        preferences.edit()
                .putString(KEY_STUDENTS, studentArray.toString())
                .putString(KEY_COURSES, courseArray.toString())
                .putString(KEY_GRADES, gradeArray.toString())
                .apply();
    }

    private void load() {
        try {
            String studentsJson = preferences.getString(KEY_STUDENTS, null);
            if (studentsJson != null) {
                JSONArray array = new JSONArray(studentsJson);
                for (int i = 0; i < array.length(); i++) {
                    JSONObject o = array.getJSONObject(i);
                    students.register(new Student(
                            o.getString("id"),
                            o.getString("name"),
                            o.optString("email", ""),
                            o.optString("phone", ""),
                            o.getString("department"),
                            o.optInt("year", 1)));
                }
            }

            String coursesJson = preferences.getString(KEY_COURSES, null);
            if (coursesJson != null) {
                JSONArray array = new JSONArray(coursesJson);
                for (int i = 0; i < array.length(); i++) {
                    JSONObject o = array.getJSONObject(i);
                    courses.register(new Course(
                            o.getString("code"),
                            o.getString("title"),
                            o.optInt("credits", 3),
                            o.optString("instructor", "")));
                }
            }

            String gradesJson = preferences.getString(KEY_GRADES, null);
            if (gradesJson != null) {
                JSONArray array = new JSONArray(gradesJson);
                for (int i = 0; i < array.length(); i++) {
                    JSONObject o = array.getJSONObject(i);
                    grades.record(
                            o.getString("studentId"),
                            o.getString("courseCode"),
                            o.getDouble("score"),
                            o.optString("semester", "N/A"));
                }
            }
        } catch (JSONException | RuntimeException e) {
            // Unreadable saved data: keep whatever loaded successfully and move on.
            e.printStackTrace();
        }
    }
}
