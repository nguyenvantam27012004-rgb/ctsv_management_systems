package com.ctsv.backend.controller;

import com.ctsv.backend.dto.response.ActivityResponse;
import com.ctsv.backend.entity.ActivityRegistration;
import com.ctsv.backend.entity.User;
import com.ctsv.backend.repository.UserRepository;
import com.ctsv.backend.service.ActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/student/activities")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StudentActivityController {
    private final ActivityService activityService;
    private final UserRepository userRepository;
    @GetMapping
    public ResponseEntity<Page<ActivityResponse>> getAvailableActivities(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(activityService.getActivitiesForStudent(page, size));
    }
    @PostMapping("/{activityId}/register")
    public ResponseEntity<?> registerForActivity(@PathVariable Long activityId) {
        try {
            var auth = SecurityContextHolder.getContext().getAuthentication();
            String username = auth.getName();
            String role = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_STAFF") || a.getAuthority().equals("ROLE_ADMIN"))
                    ? "STAFF" : "STUDENT";
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy thông tin người dùng"));
            ActivityRegistration registration = activityService.registerActivity(activityId, user.getId(), role);
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Đăng ký tham gia thành công!",
                    "data", registration
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("status", "error", "message", e.getMessage()));
        }
    }
}
