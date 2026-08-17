package com.ctsv.backend.service;


import com.ctsv.backend.dto.request.QuizRequest;
import com.ctsv.backend.dto.response.QuizResponse;
import com.ctsv.backend.entity.*;
import com.ctsv.backend.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuizService {
    private final QuizRepository quizRepo;
    private final QuizQuestionMappingRepository mappingRepo;
    private final QuizQuestionRepository questionRepo;
    private final SchoolClassRepository classRepository;
    private final QuizAssignmentRepository assignmentRepository;
    private final QuizResultRepository quizResultRepository;
    @Transactional
    public Quiz createQuiz(QuizRequest request) {
        LocalDateTime now = LocalDateTime.now();
        if (request.getStartTime().isBefore(now.minusMinutes(1))) {
            throw new IllegalArgumentException("Thời gian bắt đầu không hợp lệ");
        }
        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new IllegalArgumentException("Thời gian kết thúc phải diễn ra sau thời gian bắt đầu!");
        }
        Quiz quiz = new Quiz();
        quiz.setTitle(request.getTitle());
        quiz.setDuration(request.getDuration());
        quiz.setMinScore(request.getMinScore());
        quiz.setMaxAttempts(request.getMaxAttempts() != null ? request.getMaxAttempts() : 1);
        Quiz savedQuiz = quizRepo.save(quiz);


        if (request.getQuestionIds() != null) {
            for (Long qId : request.getQuestionIds()) {
                QuizQuestion question = questionRepo.findById(qId).orElseThrow();
                QuizQuestionMapping mapping = new QuizQuestionMapping();
                mapping.setQuiz(savedQuiz);
                mapping.setQuestion(question);
                mappingRepo.save(mapping);
            }
        }

        if (request.getClassIds() != null) {
            for (Long classId : request.getClassIds()) {
                QuizAssignment assignment = new QuizAssignment();
                assignment.setQuiz(savedQuiz);
                SchoolClass clazz = classRepository.findById(classId).orElseThrow();
                assignment.setStudentClass(clazz);
                assignment.setAllowOthersInGroup(request.getAllowOthersInGroup());
                assignment.setTargetGroup(request.getTargetGroup());
                assignment.setSchoolYear(request.getSchoolYear());
                assignment.setStartTime(request.getStartTime());
                assignment.setEndTime(request.getEndTime());
                assignmentRepository.save(assignment);
            }
        }

        return savedQuiz;
    }

    @Transactional
    public Quiz updateQuiz(Long quizId, QuizRequest request) {
        Quiz quiz = quizRepo.findByIdAndDeletedAtIsNull(quizId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đề thi hoặc bài thi đã bị xóa"));
        long totalAttempts = quizResultRepository.countByQuizId(quizId);
        if (totalAttempts > 0) {
            throw new IllegalStateException("Đề thi này đã có sinh viên làm bài, không được phép thay đổi bộ câu hỏi!");
        }
        quiz.setTitle(request.getTitle());
        quiz.setDescription(request.getDescription());
        quiz.setDuration(request.getDuration());
        quiz.setMinScore(request.getMinScore());
        quiz.setMaxAttempts(request.getMaxAttempts() != null ? request.getMaxAttempts() : 1);
        mappingRepo.deleteByQuizId(quizId);
        if (request.getQuestionIds() != null && !request.getQuestionIds().isEmpty()) {
            List<QuizQuestion> questions = questionRepo.findAllById(request.getQuestionIds());

            List<QuizQuestionMapping> mappings = questions.stream().map(q -> {
                QuizQuestionMapping m = new QuizQuestionMapping();
                m.setQuiz(quiz);
                m.setQuestion(q);
                return m;
            }).toList();

            mappingRepo.saveAll(mappings);
        }

        List<QuizAssignment> existingAssignments = assignmentRepository.findByQuizId(quizId);

        if (existingAssignments != null && !existingAssignments.isEmpty()) {
            existingAssignments.forEach(assignment -> {
                assignment.setStartTime(request.getStartTime());
                assignment.setEndTime(request.getEndTime());
                assignment.setAllowOthersInGroup(request.getAllowOthersInGroup());
                assignment.setTargetGroup(request.getTargetGroup());
            });
            assignmentRepository.saveAll(existingAssignments);
        }

        return quiz;
    }
    @Transactional
    public Page<QuizResponse> getAllQuizzes(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());

        return quizRepo.findByDeletedAtIsNull(pageable).map(quiz -> {
            QuizResponse resp = new QuizResponse();
            resp.setId(quiz.getId());
            resp.setTitle(quiz.getTitle());
            resp.setDuration(quiz.getDuration());
            resp.setMaxAttempts(quiz.getMaxAttempts());
            resp.setMinScore(quiz.getMinScore());
            resp.setDescription(quiz.getDescription());
            List<QuizAssignment> assignments = assignmentRepository.findByQuizId(quiz.getId());
            if (assignments != null && !assignments.isEmpty()) {
                QuizAssignment firstAssig = assignments.get(0);
                resp.setTargetGroup(firstAssig.getTargetGroup());
                resp.setAllowOthersInGroup(firstAssig.getAllowOthersInGroup());
                resp.setStartTime(firstAssig.getStartTime());
                resp.setEndTime(firstAssig.getEndTime());
                resp.setSchoolYear(firstAssig.getSchoolYear());
                List<Long> classIds = assignments.stream()
                        .map(a -> a.getStudentClass().getId())
                        .collect(Collectors.toList());
                resp.setClassIds(classIds);
            }

            List<QuizQuestionMapping> mappings = mappingRepo.findByQuizId(quiz.getId());
            if (mappings != null && !mappings.isEmpty()) {
                List<Long> questionIds = mappings.stream()
                        .map(m -> m.getQuestion().getId())
                        .collect(Collectors.toList());
                resp.setQuestionIds(questionIds);
            }

            return resp;
        });
    }
    @Transactional
    public void deleteQuiz(Long id) {
        Quiz quiz = quizRepo.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đề thi với ID: " + id));

        quiz.setDeletedAt(LocalDateTime.now());
        quizRepo.save(quiz);
    }

}
