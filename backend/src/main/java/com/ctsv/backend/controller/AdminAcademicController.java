package com.ctsv.backend.controller;

import com.ctsv.backend.dto.request.AcademicYearCreateRequest;
import com.ctsv.backend.entity.AcademicYear;
import com.ctsv.backend.service.AcademicYearService;
import com.ctsv.backend.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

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
    @GetMapping("/search")
    public ResponseEntity<?> getByStartYear(@RequestParam Integer startYear) {
        try {
            AcademicYear result = academicYearService.getByStartYear(startYear);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(404).body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", "Lỗi hệ thống: " + e.getMessage()));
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

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        try {
            String status = body.get("status");
            academicYearService.updateStatus(id, status);
            return ResponseEntity.ok(Map.of("message", "Cập nhật trạng thái niên khóa thành công!"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", "Lỗi máy chủ: " + e.getMessage()));
        }
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAcademicYear(@PathVariable Long id) {
        try {
            academicYearService.deleteAcademicYear(id);
            return ResponseEntity.ok(Map.of("message", "Xóa niên khóa thành công!"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", "Lỗi máy chủ: " + e.getMessage()));
        }
    }
}
