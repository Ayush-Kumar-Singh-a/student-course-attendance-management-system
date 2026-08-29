# Student Course & Attendance Management System

## Technology Stack

| Layer | Technology |
|---|---|
| Frontend | HTML5, CSS3, JavaScript |
| UI | Bootstrap |
| Backend | Spring Boot |
| REST API | Spring Web / REST |
| ORM | Hibernate / JPA |
| Persistence | Spring Data JPA |
| Database | MySQL |
| Build Tool | Maven |
| Testing | Postman |
| IDE | Eclipse / IntelliJ / VS Code |
| Server | Embedded Tomcat |

## Features

### Administrator / Faculty
- Login
- Add, edit and delete students
- Search students
- Add and delete courses / subjects
- Enroll students in courses
- Unenroll students through REST API
- Mark student attendance
- View attendance records through REST APIs
- Basic attendance percentage

### Student
- Login
- View profile
- View enrolled courses
- View overall attendance percentage
- View course-wise attendance percentage
- View attendance history

## Requirements
- Java 17 or higher
- Maven
- MySQL 8+
- IntelliJ IDEA / Eclipse / VS Code

## MySQL Configuration

Open:

`src/main/resources/application.properties`

Default configuration:

- Database: `student_attendance`
- Username: `root`
- Password: `root`

Change the username/password to match your MySQL installation.

The database is created automatically because `createDatabaseIfNotExist=true` is enabled.

## Run the project

Open a terminal in the project folder and run:

```bash
mvn spring-boot:run
```

Then open:

`http://localhost:8080`

Spring Boot uses Embedded Tomcat, so no separate Tomcat installation is required.

## Demo Accounts

### Faculty
Username: `admin`

Password: `admin123`

### Student
Username: `student1`

Password: `student123`

## Postman API examples

### Login
POST `/api/auth/login`

```json
{
  "username": "admin",
  "password": "admin123"
}
```

### Add Student
POST `/api/students`

```json
{
  "rollNo": "STU002",
  "name": "Rahul Kumar",
  "email": "rahul@example.com",
  "phone": "9999999999",
  "department": "Computer Science",
  "semester": 6
}
```

### Add Course
POST `/api/courses`

```json
{
  "code": "CS504",
  "name": "Operating Systems",
  "facultyName": "Faculty Admin"
}
```

### Enroll Student
POST `/api/courses/1/enroll/1`

### Mark Attendance
POST `/api/attendance`

```json
{
  "studentId": 1,
  "courseId": 1,
  "date": "2026-08-29",
  "present": true
}
```

### Student Attendance
GET `/api/attendance/student/1`

### Student Percentage
GET `/api/attendance/student/1/summary`

### Course Percentage
GET `/api/attendance/student/1/course/1/percentage`

## Note

This is an academic project implementation. Authentication is intentionally simple for demonstration. A production application should use Spring Security, password hashing, authorization, CSRF protection, DTOs, and database migrations.
