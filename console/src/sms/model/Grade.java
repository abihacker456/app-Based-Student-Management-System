package sms.model;

/** One score obtained by a student in a course. */
public class Grade {
    private final String studentId;
    private final String courseCode;
    private double score;
    private String semester;

    public Grade(String studentId, String courseCode, double score, String semester) {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be empty.");
        }
        if (courseCode == null || courseCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Course code cannot be empty.");
        }
        this.studentId = studentId.trim().toUpperCase();
        this.courseCode = courseCode.trim().toUpperCase();
        setScore(score);
        setSemester(semester);
    }

    public String getStudentId() {
        return studentId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        if (Double.isNaN(score) || score < 0 || score > 100) {
            throw new IllegalArgumentException("Score must be between 0 and 100.");
        }
        this.score = score;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester == null || semester.trim().isEmpty() ? "N/A" : semester.trim();
    }

    public String getLetterGrade() {
        return letterGrade(score);
    }

    /** Grade point on a 4.0 scale. */
    public double getGradePoint() {
        if (score >= 90) {
            return 4.0;
        }
        if (score >= 80) {
            return 3.0;
        }
        if (score >= 70) {
            return 2.0;
        }
        if (score >= 60) {
            return 1.0;
        }
        return 0.0;
    }

    public static String letterGrade(double score) {
        if (score >= 90) {
            return "A";
        }
        if (score >= 80) {
            return "B";
        }
        if (score >= 70) {
            return "C";
        }
        if (score >= 60) {
            return "D";
        }
        return "F";
    }

    @Override
    public String toString() {
        return String.format("%-8s %6.2f (%s)  %s", courseCode, score, getLetterGrade(), semester);
    }
}
