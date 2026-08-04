package com.ctsv.backend.controller;

import com.ctsv.backend.dto.request.QuizSubmissionRequest;
import com.ctsv.backend.dto.response.QuizResponse;
import com.ctsv.backend.dto.response.StudentScoreResponse;
import com.ctsv.backend.entity.QuizResult;
import com.ctsv.backend.service.QuizResultService;
import com.ctsv.backend.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/student/quizzes")
@RequiredArgsConstructor
public class StudentQuizController {

    private final QuizResultService quizResultService;
    private final StudentService studentService;
    @GetMapping
    public ResponseEntity<?> getAvailableQuizzes(Principal principal) {
        String studentCode = principal.getName();
        List<QuizResponse> quizzes = quizResultService.getAvailableQuizzesForStudent(studentCode);
        return ResponseEntity.ok(quizzes);
    }
    @GetMapping("/scores")
    public ResponseEntity<List<StudentScoreResponse>> getMyScores() {
        List<StudentScoreResponse> scores = studentService.getMyQuizScores();
        return ResponseEntity.ok(scores);
    }
    @PostMapping("/{quizId}/start")
    public ResponseEntity<?> startQuiz(@PathVariable Long quizId, Principal principal) {
        String studentCode = principal.getName();
        return ResponseEntity.ok(quizResultService.startQuiz(studentCode, quizId));
    }
    @GetMapping("/attempts/{resultId}/questions")
    public ResponseEntity<?> getExamQuestions(@PathVariable Long resultId) {
        try {
            return ResponseEntity.ok(quizResultService.getQuizQuestionsForExamRoom(resultId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    @PostMapping("/submit")
    public ResponseEntity<?> submitQuiz(@RequestBody QuizSubmissionRequest request) {
        try {
            QuizResult quizResult = quizResultService.submitQuiz(request);
            return ResponseEntity.ok(quizResult);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Lỗi hệ thống khi chấm bài!");
        }
    }
}