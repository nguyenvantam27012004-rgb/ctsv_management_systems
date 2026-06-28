package com.ctsv.backend.controller;

import com.ctsv.backend.dto.request.StaffCreateRequest;
import com.ctsv.backend.dto.request.StudentCreateRequest;
import com.ctsv.backend.service.StaffService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
    public ResponseEntity<?> addStudent(@RequestBody StaffCreateRequest request){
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
}
