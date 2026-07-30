package com.ctsv.backend.controller;

import com.ctsv.backend.dto.request.ActivityRequest;
import com.ctsv.backend.dto.response.ActivityMonthYearResponse;
import com.ctsv.backend.dto.response.ActivityResponse;
import com.ctsv.backend.dto.response.RegistrationDetailResponse;
import com.ctsv.backend.entity.Activity;
import com.ctsv.backend.entity.User;
import com.ctsv.backend.repository.ActivityRepository;
import com.ctsv.backend.repository.UserRepository;
import com.ctsv.backend.service.ActivityService;
import com.ctsv.backend.service.StudentService;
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
    private final StudentService studentService;
    private final ActivityRepository activityRepository;
    private Map<String, String> createErrorBody(String message) {
        Map<String, String> errorMap = new HashMap<>();
        errorMap.put("status", "error");
        errorMap.put("message", message);
        return errorMap;
    }
    @GetMapping
    public ResponseEntity<Page<ActivityResponse>> getAllActivities(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(activityService.getAllActivities(keyword,page, size));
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
    @GetMapping("/students/search")
    public ResponseEntity<List<com.ctsv.backend.dto.response.StudentSearchResponse>> searchStudents(@RequestParam String keyword) {
        return ResponseEntity.ok(studentService.searchStudentsForAssignment(keyword));
    }
    @PostMapping("/{activityId}/assign-assistants")
    public ResponseEntity<?> assignAssistants(@PathVariable Long activityId, @RequestBody List<Long> studentIds) {
        try {
            activityService.assignAssistantsToActivity(activityId, studentIds);
            return ResponseEntity.ok(Map.of("status", "success", "message", "Đã gán sinh viên hỗ trợ thành công!"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("status", "error", "message", e.getMessage()));
        }
    }
    @GetMapping("/by-month-year")
    public ResponseEntity<List<ActivityMonthYearResponse>> getActivitiesByMonthYear(@RequestParam Integer month, @RequestParam Integer year) {
        List<ActivityMonthYearResponse> activities = activityRepository.findByMonthAndYear(month, year);
        return ResponseEntity.ok(activities);    }
}