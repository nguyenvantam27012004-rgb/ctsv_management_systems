package com.ctsv.backend.repository;

import com.ctsv.backend.entity.QuizQuestion;
import com.ctsv.backend.entity.QuizTopic;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface QuizQuestionRepository extends JpaRepository<QuizQuestion, Long> {
    Page<QuizQuestion> findByTopicId(Long topicId, Pageable pageable);
    Page<QuizQuestion> findByQuestionTextContainingIgnoreCase(String keyword, Pageable pageable);
}
