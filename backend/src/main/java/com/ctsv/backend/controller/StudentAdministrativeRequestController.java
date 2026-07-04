package com.ctsv.backend.controller;

import com.ctsv.backend.dto.request.AdministrativeSubmitRequest;
import com.ctsv.backend.dto.response.AdministrativeRequestResponse;
import com.ctsv.backend.dto.response.RequestTypeResponse;
import com.ctsv.backend.service.AdministrativeRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/student/administrative-requests")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StudentAdministrativeRequestController {
    private final AdministrativeRequestService requestService;
    @GetMapping("/types")
    public ResponseEntity<List<RequestTypeResponse>> getRequestTypes() {
        return ResponseEntity.ok(requestService.getAllRequestTypes());
    }
    @GetMapping
    public ResponseEntity<Page<AdministrativeRequestResponse>> getMyRequests(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.ok(requestService.getStudentRequests(username, page, size));
    }
    @PostMapping("/create")
    public ResponseEntity<?> createRequest(@RequestBody AdministrativeSubmitRequest requestDTO) {
        try {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            AdministrativeRequestResponse response = requestService.createRequest(username, requestDTO);
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Gửi đơn yêu cầu hành chính trực tuyến thành công!",
                    "data", response
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("status", "error", "message", e.getMessage()));
        }
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateRequest(@PathVariable Long id, @RequestBody AdministrativeSubmitRequest requestDTO) {
        try {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            AdministrativeRequestResponse response = requestService.updateRequest(username, id, requestDTO);
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Cập nhật nội dung đơn hành chính thành công!",
                    "data", response
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("status", "error", "message", e.getMessage()));
        }
    }
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteRequest(@PathVariable Long id) {
        try {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            requestService.studentDeleteRequest(username, id);
            return ResponseEntity.ok(Map.of("status", "success", "message", "Hủy đơn yêu cầu hành chính thành công vĩnh viễn!"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("status", "error", "message", e.getMessage()));
        }
    }
}
