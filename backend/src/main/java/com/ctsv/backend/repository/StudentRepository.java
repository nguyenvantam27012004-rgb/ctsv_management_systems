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
    Optional<Student> findById(Long id);
    @Query("SELECT s FROM Student s JOIN s.user u WHERE u.deletedAt IS NULL")
    Page<Student> findAllActiveStudents(Pageable pages);

    @Query("SELECT s FROM Student s JOIN s.user u " +
            "WHERE (LOWER(s.studentCode) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
            "AND u.deletedAt IS NULL")
    List<Student> searchStudents(@Param("keyword") String keyword);
    List<Student> findAllByAcademicStatus(Student.AcademicStatus academicStatus);
    @Query("SELECT COUNT(s) > 0 FROM Student s WHERE s.classId.id = :classId")
    boolean existsByClassId(@Param("classId") Long classId);
    Optional<Student> findByUser_Id(Long userId);
}
