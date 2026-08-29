package com.sca.attendance.config;

import com.sca.attendance.model.*;
import com.sca.attendance.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedData(UserRepository users, StudentRepository students,
                               CourseRepository courses, AttendanceRepository attendance) {
        return args -> {
            if (users.count() > 0) return;

            // Faculty account
            users.save(new User("admin", "admin123", Role.FACULTY));

            // Courses
            Course ai = course(
                    courses,
                    "BTIT 511-18",
                    "Artificial Intelligence",
                    "Faculty Admin"
            );

            Course rs = course(
                    courses,
                    "BTEC 905A-18",
                    "Routing and Switching",
                    "Faculty Admin"
            );

            Course dwm = course(
                    courses,
                    "BTIT 706-18",
                    "Data Warehouse and Mining",
                    "Faculty Admin"
            );

            Course spm = course(
                    courses,
                    "BTIT 702-18",
                    "Software Project Management",
                    "Faculty Admin"
            );

            Course stqa = course(
                    courses,
                    "BTIT 701-18",
                    "Software Testing and Quality Assurance",
                    "Faculty Admin"
            );

            // Student login account
            User studentUser = users.save(
                    new User("2337392", "student123", Role.STUDENT)
            );

            // Student details
            Student s = new Student();
            s.setRollNo("2337392");
            s.setName("Ayush Kumar Singh");
            s.setEmail("ayushsingh20224@gmail.com");
            s.setPhone("9508234114");
            s.setDepartment("Information Technology");
            s.setSemester(7);
            s.setUser(studentUser);

            // Enroll student in all 5 subjects
            s.getCourses().add(ai);
            s.getCourses().add(rs);
            s.getCourses().add(dwm);
            s.getCourses().add(spm);
            s.getCourses().add(stqa);

            students.save(s);

            studentUser.setStudent(s);
            users.save(studentUser);

            // Sample attendance
//            addAttendance(attendance, s, ai,
//                    LocalDate.now().minusDays(5), true);
//
//            addAttendance(attendance, s, ai,
//                    LocalDate.now().minusDays(4), true);
//
//            addAttendance(attendance, s, ai,
//                    LocalDate.now().minusDays(3), false);
//
//            addAttendance(attendance, s, rs,
//                    LocalDate.now().minusDays(2), true);
//
//            addAttendance(attendance, s, rs,
//                    LocalDate.now().minusDays(1), true);
        };
    }

    private Course course(CourseRepository repo, String code,
                          String name, String faculty) {
        Course c = new Course();
        c.setCode(code);
        c.setName(name);
        c.setFacultyName(faculty);
        return repo.save(c);
    }

    private void addAttendance(AttendanceRepository repo, Student s,
                               Course c, LocalDate date, boolean present) {
        Attendance a = new Attendance();
        a.setStudent(s);
        a.setCourse(c);
        a.setDate(date);
        a.setPresent(present);
        repo.save(a);
    }
}