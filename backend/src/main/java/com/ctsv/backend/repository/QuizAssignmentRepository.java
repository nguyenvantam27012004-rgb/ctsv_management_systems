package com.ctsv.backend.repository;

import com.ctsv.backend.entity.QuizAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface QuizAssignmentRepository extends JpaRepository<QuizAssignment, Long> {
    void deleteByQuizId(Long quizId);
}
