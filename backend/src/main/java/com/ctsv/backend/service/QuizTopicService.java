package com.ctsv.backend.service;

import com.ctsv.backend.dto.request.TopicRequest;
import com.ctsv.backend.entity.QuizTopic;
import com.ctsv.backend.repository.QuizTopicRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class QuizTopicService {
    private final QuizTopicRepository topicRepo;

    public QuizTopic createTopic(TopicRequest request) {
        QuizTopic topic = new QuizTopic();
        topic.setTopicName(request.getTopicName());
        return topicRepo.save(topic);
    }

    public List<QuizTopic> getAllTopics() {
        return topicRepo.findAll();
    }

    public QuizTopic updateTopic(Long id, String newName) {
        QuizTopic topic = topicRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Chuyên đề không tồn tại"));
        topic.setTopicName(newName);
        return topicRepo.save(topic);
    }

    public void deleteTopic(Long id) {
        topicRepo.deleteById(id);
    }

    public Page<QuizTopic> getTopics(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return topicRepo.findAll(pageable);
    }
}
