package com.sca.attendance.controller;

import com.sca.attendance.model.Course;
import com.sca.attendance.model.Student;
import com.sca.attendance.repository.CourseRepository;
import com.sca.attendance.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
@CrossOrigin(origins = "http://localhost:8080", allowCredentials = "true")
public class CourseController {
    private final CourseRepository courses;
    private final StudentRepository students;

    public CourseController(CourseRepository courses, StudentRepository students) {
        this.courses = courses; this.students = students;
    }

    @GetMapping
    public List<Course> all() { return courses.findAll(); }

    @GetMapping("/{id}")
    public Course get(@PathVariable Long id) {
        return courses.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));
    }

    @PostMapping
    public Course create(@RequestBody Course course) {
        if (courses.findByCode(course.getCode()).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Course code already exists");
        return courses.save(course);
    }

    @PutMapping("/{id}")
    public Course update(@PathVariable Long id, @RequestBody Course data) {
        Course c = get(id);
        c.setCode(data.getCode()); c.setName(data.getName());
        c.setFacultyName(data.getFacultyName());
        return courses.save(c);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) { courses.deleteById(id); }

    @PostMapping("/{courseId}/enroll/{studentId}")
    public Student enroll(@PathVariable Long courseId, @PathVariable Long studentId) {
        Course c = get(courseId);
        Student s = students.findById(studentId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));

        if (!s.getCourses().contains(c)) {
            s.getCourses().add(c);
            students.save(s);
        }
        return s;
    }

    @DeleteMapping("/{courseId}/enroll/{studentId}")
    public Student unenroll(@PathVariable Long courseId, @PathVariable Long studentId) {
        Course c = get(courseId);
        Student s = students.findById(studentId).orElseThrow();
        s.getCourses().removeIf(x -> x.getId().equals(c.getId()));
        return students.save(s);
    }
}
