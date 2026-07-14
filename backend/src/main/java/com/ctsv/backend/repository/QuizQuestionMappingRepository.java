package com.ctsv.backend.repository;

import com.ctsv.backend.entity.QuizQuestion;
import com.ctsv.backend.entity.QuizQuestionMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuizQuestionMappingRepository extends JpaRepository<QuizQuestionMapping, Long> {
    void deleteByQuizId(Long quizId);

    // Tìm danh sách liên kết câu hỏi của một đề
    List<QuizQuestionMapping> findByQuizId(Long quizId);
}
