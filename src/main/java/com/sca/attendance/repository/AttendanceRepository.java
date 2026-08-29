package com.sca.attendance.repository;

import com.sca.attendance.model.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    List<Attendance> findByStudentIdOrderByDateDesc(Long studentId);
    List<Attendance> findByCourseIdOrderByDateDesc(Long courseId);
    Optional<Attendance> findByStudentIdAndCourseIdAndDate(Long studentId, Long courseId, LocalDate date);
    long countByStudentId(Long studentId);
    long countByStudentIdAndPresentTrue(Long studentId);
    long countByStudentIdAndCourseId(Long studentId, Long courseId);
    long countByStudentIdAndCourseIdAndPresentTrue(Long studentId, Long courseId);
}
