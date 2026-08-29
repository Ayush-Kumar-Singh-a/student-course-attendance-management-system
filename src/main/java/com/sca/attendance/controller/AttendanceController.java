package com.sca.attendance.controller;

import com.sca.attendance.dto.AttendanceRequest;
import com.sca.attendance.model.Attendance;
import com.sca.attendance.model.Student;
import com.sca.attendance.repository.AttendanceRepository;
import com.sca.attendance.repository.StudentRepository;
import com.sca.attendance.service.AttendanceService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/attendance")
@CrossOrigin(origins = "http://localhost:8080", allowCredentials = "true")
public class AttendanceController {
    private final AttendanceService service;
    private final AttendanceRepository attendance;
    private final StudentRepository students;

    public AttendanceController(AttendanceService service, AttendanceRepository attendance,
                                StudentRepository students) {
        this.service = service; this.attendance = attendance; this.students = students;
    }

    @PostMapping
    public Attendance mark(@RequestBody AttendanceRequest request) {
        return service.mark(request);
    }

    @GetMapping("/student/{id}")
    public List<Attendance> studentHistory(@PathVariable Long id) {
        return attendance.findByStudentIdOrderByDateDesc(id);
    }

    @GetMapping("/course/{id}")
    public List<Attendance> courseHistory(@PathVariable Long id) {
        return attendance.findByCourseIdOrderByDateDesc(id);
    }

    @GetMapping("/student/{id}/summary")
    public Map<String,Object> summary(@PathVariable Long id) {
        Student s = students.findById(id).orElseThrow();
        return Map.of("student", s, "percentage",
                Math.round(service.overallPercentage(id) * 100.0) / 100.0);
    }

    @GetMapping("/student/{studentId}/course/{courseId}/percentage")
    public Map<String,Double> coursePercentage(@PathVariable Long studentId,
                                                @PathVariable Long courseId) {
        return Map.of("percentage",
                Math.round(service.coursePercentage(studentId, courseId) * 100.0) / 100.0);
    }
}
