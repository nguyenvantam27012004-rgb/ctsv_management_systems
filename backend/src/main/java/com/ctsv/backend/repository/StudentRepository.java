package com.ctsv.backend.repository;

import com.ctsv.backend.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface StudentRepository extends JpaRepository<Student, Long>, JpaSpecificationExecutor<Student> {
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
    @Query("SELECT COUNT(s) > 0 FROM Student s WHERE s.classId.id = :classId")
    boolean existsByClassId(@Param("classId") Long classId);
    Optional<Student> findByUser_Id(Long userId);
    Optional<Student> findByQrToken(String qrToken);
    List<Student> findByStudentCodeContainingOrUser_FullNameContaining(String code, String name);

    Page<Student> findAll(Specification<Student> spec, Pageable pageable);
}
