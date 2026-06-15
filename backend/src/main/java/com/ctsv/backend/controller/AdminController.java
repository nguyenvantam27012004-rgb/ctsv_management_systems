package com.ctsv.backend.controller;

import com.ctsv.backend.dto.response.ProfileResponse;
import com.ctsv.backend.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/students")
public class AdminController {
    @Autowired
    private StudentService studentService;

    @GetMapping
    public ResponseEntity<List<ProfileResponse>> getAllStudents() {
        List<ProfileResponse> list = studentService.getAllStudents();
        return ResponseEntity.ok(list);
    }
    @PutMapping("/{studentCode}/soft-delete")
    public ResponseEntity<?> softDeleteStudent(@PathVariable String studentCode) {
        studentService.softDeleteStudent(studentCode);
        return ResponseEntity.ok().body("{\"message\": \"Xóa sinh viên thành công\"}");
    }
    @PutMapping("/{userId}/lock")
    public ResponseEntity<?> lockUserAccount(@PathVariable Long userId) {
        String result = studentService.lockUser(userId);
        switch (result) {
            case "alreadyLocked":
                return ResponseEntity.ok(Map.of("status", "alreadyLocked", "message", "Tài khoản đã bị khóa trước đó rồi!"));
            case "successResult":
                return ResponseEntity.ok(Map.of("status", "successResult", "message", "Khóa tài khoản sinh viên thành công"));
            case "failResult":
                return ResponseEntity.badRequest().body(Map.of("status", "failResult", "message", "Thao tác cập nhật cơ sở dữ liệu thất bại"));
            default:
                return ResponseEntity.status(404).body(Map.of("status", "notFound", "message", "Tài khoản không tồn tại trên hệ thống"));
        }
    }
}
