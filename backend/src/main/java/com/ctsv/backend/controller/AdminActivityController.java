package com.ctsv.backend.controller;

import com.ctsv.backend.dto.request.ActivityRequest;
import com.ctsv.backend.dto.request.LeaderRequest;
import com.ctsv.backend.dto.response.ActivityResponse;
import com.ctsv.backend.dto.response.RegistrationDetailResponse;
import com.ctsv.backend.dto.response.StaffRegistrationResponse;
import com.ctsv.backend.entity.Staff;
import com.ctsv.backend.entity.User;
import com.ctsv.backend.repository.StaffRepository;
import com.ctsv.backend.repository.UserRepository;
import com.ctsv.backend.service.ActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/activities")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AdminActivityController {
    private final ActivityService activityService;
    private final UserRepository userRepository;
    private final StaffRepository staffRepository;
    private Map<String, String> createErrorBody(String message) {
        Map<String, String> errorMap = new HashMap<>();
        errorMap.put("status", "error");
        errorMap.put("message", message);
        return errorMap;
    }
    @GetMapping
    public ResponseEntity<Page<ActivityResponse>> getAllActivities(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(activityService.getAllActivities(page, size));
    }
    @PostMapping("/create")
    public ResponseEntity<?> createActivity(@RequestBody ActivityRequest request) {
        try {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            User admin = userRepository.findByUsername(username)
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy thông tin quản trị viên"));
            activityService.createActivity(request, admin.getId());
            return ResponseEntity.ok(Map.of("status", "success", "message", "Tạo sự kiện thành công!"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(createErrorBody(e.getMessage()));
        }
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateActivity(@PathVariable Long id, @RequestBody ActivityRequest request) {
        try {
            ActivityResponse response = activityService.updateActivity(id, request);
            return ResponseEntity.ok(Map.of("status", "success", "message", "Cập nhật sự kiện thành công!", "data", response));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(createErrorBody(e.getMessage()));
        }
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteActivity(@PathVariable Long id) {
        try {
            activityService.deleteActivity(id);
            return ResponseEntity.ok(Map.of("status", "success", "message", "Xử lý sự kiện thành công!"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(createErrorBody(e.getMessage()));
        }
    }
    @GetMapping("/{activityId}/registrations/students")
    public ResponseEntity<Page<RegistrationDetailResponse>> getStudentRegistrations(
            @PathVariable Long activityId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(activityService.getRegistrationsByActivityId(activityId, page, size));
    }
    @PostMapping("/{activityId}/assign-staff")
    public ResponseEntity<?> assignStaff(@PathVariable Long activityId, @RequestBody Map<String, Long> payload) {
        try {
            Long staffId = payload.get("staffId");
            activityService.assignStaffToActivity(activityId, staffId);
            return ResponseEntity.ok(Map.of("success", true, "message", "Phân công Staff phụ trách thành công!"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(createErrorBody(e.getMessage()));
        }
    }
    @GetMapping("/staffs")
    public ResponseEntity<List<Staff>> getAllStaffs() {
        return ResponseEntity.ok(staffRepository.findAll());
    }
}