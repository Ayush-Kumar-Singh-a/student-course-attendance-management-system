package com.sca.attendance.controller;

import com.sca.attendance.model.Role;
import com.sca.attendance.model.Student;
import com.sca.attendance.model.User;
import com.sca.attendance.repository.StudentRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.sca.attendance.repository.UserRepository;

import java.util.List;

@RestController
@RequestMapping("/api/students")
@CrossOrigin(origins = "http://localhost:8080", allowCredentials = "true")
public class StudentController {
    private final StudentRepository students;
    private final UserRepository users;

    public StudentController(StudentRepository students, UserRepository users) {
        this.students = students;
        this.users = users;
    }

    @GetMapping
    public List<Student> all(@RequestParam(required=false) String search) {
        return search == null || search.isBlank()
                ? students.findAll()
                : students.findByNameContainingIgnoreCaseOrRollNoContainingIgnoreCase(search, search);
    }

    @GetMapping("/{id}")
    public Student get(@PathVariable Long id) {
        return students.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
    }

    @PostMapping
    public Student create(@Valid @RequestBody Student student) {
        if (students.findByRollNo(student.getRollNo()).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Roll number already exists");

        User user = new User(
                student.getRollNo().toLowerCase(),
                "student123",
                Role.STUDENT
        );

        user = users.save(user);

        student.setUser(user);
        user.setStudent(student);

        return students.save(student);
    }

    @PutMapping("/{id}")
    public Student update(@PathVariable Long id, @Valid @RequestBody Student data) {
        Student s = get(id);
        s.setRollNo(data.getRollNo()); s.setName(data.getName());
        s.setEmail(data.getEmail()); s.setPhone(data.getPhone());
        s.setDepartment(data.getDepartment()); s.setSemester(data.getSemester());
        return students.save(s);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) { students.deleteById(id); }
}
