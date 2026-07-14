package com.ctsv.backend.controller;

import com.ctsv.backend.dto.request.TopicRequest;
import com.ctsv.backend.entity.QuizTopic;
import com.ctsv.backend.service.QuizTopicService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/topics")
@RequiredArgsConstructor
public class QuizTopicController {
     private final QuizTopicService topicService;

    @PostMapping("/create")
    public ResponseEntity<QuizTopic> create(@RequestBody TopicRequest request) {
        return ResponseEntity.ok(topicService.createTopic(request));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<QuizTopic> update(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(topicService.updateTopic(id, body.get("topicName")));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        topicService.deleteTopic(id);
        return ResponseEntity.ok("Đã xóa chuyên đề thành công");
    }
    @GetMapping("/list")
    public ResponseEntity<Page<QuizTopic>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(topicService.getTopics(page, size));
    }
}
