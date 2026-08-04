package com.ctsv.backend.repository;

import com.ctsv.backend.entity.StudentGroupHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StudentGroupHistoryRepository extends JpaRepository<StudentGroupHistory, Long> {
    Optional<StudentGroupHistory> findByStudentIdAndSchoolYear(Long studentId, Integer schoolYear);
}