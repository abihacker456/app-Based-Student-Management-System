# Student Management System (Group 2)

A menu-driven Java console application built with object-oriented design.

## Features

- Register and manage student information
- Search students by ID, name, email or department
- Update and delete student records (a student's grades are deleted with them)
- Manage course information (add, list, search, update, delete)
- Record and display student grades
- Calculate averages:
  - credit-weighted average percentage per student
  - GPA on a 4.0 scale
  - average percentage per course
- Print a student transcript

## OOP concepts used

| Concept | Where it appears |
| --- | --- |
| Abstraction | `Person` (abstract) and the `SmsException` base exception |
| Inheritance | `Student extends Person`; `DuplicateRecordException` / `RecordNotFoundException` extend `SmsException` |
| Encapsulation | Private fields with validating getters/setters in `Person`, `Student`, `Course`, and `Grade` |
| Polymorphism | `Student` overrides `getRole()` and `toString()` from `Person` |
| Composition | `GradeManager` owns grades and depends on `CourseManager` (constructor injection) |
| Collections | `LinkedHashMap` for ordered storage, `List` and `Optional` for results |
| Custom exceptions | `SmsException`, `DuplicateRecordException`, `RecordNotFoundException` |

## Project structure

```
student-management-system/
└── src/
    └── sms/
        ├── Main.java
        ├── exception/
        │   ├── DuplicateRecordException.java
        │   ├── RecordNotFoundException.java
        │   └── SmsException.java
        ├── model/
        │   ├── Course.java
        │   ├── Grade.java
        │   ├── Person.java
        │   └── Student.java
        ├── service/
        │   ├── CourseManager.java
        │   ├── GradeManager.java
        │   └── StudentManager.java
        └── ui/
            └── ConsoleApp.java
```

## Build and run

Requires a JDK (8 or newer).

Windows (PowerShell or CMD):

```
javac -d bin -sourcepath src src\sms\Main.java
java -cp bin sms.Main
```

Linux / macOS:

```
javac -d bin -sourcepath src src/sms/Main.java
java -cp bin sms.Main
```

## Demo mode

Start with sample students, courses, and grades already loaded:

```
java -cp bin sms.Main --demo
```

Demo records:

- Students: `S001` Abebe Kebede, `S002` Hana Tesfaye, `S003` Dawit Alemu
- Courses: `SE201`, `CS101`, `MATH201`

You can then, for example, choose `3` (Grades and reports) → `5` (Print transcript) and enter `S001`.

## Notes

- IDs and course codes are case-insensitive: `s001` and `S001` refer to the same student.
- Scores must be between 0 and 100; invalid input is rejected with a clear message.
- A course cannot be deleted while grades reference it.
- Data is kept in memory for the duration of the program; a file or database
  layer could be added later without changing the service classes.
