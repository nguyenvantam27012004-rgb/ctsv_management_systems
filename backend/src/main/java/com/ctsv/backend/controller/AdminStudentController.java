package com.ctsv.backend.controller;

import com.ctsv.backend.dto.request.StudentCreateRequest;
import com.ctsv.backend.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/students")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class AdminStudentController {
    private final StudentService studentService;

    private Map<String, String> createErrorBody(String message) {
        Map<String, String> errorMap = new HashMap<>();
        errorMap.put("status", "error");
        errorMap.put("message", message);
        return errorMap;
    }

    @PostMapping
//    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<?> addStudent(@RequestBody StudentCreateRequest request){
        try{
            studentService.createStudent(request);
            Map<String, Object> successMap = new HashMap<>();
            successMap.put("status", "success");
            successMap.put("message", "Thêm mới sinh viên thành công!");
            return ResponseEntity.ok(successMap);

        } catch (IllegalArgumentException e) {
        // Bắt lỗi validate (Trùng email, MSSV...)
            return ResponseEntity.badRequest().body(createErrorBody(e.getMessage()));
        } catch (RuntimeException e) {
            // Bắt lỗi hệ thống (Không tìm thấy role...)
            return ResponseEntity.internalServerError().body(createErrorBody(e.getMessage()));
        }
    }
}
