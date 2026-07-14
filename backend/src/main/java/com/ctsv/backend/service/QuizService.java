package com.ctsv.backend.service;


import com.ctsv.backend.dto.request.QuizRequest;
import com.ctsv.backend.entity.*;
import com.ctsv.backend.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class QuizService {
    private final QuizRepository quizRepo;
    private final QuizQuestionMappingRepository mappingRepo;
    private final QuizQuestionRepository questionRepo;
    private final SchoolClassRepository classRepository;
    private final QuizAssignmentRepository assignmentRepository;
    @Transactional
    public Quiz createQuiz(QuizRequest request) {
        // 1. Lưu thông tin đề thi cơ bản
        Quiz quiz = new Quiz();
        quiz.setTitle(request.getTitle());
        quiz.setDescription(request.getDescription());
        quiz.setDuration(request.getDuration());
        quiz.setMinScore(request.getMinScore());
        quiz.setMaxAttempts(request.getMaxAttempts() != null ? request.getMaxAttempts() : 1);
        Quiz savedQuiz = quizRepo.save(quiz);

        // 2. Lưu liên kết câu hỏi (Mapping)
        for (Long qId : request.getQuestionIds()) {
            QuizQuestion question = questionRepo.findById(qId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy câu hỏi"));
            QuizQuestionMapping mapping = new QuizQuestionMapping();
            mapping.setQuiz(savedQuiz);
            mapping.setQuestion(question);
            mappingRepo.save(mapping);
        }

        // 3. MỚI: Lưu thông tin lịch thi (Assignment)
        // Lưu ý: Nếu Admin chọn nhiều lớp (List<Long> classIds),
        // bạn cần vòng lặp để tạo bản ghi cho từng lớp
        for (Long classId : request.getClassIds()) {
            QuizAssignment assignment = new QuizAssignment();
            assignment.setQuiz(savedQuiz);

            // MỚI: Truy vấn và gán Object khóa ngoại
           SchoolClass clazz = classRepository.findById(classId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy lớp học"));
            assignment.setStudentClass(clazz);

            assignment.setTargetGroup(request.getTargetGroup());
            assignment.setSchoolYear(request.getSchoolYear());
            assignment.setStartTime(request.getStartTime());
            assignment.setEndTime(request.getEndTime());

            assignmentRepository.save(assignment);
        }

        return savedQuiz;
    }

    @Transactional
    public Quiz updateQuiz(Long quizId, QuizRequest request) {
        // 1. Cập nhật thông tin Quiz
        Quiz quiz = quizRepo.findById(quizId).orElseThrow();
        quiz.setTitle(request.getTitle());
        // ... set các trường khác
        quizRepo.save(quiz);

        // 2. Xóa các mapping cũ và lưu mapping mới (cách đơn giản nhất)
        mappingRepo.deleteByQuizId(quizId);

        for (Long qId : request.getQuestionIds()) {
            QuizQuestion question = questionRepo.findById(qId).orElseThrow();
            QuizQuestionMapping mapping = new QuizQuestionMapping();
            mapping.setQuiz(quiz);
            mapping.setQuestion(question);
            mappingRepo.save(mapping);
        }
        return quiz;
    }
    @Transactional
    public void deleteQuiz(Long id) {
        // Kiểm tra xem đề thi có tồn tại không trước khi xóa
        if (!quizRepo.existsById(id)) {
            throw new RuntimeException("Không tìm thấy đề thi với ID: " + id);
        }
        quizRepo.deleteById(id); // Cascade sẽ tự động xóa các liên kết trong bảng mapping
    }
    @Transactional
    public Quiz createQuizWithQuestions(Quiz quiz, List<Long> questionIds) {
        Quiz savedQuiz = quizRepo.save(quiz);
        for (Long qId : questionIds) {
            QuizQuestion question = questionRepo.findById(qId)
                    .orElseThrow(() -> new RuntimeException("Câu hỏi không tồn tại: " + qId));

            QuizQuestionMapping mapping = new QuizQuestionMapping();
            mapping.setQuiz(savedQuiz);
            mapping.setQuestion(question);
            mappingRepo.save(mapping);
        }
        return savedQuiz;
    }
}
