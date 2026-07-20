package com.ctsv.backend.service;

import com.ctsv.backend.dto.request.QuestionRequest;
import com.ctsv.backend.dto.response.QuestionResponse;
import com.ctsv.backend.entity.QuizQuestion;
import com.ctsv.backend.entity.QuizTopic;
import com.ctsv.backend.repository.QuizQuestionRepository;
import com.ctsv.backend.repository.QuizTopicRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class QuizQuestionService {
    private final QuizQuestionRepository quizQuestionRepository;
     private final QuizTopicRepository topicRepo;
    private QuestionResponse mapToResponse(QuizQuestion q) {
        QuestionResponse response = new QuestionResponse();
        response.setId(q.getId());
        response.setTopicId(q.getTopic().getId());
        response.setTopicName(q.getTopic().getTopicName());

        response.setQuestionText(q.getQuestionText());
        response.setOptionA(q.getOptionA());
        response.setOptionB(q.getOptionB());
        response.setOptionC(q.getOptionC());
        response.setOptionD(q.getOptionD());
        response.setCorrectKey(q.getCorrectKey());
        return response;
    }
    @Transactional
    public Page<QuestionResponse> getQuestions(Long topicId,  Pageable pageable) {
        Page<QuizQuestion> questions = quizQuestionRepository.findByTopicId(topicId, pageable);
        return questions.map(this::mapToResponse);
    }
    @Transactional
    public Page<QuestionResponse> searchQuestions(String keyword, Pageable pageable) {
        Page<QuizQuestion> questions = quizQuestionRepository.findByQuestionTextContainingIgnoreCase(keyword.trim(), pageable);
        return questions.map(this::mapToResponse);
    }
    @Transactional
    public QuizQuestion addQuestion(QuestionRequest request) {
        QuizTopic topic = topicRepo.findById(request.getTopicId())
                .orElseThrow(() -> new RuntimeException("Topic không tồn tại"));

        QuizQuestion question = new QuizQuestion();
        question.setTopic(topic);
        question.setQuestionText(request.getQuestionText());
        question.setOptionA(request.getOptionA());
        question.setOptionB(request.getOptionB());
        question.setOptionC(request.getOptionC());
        question.setOptionD(request.getOptionD());
        question.setCorrectKey(request.getCorrectKey());
        return quizQuestionRepository.save(question);
    }
    @Transactional
    public QuizQuestion updateQuestion(Long id, QuestionRequest request) {
        QuizQuestion q = quizQuestionRepository.findById(id).orElseThrow(() -> new RuntimeException("Không tìm thấy"));
        if (request.getTopicId() != null && !q.getTopic().getId().equals(request.getTopicId())) {
            QuizTopic newTopic = topicRepo.findById(request.getTopicId())
                    .orElseThrow(() -> new RuntimeException("Topic mới không tồn tại"));
            q.setTopic(newTopic);
        }
        q.setQuestionText(request.getQuestionText());
        q.setOptionA(request.getOptionA());
        q.setOptionB(request.getOptionB());
        q.setOptionC(request.getOptionC());
        q.setOptionD(request.getOptionD());
        q.setCorrectKey(request.getCorrectKey());
        return quizQuestionRepository.save(q) ;
    }
   @Transactional
    public void deleteQuestion(Long id) {
        quizQuestionRepository.deleteById(id);
    }
    @Transactional
    public QuizQuestion getQuestionById(Long id) {
        return quizQuestionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy câu hỏi với ID: " + id));
    }
}
