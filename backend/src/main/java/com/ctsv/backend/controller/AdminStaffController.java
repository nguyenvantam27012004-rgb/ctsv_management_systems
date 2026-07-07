package com.ctsv.backend.controller;

import com.ctsv.backend.dto.request.StaffCreateRequest;
import com.ctsv.backend.dto.request.StudentCreateRequest;
import com.ctsv.backend.dto.response.ProfileResponse;
import com.ctsv.backend.entity.Staff;
import com.ctsv.backend.service.StaffService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/admin/staff")
@RequiredArgsConstructor
public class AdminStaffController {
    private final StaffService staffService;
    private Map<String, String> createErrorBody(String message) {
        Map<String, String> errorMap = new HashMap<>();
        errorMap.put("status", "error");
        errorMap.put("message", message);
        return errorMap;
    }
    @PostMapping
    public ResponseEntity<?> addStaff(@Valid @RequestBody StaffCreateRequest request){
        try{
            staffService.createStaff(request);
            Map<String, Object> successMap = new HashMap<>();
            successMap.put("status", "success");
            successMap.put("message", "Thêm mới sinh viên thành công!");
            return ResponseEntity.ok(successMap);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(createErrorBody(e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.internalServerError().body(createErrorBody(e.getMessage()));
        }
    }
    @GetMapping("/all_staff")
    public ResponseEntity<Page<Staff>> getAllStaff(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(staffService.getAllStaff(page, size));
    }
    @DeleteMapping("/delete/{userId}")
    public ResponseEntity<?> deleteStaff(@PathVariable Long userId) {
        try {
            staffService.deleteStaff(userId);
            return ResponseEntity.ok(Map.of("status", "success", "message", "Xóa nhân viên thành công!"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("status", "error", "message", e.getMessage()));
        }
    }

}
