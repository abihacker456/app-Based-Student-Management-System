# Student Management System

**A fully local Android app for managing students, courses, grades and user accounts.**

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Language-Java-007396?logo=openjdk&logoColor=white)
![Min SDK](https://img.shields.io/badge/minSdk-24-2E7D32)
![License](https://img.shields.io/badge/License-MIT-blue)

A Group 2 class project built with Java and an object-oriented architecture.
Everything runs on the device: no server, account or internet connection is
needed.

## Screenshots

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/login.png" width="230" /><br /><sub>Login</sub></td>
    <td align="center"><img src="docs/screenshots/dashboard-admin.png" width="230" /><br /><sub>Administrator dashboard</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/students.png" width="230" /><br /><sub>Student directory</sub></td>
    <td align="center"><img src="docs/screenshots/student-profile.png" width="230" /><br /><sub>Profile and transcript</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/grades.png" width="230" /><br /><sub>Grades and averages</sub></td>
    <td align="center"><img src="docs/screenshots/record-grade.png" width="230" /><br /><sub>Recording a grade</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/settings.png" width="230" /><br /><sub>Settings and account</sub></td>
    <td align="center"><img src="docs/screenshots/manage-users.png" width="230" /><br /><sub>Role management</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/dashboard-student.png" width="230" /><br /><sub>Student dashboard</sub></td>
    <td align="center"><img src="docs/screenshots/dark-mode.png" width="230" /><br /><sub>Dark theme</sub></td>
  </tr>
</table>

## Features

- **Local login** with four stakeholder roles and role-based access
- **Admin user management** - create accounts, assign roles, link student
  accounts to student records, reset passwords and delete accounts, with
  safeguards for the last administrator and the signed-in account
- **Dashboard** with live statistics: overall average, GPA, student/course
  counts, top performer and quick actions
- **Students** - register, search, inspect, edit and delete; deleting a student
  also removes their grades
- **Courses** - add, search, edit and delete; a course with grades cannot be
  deleted
- **Grades** - record a score per student and course, view the grade list,
  credit-weighted average, GPA and per-course average
- **Persistence** - all records survive restarts via `SharedPreferences` (JSON)
- **Theming** - light, dark or follow-system

## Roles and permissions

| Capability | Administrator | Registrar | Instructor | Student |
| --- | :---: | :---: | :---: | :---: |
| Manage students | Yes | Yes | View | Own record only |
| Manage courses | Yes | Yes | View | View |
| Record grades | Yes | No | Yes | No |
| Delete grades | Yes | No | Yes | No |
| Manage users | Yes | No | No | No |
| Reset / load demo data | Yes | No | No | No |

Permissions live in the `Role` enum, so access rules are defined in one place.
Each stakeholder only gets their own job: administrators run accounts and
system data, registrars maintain student and course records, instructors enter
grades, and students read their own transcript.

## Demo accounts

| Role | Username | Password |
| --- | --- | --- |
| Administrator | `admin` | `admin123` |
| Registrar | `registrar` | `registrar123` |
| Instructor | `instructor` | `instructor123` |
| Student | `student` | `student123` |

The student account is linked to student record `S001`. These are demo
credentials for a class presentation - change them before any real use.
Passwords are stored as salted SHA-256 hashes, never as plain text.

## Architecture

The app follows a simple layered design:

```
ui  ──────────────►  data (SmsRepository)  ──────►  service (managers)
 │                        │                              │
 └── activities,          └── SharedPreferences           └── StudentManager
     fragments,               JSON persistence                CourseManager
     adapters, dialogs                                    AuthManager
                                                          GradeManager
                                                              │
                                              model ◄─────────┘
                                        Person, Student, Course,
                                        Grade, User, Role
```

- **model** - immutable or validated data classes
- **service** - business rules (duplicates, averages, permissions, auth)
- **data** - a single repository that composes the managers and serializes
  changes to disk
- **ui** - activities, fragments, RecyclerView adapters and dialogs

### OOP concepts demonstrated

| Concept | Where it appears |
| --- | --- |
| Abstraction | `Person` (abstract) and the `SmsException` base exception |
| Inheritance | `Student extends Person`; `DuplicateRecordException` / `RecordNotFoundException` extend `SmsException` |
| Encapsulation | Private fields with validating getters and setters in `Person`, `Student`, `Course`, `Grade` and `User` |
| Polymorphism | `Student` overrides `getRole()` and `toString()` from `Person`; `Role` supplies per-role permissions |
| Composition | `GradeManager` owns grades and depends on `CourseManager`; `SmsRepository` composes the managers; `AuthManager` owns accounts |
| Custom exceptions | `SmsException`, `DuplicateRecordException`, `RecordNotFoundException` |
| Collections | `LinkedHashMap`, `List`, `Map`, `Optional` |

## Project structure

```
student-management-system/
├── app/
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/studentmanagement/
│       │   ├── SmsApp.java               theme setup
│       │   ├── data/SmsRepository.java   managers + local persistence
│       │   ├── exception/               custom exception hierarchy
│       │   ├── model/                   Person, Student, Course, Grade, User, Role
│       │   ├── service/                 StudentManager, CourseManager,
│       │   │                            GradeManager, AuthManager
│       │   └── ui/                      activities, fragments, adapters, dialogs
│       └── res/
│           ├── anim/                    bottom-sheet animation
│           ├── drawable/                icons and card backgrounds
│           ├── layout/                  screens, dialogs, list items
│           ├── values/                  colors, strings, theme
│           └── values-night/            dark-theme colors
├── console/                             original command-line version
├── docs/screenshots/                    README screenshots
├── gradle/wrapper/                      Gradle 8.13 wrapper
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew / gradlew.bat
├── CONTRIBUTING.md
├── LICENSE
└── README.md
```

## Getting started

### Prerequisites

- Android Studio with Android SDK **36**
- **JDK 17-23** for Gradle (Gradle 8.13 does not support Java 24+)

### Android Studio

1. Open the `student-management-system` folder.
2. Set **Settings -> Build, Execution, Deployment -> Build Tools -> Gradle ->
   Gradle JDK** to a JDK 17-23 if it is not already.
3. Let Gradle sync, then press **Run** on an emulator or device.

### Command line

```bash
# Windows
gradlew.bat assembleDebug

# macOS / Linux
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.
Requires `JAVA_HOME` to point at a JDK 17-23 and the Android SDK to be
installed (`ANDROID_HOME` or `local.properties`).

## Data and privacy

- No `INTERNET` permission and no backend: everything is stored locally.
- Records live in `SharedPreferences` as JSON.
- Account passwords are hashed with a salt before being stored.

## Console version

The original terminal application is preserved in `console/`:

```bash
cd console
javac -d bin -sourcepath src src\sms\Main.java
java -cp bin sms.Main --demo
```

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) for the branch, style and review
workflow.

## License

Released under the [MIT License](LICENSE).
