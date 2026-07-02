package com.ctsv.backend.controller;

import com.ctsv.backend.dto.response.ActivityResponse;
import com.ctsv.backend.dto.response.MyActivityResponse;
import com.ctsv.backend.dto.response.NotificationResponse;
import com.ctsv.backend.entity.ActivityRegistration;
import com.ctsv.backend.entity.Staff;
import com.ctsv.backend.entity.Student;
import com.ctsv.backend.entity.User;
import com.ctsv.backend.repository.StaffRepository;
import com.ctsv.backend.repository.UserRepository;
import com.ctsv.backend.service.ActivityService;
import com.ctsv.backend.service.NotificationService;
import com.ctsv.backend.service.StaffService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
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
    private final NotificationService notificationService;
    @GetMapping("/activities")
    public ResponseEntity<Page<ActivityResponse>> getAvailableActivities(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(activityService.getActivitiesForStaff(page, size));
    }
    @GetMapping("/my-registrations")
    public ResponseEntity<List<MyActivityResponse>> getMyActivitiesForStaff() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy thông tin người dùng"));
        Staff staff = staffRepository.findByUser_Id(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Tài khoản này không phải là nhân viên!"));
        List<MyActivityResponse> activities = activityService.getMyActivitiesForStaff(staff.getId());
        return ResponseEntity.ok(activities);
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
    @GetMapping
    public ResponseEntity<Page<NotificationResponse>> getStudentNotifications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "6") int size) {
        Page<NotificationResponse> notificationsPage = notificationService.findNotificationsForStaff(page, size);
        return ResponseEntity.ok(notificationsPage);
    }
}


