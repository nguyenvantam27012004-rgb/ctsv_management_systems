package com.ctsv.backend.controller;

import com.ctsv.backend.dto.request.QuestionRequest;
import com.ctsv.backend.entity.QuizQuestion;
import com.ctsv.backend.service.QuizQuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/questions")
@RequiredArgsConstructor
public class QuizQuestionController {

    private final QuizQuestionService service;

    @GetMapping("/{topicId}")
    public ResponseEntity<Page<QuizQuestion>> getList(
            @PathVariable Long topicId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(service.getQuestions(topicId, pageable));
    }


    @PostMapping("/add")
    public ResponseEntity<QuizQuestion> add(@RequestBody QuestionRequest request) {
        return ResponseEntity.ok(service.addQuestion(request));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<QuizQuestion> update(@PathVariable Long id, @RequestBody QuizQuestion q) {
        return ResponseEntity.ok(service.updateQuestion(id, q));
    }


    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        service.deleteQuestion(id);
        return ResponseEntity.ok("Xóa thành công");
    }
}
