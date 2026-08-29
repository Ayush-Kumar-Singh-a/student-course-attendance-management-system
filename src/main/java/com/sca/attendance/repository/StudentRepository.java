package com.sca.attendance.repository;

import com.sca.attendance.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByRollNo(String rollNo);
    List<Student> findByNameContainingIgnoreCaseOrRollNoContainingIgnoreCase(String name, String rollNo);
}
