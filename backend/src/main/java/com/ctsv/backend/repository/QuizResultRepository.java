package com.ctsv.backend.repository;

import com.ctsv.backend.entity.QuizResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuizResultRepository extends JpaRepository<QuizResult, Long> {
    long countByStudentIdAndQuizId(Long studentId, Long quizId);
    List<QuizResult> findByStudentId(Long studentId);
    boolean existsByQuizId(Long quizId);
}
