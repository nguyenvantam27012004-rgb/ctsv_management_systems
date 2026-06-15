package com.ctsv.backend.repository;

import com.ctsv.backend.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByUserUsername(String username);
    boolean existsByStudentCode(String studentCode);
}
