package com.ctsv.backend.repository;

import com.ctsv.backend.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByUserUsername(String username);
    Optional<Student> findByStudentCode(String studentCode);
    @Query("SELECT s FROM Student s JOIN s.user u WHERE u.deletedAt IS NULL")
    Page<Student> findAllActiveStudents(Pageable pages);

    @Query("SELECT s  FROM Student s JOIN s.user i Where "+
            "LOWER(s.studentCode) Like lower (concat('%', :keyword, '%')) OR "+
            "lower(u.fullName) like lower(concat('%', :keyword, '%'))"
    )
    List<Student> searchStudents(@Param("keyword") String keyword);
}
