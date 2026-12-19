package sms.ui;

import sms.exception.SmsException;
import sms.model.Course;
import sms.model.Grade;
import sms.model.Student;
import sms.service.CourseManager;
import sms.service.GradeManager;
import sms.service.StudentManager;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Scanner;

/** Text menu that lets a user drive the system from the terminal. */
public class ConsoleApp {
    private final Scanner scanner = new Scanner(System.in);
    private final StudentManager students = new StudentManager();
    private final CourseManager courses = new CourseManager();
    private final GradeManager grades = new GradeManager(courses);

    public void run() {
        System.out.println("========================================");
        System.out.println("   Student Management System (Group 2)");
        System.out.println("========================================");
        boolean running = true;
        try {
            while (running) {
                showMainMenu();
                switch (readInt("Choose an option: ")) {
                    case 1:
                        studentMenu();
                        break;
                    case 2:
                        courseMenu();
                        break;
                    case 3:
                        gradeMenu();
                        break;
                    case 0:
                        running = false;
                        System.out.println("Goodbye!");
                        break;
                    default:
                        System.out.println("Unknown option, please try again.");
                }
            }
        } catch (NoMoreInputException e) {
            System.out.println();
            System.out.println("Input closed. Goodbye!");
        }
    }

    /** Loads a few records so the app can be demonstrated quickly. */
    public void loadDemoData() {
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
    }

    private void showMainMenu() {
        System.out.println();
        System.out.println("--- Main menu ---");
        System.out.println("1. Student management");
        System.out.println("2. Course management");
        System.out.println("3. Grades and reports");
        System.out.println("0. Exit");
    }

    // ------------------------------------------------------------------
    // Students
    // ------------------------------------------------------------------

