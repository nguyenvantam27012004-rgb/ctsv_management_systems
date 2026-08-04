package com.ctsv.backend.service;

import com.ctsv.backend.dto.request.QuizSubmissionRequest;
import com.ctsv.backend.dto.response.*;
import com.ctsv.backend.entity.*;
import com.ctsv.backend.repository.*;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuizResultService {
    private final QuizResultRepository quizResultRepository;
    private final StudentRepository studentRepository;
    private final QuizAssignmentRepository quizAssignmentRepository;
    private final StudentGroupHistoryRepository studentGroupHistoryRepository;
    private final QuizQuestionMappingRepository questionMappingRepository;

    @Transactional
    public QuizResult startQuiz(String studentCode, Long quizId) {
        Student student = studentRepository.findByUserUsername(studentCode)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sinh viên với mã: " + studentCode));

        Long studentId = student.getId();

        QuizAssignment assignment = quizAssignmentRepository.findByQuizIdAndStudentClassId(quizId, student.getClassId().getId())
                .orElseThrow(() -> new IllegalStateException("Tài khoản của bạn không thuộc ca thi này!"));

        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(assignment.getStartTime()) || now.isAfter(assignment.getEndTime())) {
            throw new IllegalStateException("Chưa đến giờ thi hoặc đã quá thời gian quy định!");
        }

        if (!checkEligibility(student, assignment)) {
            throw new IllegalStateException("Tài khoản của bạn không đáp ứng điều kiện ca thi!");
        }

        long attempts = quizResultRepository.countByStudentIdAndQuizId(studentId, quizId);
        if (attempts >= assignment.getQuiz().getMaxAttempts()) {
            throw new IllegalStateException("Bạn đã hết số lần làm bài!");
        }

        QuizResult result = new QuizResult();
        result.setStudentId(studentId);
        result.setQuizId(quizId);
        result.setAttemptNumber((int) attempts + 1);
        result.setStartedAt(now);

        result.setTotalQuestions(0);
        result.setCorrectAnswers(0);
        result.setScore(0f);
        return quizResultRepository.save(result);
    }

    private boolean checkEligibility(Student student, QuizAssignment assignment) {
        if (assignment.getAllowOthersInGroup() == null || !assignment.getAllowOthersInGroup()) {
            return true;
        }
        int currentYear = LocalDate.now().getYear();
        StudentGroupHistory history = studentGroupHistoryRepository
                .findByStudentIdAndSchoolYear(student.getId(), currentYear)
                .orElse(null);

        if (history != null && history.getGroup() != null) {
            return history.getGroup().equals(assignment.getTargetGroup())
                    && StudentGroupHistory.AcademicStatus.STUDYING.equals(history.getAcademicStatus());
        }
        return false;
    }


    @Transactional(readOnly = true)
    public ExamRoomDetailResponse getQuizQuestionsForExamRoom(Long resultId) {
        QuizResult result = quizResultRepository.findById(resultId)
                .orElseThrow(() -> new IllegalArgumentException("Phiên làm bài không tồn tại!"));

        if (result.getSubmittedAt() != null) {
            throw new IllegalStateException("Bài thi này đã được nộp!");
        }

        // Tối ưu hóa: Tìm trực tiếp bằng câu query thay vì findAll().stream() gây chậm DB
        // Trường hợp không có custom method, có thể dùng findById hoặc viết hàm findFirstByQuizId trong Repo.
        QuizAssignment assignment = quizAssignmentRepository.findAll().stream()
                .filter(a -> a.getQuiz().getId().equals(result.getQuizId()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Không tìm thấy cấu hình ca thi phù hợp!"));

        Quiz quiz = assignment.getQuiz();

        LocalDateTime now = LocalDateTime.now();
        long secondsElapsed = Duration.between(result.getStartedAt(), now).getSeconds();
        long totalDurationSeconds = quiz.getDuration() * 60L;
        long timeLeftSeconds = totalDurationSeconds - secondsElapsed;

        if (timeLeftSeconds <= 0) {
            throw new IllegalStateException("Đã hết thời gian làm bài thi quy định!");
        }

        List<QuizQuestionMapping> mappings = questionMappingRepository.findByQuizId(result.getQuizId());

        List<ExamQuestionResponse> questionResponses = mappings.stream().map(mapping -> {
            QuizQuestion q = mapping.getQuestion();
            ExamQuestionResponse qResp = new ExamQuestionResponse();
            qResp.setId(q.getId());
            qResp.setQuestionText(q.getQuestionText());

            List<ExamOptionResponse> optionResponses = List.of(
                    new ExamOptionResponse("A", q.getOptionA()),
                    new ExamOptionResponse("B", q.getOptionB()),
                    new ExamOptionResponse("C", q.getOptionC()),
                    new ExamOptionResponse("D", q.getOptionD())
            );

            qResp.setOptions(optionResponses);
            return qResp;
        }).collect(Collectors.toList());

        ExamRoomDetailResponse response = new ExamRoomDetailResponse();
        response.setTitle(quiz.getTitle());
        response.setDuration(quiz.getDuration());
        response.setTimeLeftSeconds(timeLeftSeconds);
        response.setQuestions(questionResponses);

        return response;
    }

    @Transactional
    public QuizResult submitQuiz(QuizSubmissionRequest request) {
        QuizResult result = quizResultRepository.findById(request.getResultId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phiên làm bài!"));

        if (result.getSubmittedAt() != null) {
            throw new IllegalStateException("Bài thi này đã được nộp trước đó!");
        }

        List<QuizQuestionMapping> mappings = questionMappingRepository.findByQuizId(result.getQuizId());
        int totalQuestions = mappings.size();
        int correctAnswers = 0;

        if (totalQuestions > 0) {
            for (QuizQuestionMapping mapping : mappings) {
                QuizQuestion q = mapping.getQuestion();

                String studentChoice = request.getStudentAnswers().get(q.getId());

                // So sánh chuẩn xác chữ cái hoa/thường và loại bỏ khoảng trắng thừa
                if (studentChoice != null && studentChoice.trim().equalsIgnoreCase(q.getCorrectKey().trim())) {
                    correctAnswers++;
                }
            }
        }

        float score = (totalQuestions > 0) ? ((float) correctAnswers / totalQuestions * 10) : 0f;

        result.setTotalQuestions(totalQuestions);
        result.setCorrectAnswers(correctAnswers);
        result.setScore(score);
        result.setSubmittedAt(LocalDateTime.now());

        return quizResultRepository.save(result);
    }

    @Transactional(readOnly = true)
    public List<QuizResponse> getAvailableQuizzesForStudent() {
        List<QuizAssignment> assignments = quizAssignmentRepository.findAll();

        return assignments.stream()
                .filter(a -> a.getQuiz() != null && a.getQuiz().getDeletedAt() == null)
                .collect(Collectors.toMap(
                        a -> a.getQuiz().getId(),            // Key: quizId
                        a -> a,                               // Value: QuizAssignment đại diện
                        (existing, replacement) -> existing   // Nếu trùng Quiz ID thì giữ bản ghi đầu tiên
                ))
                .values()
                .stream()
                // 3. Map dữ liệu sang QuizResponse cho Frontend
                .map(a -> {
                    Quiz quiz = a.getQuiz();
                    QuizResponse resp = new QuizResponse();

                    resp.setId(quiz.getId());
                    resp.setTitle(quiz.getTitle());
                    resp.setDuration(quiz.getDuration());
                    resp.setMaxAttempts(quiz.getMaxAttempts());
                    resp.setMinScore(quiz.getMinScore());
                    resp.setDescription(quiz.getDescription());

                    resp.setStartTime(a.getStartTime());
                    resp.setEndTime(a.getEndTime());
                    resp.setTargetGroup(a.getTargetGroup());

                    return resp;
                })
                .collect(Collectors.toList());
    }

}