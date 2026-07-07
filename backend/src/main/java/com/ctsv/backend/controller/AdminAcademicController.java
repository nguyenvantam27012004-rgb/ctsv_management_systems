package com.ctsv.backend.controller;

import com.ctsv.backend.dto.request.AcademicYearCreateRequest;
import com.ctsv.backend.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/academicyears")
@RequiredArgsConstructor
public class AdminAcademicController {
    private final StudentService studentService;

    @PostMapping
    public ResponseEntity<String> createAcademicYear(@RequestBody AcademicYearCreateRequest request) {
        try {
            studentService.createAcademicYear(request);
            return ResponseEntity.ok("Tạo niên khóa mới thành công!");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Lỗi hệ thống: " + e.getMessage());
        }
    }
}
