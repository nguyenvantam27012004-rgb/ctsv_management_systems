package com.ctsv.backend.controller;

import com.ctsv.backend.dto.response.MyActivityResponse;
import com.ctsv.backend.entity.ActivityRegistration;
import com.ctsv.backend.entity.Staff;
import com.ctsv.backend.entity.User;
import com.ctsv.backend.repository.StaffRepository;
import com.ctsv.backend.repository.UserRepository;
import com.ctsv.backend.service.ActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/staff")
@RequiredArgsConstructor
public class StaffController {
    private final ActivityService activityService;
    private final UserRepository userRepository;
    private final StaffRepository staffRepository;
    @GetMapping("/{staffId}/activities")
    public ResponseEntity<List<MyActivityResponse>> getMyActivities(
            @PathVariable Long staffId) {
        List<MyActivityResponse> responses = activityService.getMyActivitiesForStaff(staffId);
        return ResponseEntity.ok(responses);
    }
    @PostMapping("activities/{activityId}/register")
    public ResponseEntity<?> registerForActivity(@PathVariable Long activityId) {
        try {
            var auth = SecurityContextHolder.getContext().getAuthentication();
            String username = auth.getName();
            String role = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_STAFF") || a.getAuthority().equals("ROLE_ADMIN"))
                    ? "STAFF" : "STUDENT";
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy thông tin người dùng"));
            Staff staff = staffRepository.findByUser_Id(user.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Tài khoản này không phải là Tình nguyện viên!"));
            activityService.registerActivity(activityId, staff.getId(), role);
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Đăng ký tham gia thành công!"
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("status", "error", "message", e.getMessage()));
        }
    }
}


