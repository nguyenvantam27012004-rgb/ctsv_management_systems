package com.ctsv.backend.repository;

import com.ctsv.backend.entity.QuizTopic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface QuizTopicRepository extends JpaRepository<QuizTopic, Long> {
}