    private void studentMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- Student management ---");
            System.out.println("1. Register student");
            System.out.println("2. List all students");
            System.out.println("3. Search students");
            System.out.println("4. Update student");
            System.out.println("5. Delete student");
            System.out.println("0. Back");
            try {
                switch (readInt("Choose an option: ")) {
                    case 1:
                        registerStudent();
                        break;
                    case 2:
                        printStudents(students.getAll());
                        break;
                    case 3:
                        searchStudents();
                        break;
                    case 4:
                        updateStudent();
                        break;
                    case 5:
                        deleteStudent();
                        break;
                    case 0:
                        back = true;
                        break;
                    default:
                        System.out.println("Unknown option, please try again.");
                }
            } catch (SmsException | IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void registerStudent() {
        String id = readRequired("Student ID: ");
        String name = readRequired("Full name: ");
        String email = readLine("Email (optional): ");
        String phone = readLine("Phone (optional): ");
        String department = readRequired("Department: ");
        int year = readInt("Year of study (1-6): ");

        Student student = new Student(id, name, email, phone, department, year);
        students.register(student);
        System.out.println("Registered: " + student);
    }

    private void searchStudents() {
        String keyword = readRequired("Search by ID, name, email or department: ");
        printStudents(students.search(keyword));
    }

    private void printStudents(List<Student> list) {
        if (list.isEmpty()) {
            System.out.println("No students found.");
            return;
        }
        System.out.println("Students (" + list.size() + "):");
        for (Student s : list) {
            System.out.println("  " + s);
        }
    }

    private void updateStudent() {
        String id = readRequired("Student ID to update: ");
        Student s = students.getById(id);
        System.out.println("Current: " + s);
        System.out.println("Leave a field empty to keep the current value.");

        String name = readLine("Name [" + s.getName() + "]: ");
        String email = readLine("Email [" + s.getEmail() + "]: ");
        String phone = readLine("Phone [" + s.getPhone() + "]: ");
        String department = readLine("Department [" + s.getDepartment() + "]: ");
        String yearText = readLine("Year of study [" + s.getYearOfStudy() + "]: ");
        Integer year = yearText.isEmpty() ? null : parseInteger(yearText);
        String activeText = readLine("Active? (y/n) [" + (s.isActive() ? "y" : "n") + "]: ");
        Boolean active = activeText.isEmpty()
                ? null
                : activeText.toLowerCase(Locale.ROOT).startsWith("y");

        students.update(id,
                name.isEmpty() ? null : name,
                email.isEmpty() ? null : email,
                phone.isEmpty() ? null : phone,
                department.isEmpty() ? null : department,
                year,
                active);
        System.out.println("Updated: " + s);
    }

    private void deleteStudent() {
        String id = readRequired("Student ID to delete: ");
        Student s = students.getById(id);
        String confirm = readLine("Delete " + s.getName() + " (" + s.getId() + ")? (y/n): ");
        if (!confirm.toLowerCase(Locale.ROOT).startsWith("y")) {
            System.out.println("Deletion cancelled.");
            return;
        }
        students.delete(s.getId());
        int removedGrades = grades.deleteByStudent(s.getId());
        System.out.println("Deleted student " + s.getId()
                + (removedGrades > 0 ? " and " + removedGrades + " grade(s)." : "."));
    }

    // ------------------------------------------------------------------
    // Courses
    // ------------------------------------------------------------------

    private void courseMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- Course management ---");
            System.out.println("1. Add course");
            System.out.println("2. List all courses");
            System.out.println("3. Search courses");
            System.out.println("4. Update course");
            System.out.println("5. Delete course");
            System.out.println("0. Back");
            try {
                switch (readInt("Choose an option: ")) {
                    case 1:
                        addCourse();
                        break;
                    case 2:
                        printCourses(courses.getAll());
                        break;
                    case 3:
                        searchCourses();
                        break;
                    case 4:
                        updateCourse();
                        break;
                    case 5:
                        deleteCourse();
                        break;
                    case 0:
                        back = true;
                        break;
                    default:
                        System.out.println("Unknown option, please try again.");
                }
            } catch (SmsException | IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void addCourse() {
        String code = readRequired("Course code: ");
        String title = readRequired("Course title: ");
        int credits = readInt("Credits (1-10): ");
        String instructor = readLine("Instructor (optional): ");

        Course course = new Course(code, title, credits, instructor);
        courses.register(course);
        System.out.println("Added: " + course);
    }

    private void searchCourses() {
        String keyword = readRequired("Search by code, title or instructor: ");
        printCourses(courses.search(keyword));
    }

    private void printCourses(List<Course> list) {
        if (list.isEmpty()) {
            System.out.println("No courses found.");
            return;
        }
        System.out.println("Courses (" + list.size() + "):");
        for (Course c : list) {
            System.out.println("  " + c);
        }
    }

    private void updateCourse() {
        String code = readRequired("Course code to update: ");
        Course c = courses.getByCode(code);
        System.out.println("Current: " + c);
        System.out.println("Leave a field empty to keep the current value.");

        String title = readLine("Title [" + c.getTitle() + "]: ");
        String creditsText = readLine("Credits [" + c.getCredits() + "]: ");
        Integer credits = creditsText.isEmpty() ? null : parseInteger(creditsText);
        String instructor = readLine("Instructor [" + c.getInstructor() + "]: ");

        courses.update(code,
                title.isEmpty() ? null : title,
                credits,
                instructor.isEmpty() ? null : instructor);
        System.out.println("Updated: " + c);
    }

    private void deleteCourse() {
        String code = readRequired("Course code to delete: ");
        Course c = courses.getByCode(code);
        if (grades.hasGradesForCourse(c.getCode())) {
            System.out.println("Cannot delete: grades are recorded for this course. "
                    + "Delete those grades first.");
            return;
        }
        String confirm = readLine("Delete " + c.getTitle() + " (" + c.getCode() + ")? (y/n): ");
        if (!confirm.toLowerCase(Locale.ROOT).startsWith("y")) {
            System.out.println("Deletion cancelled.");
            return;
        }
        courses.delete(c.getCode());
        System.out.println("Deleted course " + c.getCode() + ".");
    }

    // ------------------------------------------------------------------
    // Grades and reports
    // ------------------------------------------------------------------

    private void gradeMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- Grades and reports ---");
            System.out.println("1. Record / update a grade");
            System.out.println("2. Show a student's grades");
            System.out.println("3. Show a student's average");
            System.out.println("4. Show a course average");
            System.out.println("5. Print transcript");
            System.out.println("0. Back");
            try {
                switch (readInt("Choose an option: ")) {
                    case 1:
                        recordGrade();
                        break;
                    case 2:
                        showStudentGrades();
                        break;
                    case 3:
                        showStudentAverage();
                        break;
                    case 4:
                        showCourseAverage();
                        break;
                    case 5:
                        printTranscript();
                        break;
                    case 0:
                        back = true;
                        break;
                    default:
                        System.out.println("Unknown option, please try again.");
                }
            } catch (SmsException | IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void recordGrade() {
        Student student = students.getById(readRequired("Student ID: "));
        Course course = courses.getByCode(readRequired("Course code: "));
        double score = readDouble("Score (0-100): ");
        String semester = readLine("Semester (optional, e.g. 2026-Fall): ");

        Grade grade = grades.record(student.getId(), course.getCode(), score, semester);
        System.out.printf("Recorded %s for %s in %s: %.2f (%s)%n",
                grade.getLetterGrade(), student.getName(), course.getCode(),
                grade.getScore(), grade.getSemester());
    }

    private void showStudentGrades() {
        Student s = students.getById(readRequired("Student ID: "));
        List<Grade> list = grades.gradesForStudent(s.getId());
        if (list.isEmpty()) {
            System.out.println(s.getName() + " has no grades yet.");
            return;
        }
        System.out.println("Grades for " + s.getName() + " (" + s.getId() + "):");
        for (Grade g : list) {
            Optional<Course> course = courses.findByCode(g.getCourseCode());
            String title = course.map(Course::getTitle).orElse("(unknown course)");
            System.out.printf("  %-8s %-28s %6.2f  %s  %s%n",
                    g.getCourseCode(), title, g.getScore(), g.getLetterGrade(), g.getSemester());
        }
    }

    private void showStudentAverage() {
        Student s = students.getById(readRequired("Student ID: "));
        if (grades.gradesForStudent(s.getId()).isEmpty()) {
            System.out.println(s.getName() + " has no grades yet.");
            return;
        }
        double average = grades.averageForStudent(s.getId());
        double gpa = grades.gradePointAverageForStudent(s.getId());
        System.out.printf("%s's credit-weighted average: %.2f (%s), GPA: %.2f%n",
                s.getName(), average, Grade.letterGrade(average), gpa);
    }

    private void showCourseAverage() {
        Course c = courses.getByCode(readRequired("Course code: "));
        List<Grade> list = grades.gradesForCourse(c.getCode());
        if (list.isEmpty()) {
            System.out.println("No grades recorded for " + c.getCode() + ".");
            return;
        }
        double average = grades.averageForCourse(c.getCode());
        System.out.printf("%s - %s: %d grade(s), average %.2f (%s)%n",
                c.getCode(), c.getTitle(), list.size(), average, Grade.letterGrade(average));
    }

    private void printTranscript() {
        Student s = students.getById(readRequired("Student ID: "));
        List<Grade> list = grades.gradesForStudent(s.getId());

        System.out.println();
        System.out.println("==============================================================");
        System.out.println(" TRANSCRIPT");
        System.out.println(" " + s.getName() + " (" + s.getId() + ") - " + s.getDepartment()
                + ", year " + s.getYearOfStudy());
        System.out.println("==============================================================");
        if (list.isEmpty()) {
            System.out.println(" No grades recorded.");
            System.out.println("==============================================================");
            return;
        }
        for (Grade g : list) {
            Optional<Course> course = courses.findByCode(g.getCourseCode());
            String title = course.map(Course::getTitle).orElse("(unknown course)");
            int credits = course.map(Course::getCredits).orElse(0);
            System.out.printf(" %-8s %-26s %2d cr  %6.2f  %s%n",
                    g.getCourseCode(), title, credits, g.getScore(), g.getLetterGrade());
        }
        double average = grades.averageForStudent(s.getId());
        System.out.println("--------------------------------------------------------------");
        System.out.printf(" Weighted average: %.2f (%s)   GPA: %.2f%n",
                average, Grade.letterGrade(average),
                grades.gradePointAverageForStudent(s.getId()));
        System.out.println("==============================================================");
    }

    // ------------------------------------------------------------------
    // Input helpers
    // ------------------------------------------------------------------

    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            throw new NoMoreInputException();
        }
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            String text = readLine(prompt);
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            String text = readLine(prompt);
            try {
                return Double.parseDouble(text);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }

    private String readRequired(String prompt) {
        while (true) {
            String text = readLine(prompt);
            if (!text.isEmpty()) {
                return text;
            }
            System.out.println("This field is required.");
        }
    }

    private static int parseInteger(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + text + "' is not a whole number.");
        }
    }

    /** Thrown when standard input is exhausted (for example Ctrl+Z), so the app can exit cleanly. */
    private static class NoMoreInputException extends RuntimeException {
    }
}
