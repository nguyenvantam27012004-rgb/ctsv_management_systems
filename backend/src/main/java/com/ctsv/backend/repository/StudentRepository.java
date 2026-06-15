package com.ctsv.backend.repository;

import com.ctsv.backend.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByUserUsername(String username);
    Optional<Student> findByStudentCode(String studentCode);
    @Query("SELECT s FROM Student s JOIN s.user u WHERE u.deletedAt IS NULL")
    List<Student> findAllActiveStudents();
}
