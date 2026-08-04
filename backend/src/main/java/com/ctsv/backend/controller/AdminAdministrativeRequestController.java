package com.ctsv.backend.controller;

import com.ctsv.backend.dto.request.AdminProcessRequest;
import com.ctsv.backend.dto.request.BatchProcessRequest;
import com.ctsv.backend.dto.response.AdministrativeRequestResponse;
import com.ctsv.backend.service.AdministrativeRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/admin/administrative-requests")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AdminAdministrativeRequestController {
    private final AdministrativeRequestService requestService;

    private Map<String, String> createErrorBody(String message) {
        Map<String, String> errorMap = new HashMap<>();
        errorMap.put("status", "error");
        errorMap.put("message", message);
        return errorMap;
    }
    @GetMapping
    public ResponseEntity<Page<AdministrativeRequestResponse>> getAllRequests(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(requestService.getAllRequestsForAdmin(page, size));
    }
    @GetMapping("/filter")
    public ResponseEntity<Page<AdministrativeRequestResponse>> getRequestsByStatus(@RequestParam String status, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(requestService.getRequestsByStatusForAdmin(status, page, size));
    }
    @PutMapping("/process/{id}")
    public ResponseEntity<?> processRequest(@PathVariable Long id, @RequestBody AdminProcessRequest processDTO) {
        try {
            String adminUsername = SecurityContextHolder.getContext().getAuthentication().getName();
            AdministrativeRequestResponse response = requestService.processRequestByAdmin(adminUsername, id, processDTO);
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Cập nhật tiến độ xử lý hồ sơ hành chính thành công!",
                    "data", response
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(createErrorBody(e.getMessage()));
        }
    }
    @PutMapping("/update-process/{id}")
    public ResponseEntity<?> updateProcessRequest(@PathVariable Long id, @RequestBody AdminProcessRequest processDTO) {
        try {
            String adminUsername = SecurityContextHolder.getContext().getAuthentication().getName();
            AdministrativeRequestResponse response = requestService.updateProcessByAdmin(adminUsername, id, processDTO);
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Cập nhật chỉnh sửa thông tin xử lý đơn thành công!",
                    "data", response
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(createErrorBody(e.getMessage()));
        }
    }
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteRequest(@PathVariable Long id) {
        try {
            requestService.adminDeleteRequest(id);
            return ResponseEntity.ok(Map.of("status", "success", "message", "Xóa đơn yêu cầu hành chính thành công!"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(createErrorBody(e.getMessage()));
        }
    }
    @PostMapping("/batch-process")
    public ResponseEntity<?> processBatchRequests(Principal principal, @RequestBody BatchProcessRequest requests){
        try {
            requestService.processBatchRequests(principal.getName(), requests);
            return ResponseEntity.ok(Map.of("message", "Đã xử lý hàng loạt thành công " + requests.getRequestIds().size() + " hồ sơ!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
    @GetMapping("/pending-count")
    public ResponseEntity<Map<String, Long>> getPendingCount() {
        long count = requestService.getPendingCount();
        return ResponseEntity.ok(Collections.singletonMap("count", count));
    }
}
