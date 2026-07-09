package com.ctsv.backend.controller;

import com.ctsv.backend.dto.request.AcademicYearCreateRequest;
import com.ctsv.backend.entity.AcademicYear;
import com.ctsv.backend.service.AcademicYearService;
import com.ctsv.backend.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/academicyears")
@RequiredArgsConstructor
public class AdminAcademicController {
    private final AcademicYearService academicYearService;

    @PostMapping
    public ResponseEntity<String> createAcademicYear(@RequestBody AcademicYearCreateRequest request) {
        try {
            academicYearService.createAcademicYear(request);
            return ResponseEntity.ok("Tạo niên khóa mới thành công!");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Lỗi hệ thống: " + e.getMessage());
        }
    }
    @GetMapping
    public ResponseEntity<org.springframework.data.domain.Page<AcademicYear>> getAllAcademicYears(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            org.springframework.data.domain.Page<AcademicYear> result = academicYearService.getAllAcademicYears(page, size);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    @GetMapping("/latest-10")
    public ResponseEntity<List<AcademicYear>> getLatest10AcademicYears() {
        try {
            List<AcademicYear> result = academicYearService.getLatest10AcademicYears();
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
