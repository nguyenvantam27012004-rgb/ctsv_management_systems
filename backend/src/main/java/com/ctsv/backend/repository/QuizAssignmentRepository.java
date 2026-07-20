package com.ctsv.backend.repository;

import com.ctsv.backend.entity.QuizAssignment;
import com.ctsv.backend.entity.QuizQuestionMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuizAssignmentRepository extends JpaRepository<QuizAssignment, Long> {
    Optional<QuizAssignment> findByQuizIdAndStudentClassId(Long quizId, Long classId);
    List<QuizAssignment> findByQuizId(Long quizId);
    List<QuizAssignment> findByStudentClassId(Long classId);
}