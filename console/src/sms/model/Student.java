package sms.model;

/** A student: a Person with academic details. */
public class Student extends Person {
    private String department;
    private int yearOfStudy;
    private boolean active;

    public Student(String id, String name, String email, String phone,
                   String department, int yearOfStudy) {
        super(id, name, email, phone);
        setDepartment(department);
        setYearOfStudy(yearOfStudy);
        this.active = true;
    }

    @Override
    public String getRole() {
        return "Student";
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = requireText(department, "Department");
    }

    public int getYearOfStudy() {
        return yearOfStudy;
    }

    public void setYearOfStudy(int yearOfStudy) {
        if (yearOfStudy < 1 || yearOfStudy > 6) {
            throw new IllegalArgumentException("Year of study must be between 1 and 6.");
        }
        this.yearOfStudy = yearOfStudy;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return String.format("[%s] %-6s %-22s %-24s %-13s %-22s year %d%s",
                getRole(), getId(), getName(), getEmail(), getPhone(),
                department, yearOfStudy, active ? "" : " (inactive)");
    }
}
