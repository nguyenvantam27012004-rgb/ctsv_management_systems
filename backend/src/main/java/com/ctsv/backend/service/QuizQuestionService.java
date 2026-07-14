package com.ctsv.backend.service;

import com.ctsv.backend.dto.request.QuestionRequest;
import com.ctsv.backend.entity.QuizQuestion;
import com.ctsv.backend.entity.QuizTopic;
import com.ctsv.backend.repository.QuizQuestionRepository;
import com.ctsv.backend.repository.QuizTopicRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class QuizQuestionService {
    private final QuizQuestionRepository quizQuestionRepository;
     private final QuizTopicRepository topicRepo;

    public Page<QuizQuestion> getQuestions(Long topicId, Pageable pageable) {
        return quizQuestionRepository.findByTopicId(topicId, pageable);
    }

    public QuestionResponse addQuestion(QuestionRequest request) {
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

        QuizQuestion savedQuestion = quizQuestionRepository.save(question);
        return new QuestionResponse(savedQuestion);
    }

    public QuizQuestion updateQuestion(Long id, QuizQuestion details) {
        QuizQuestion q = repo.findById(id).orElseThrow(() -> new RuntimeException("Không tìm thấy"));
        q.setQuestionText(details.getQuestionText());
        q.setOptionA(details.getOptionA());
        q.setOptionB(details.getOptionB());
        q.setOptionC(details.getOptionC());
        q.setOptionD(details.getOptionD());
        q.setCorrectKey(details.getCorrectKey());
        return repo.save(q);
    }

    public void deleteQuestion(Long id) {
        repo.deleteById(id);
    }
    public QuizQuestion getQuestionById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy câu hỏi với ID: " + id));
    }
}
