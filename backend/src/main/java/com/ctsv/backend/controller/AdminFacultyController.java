package com.ctsv.backend.controller;

import com.ctsv.backend.dto.request.FacultyRequest;
import com.ctsv.backend.entity.Faculty;
import com.ctsv.backend.service.FacultyService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/admin/faculty")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AdminFacultyController {
    private final FacultyService facultyService;
    private Map<String, String> createErrorBody(String message) {
        Map<String, String> errorMap = new HashMap<>();
        errorMap.put("status", "error");
        errorMap.put("message", message);
        return errorMap;
    }
    @PostMapping("/create")
    public ResponseEntity<?> createFaculty(@RequestBody FacultyRequest request){
        try{
            facultyService.create(request);
            return ResponseEntity.ok(Map.of("status", "success", "message", "Tạo khoa thành công!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("status", "error", "message", e.getMessage()));
        }
    }
    @DeleteMapping("/delete/{id}")
    public  ResponseEntity<?> deleteFaculty(@PathVariable Long id){
        try{
            facultyService.delete(id);
            return ResponseEntity.ok(Map.of("status", "success", "message", "Xóa khoa thành công!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("status", "error", "message", e.getMessage()));
        }
    }
    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateFaculty(@PathVariable Long id, @RequestBody FacultyRequest request){
        try {
            facultyService.update(id, request); // Lưu ý: Cần thêm hàm update(id, request) vào FacultyService
            return ResponseEntity.ok(Map.of("status", "success", "message", "Cập nhật khoa thành công!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("status", "error", "message", e.getMessage()));
        }
    }
    @GetMapping
    public ResponseEntity<Page<Faculty>> getAllFaculty(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(facultyService.getAllFaculty(page, size));
    }
}
