package com.ctsv.backend.controller;

import com.ctsv.backend.dto.request.StudentDemoCreateRequest;
import com.ctsv.backend.dto.request.StudentDemoUpdateRequest;
import com.ctsv.backend.entity.StudentDemo;
import com.ctsv.backend.service.StudentDemoService;
import jakarta.validation.Valid;
import java.io.IOException;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping({"/students_demo", "/api/students"})
public class StudentDemoController {
    private final StudentDemoService service;

    public StudentDemoController(StudentDemoService service) {
        this.service = service;
    }

    @GetMapping
    public List<StudentDemo> getAllStudents() {
        return service.getAllStudents();
    }

    @PostMapping({"", "/create"})
    public StudentDemo create(@Valid @RequestBody StudentDemoCreateRequest request) {
        return service.createStudent(request);
    }

    @GetMapping("/{id}")
    public StudentDemo getById(@PathVariable Long id) {
        return service.getStudentById(id);
    }

    @PatchMapping("/{id}")
    public StudentDemo update(
            @PathVariable Long id,
            @Valid @RequestBody StudentDemoUpdateRequest request
    ) {
        return service.updateStudent(id, request);    }


    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        service.deleteStudent(id);
        return ResponseEntity.ok("Da xoa thanh cong");
    }

    @PostMapping("/{id}/upload-avatar")
    public StudentDemo uploadAvatar(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file
    ) throws IOException {
        return service.uploadAvatar(id, file);
    }
}
