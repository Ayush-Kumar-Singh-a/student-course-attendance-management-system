package com.sca.attendance.service;

import com.sca.attendance.dto.AttendanceRequest;
import com.sca.attendance.model.Attendance;
import com.sca.attendance.model.Course;
import com.sca.attendance.model.Student;
import com.sca.attendance.repository.AttendanceRepository;
import com.sca.attendance.repository.CourseRepository;
import com.sca.attendance.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class AttendanceService {
    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    public AttendanceService(AttendanceRepository attendanceRepository,
                             StudentRepository studentRepository,
                             CourseRepository courseRepository) {
        this.attendanceRepository = attendanceRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    public Attendance mark(AttendanceRequest request) {
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new IllegalArgumentException("Student not found"));
        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new IllegalArgumentException("Course not found"));

        if (student.getCourses().stream().noneMatch(c -> c.getId().equals(course.getId()))) {
            throw new IllegalArgumentException("Student is not enrolled in this course");
        }

        LocalDate date = request.getDate() == null ? LocalDate.now() : request.getDate();

        Attendance attendance = attendanceRepository
                .findByStudentIdAndCourseIdAndDate(student.getId(), course.getId(), date)
                .orElseGet(Attendance::new);

        attendance.setStudent(student);
        attendance.setCourse(course);
        attendance.setDate(date);
        attendance.setPresent(request.isPresent());
        return attendanceRepository.save(attendance);
    }

    public double overallPercentage(Long studentId) {
        long total = attendanceRepository.countByStudentId(studentId);
        return total == 0 ? 0 : attendanceRepository.countByStudentIdAndPresentTrue(studentId) * 100.0 / total;
    }

    public double coursePercentage(Long studentId, Long courseId) {
        long total = attendanceRepository.countByStudentIdAndCourseId(studentId, courseId);
        return total == 0 ? 0 : attendanceRepository.countByStudentIdAndCourseIdAndPresentTrue(studentId, courseId) * 100.0 / total;
    }
}
