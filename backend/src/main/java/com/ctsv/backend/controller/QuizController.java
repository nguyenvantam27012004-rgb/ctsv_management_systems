package com.ctsv.backend.controller;

import com.ctsv.backend.dto.request.QuizRequest;
import com.ctsv.backend.dto.response.QuizResponse;
import com.ctsv.backend.entity.Quiz;
import com.ctsv.backend.service.QuizService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/quizzes")
@RequiredArgsConstructor
public class QuizController {
     private final QuizService quizService;

    @PostMapping("/create")
    public ResponseEntity<?> create(@RequestBody QuizRequest request) {
        return ResponseEntity.ok(quizService.createQuiz(request));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody QuizRequest request) {
        return ResponseEntity.ok(quizService.updateQuiz(id, request));
    }
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteQuiz(@PathVariable Long id) {
        quizService.deleteQuiz(id);
        return ResponseEntity.ok("Đã xóa đề thi thành công và các liên kết liên quan.");
    }
    @GetMapping
    public ResponseEntity<Page<QuizResponse>> getAllQuizzes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(quizService.getAllQuizzes(page, size));
    }
}
