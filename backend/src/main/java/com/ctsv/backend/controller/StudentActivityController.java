package com.ctsv.backend.controller;

import com.ctsv.backend.dto.response.ActivityResponse;
import com.ctsv.backend.dto.response.MyActivityResponse;
import com.ctsv.backend.dto.response.MySupportActivityResponse;
import com.ctsv.backend.entity.Activity;
import com.ctsv.backend.entity.ActivityRegistration;
import com.ctsv.backend.entity.Student;
import com.ctsv.backend.entity.User;
import com.ctsv.backend.repository.StudentRepository;
import com.ctsv.backend.repository.UserRepository;
import com.ctsv.backend.service.ActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/student/activities")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StudentActivityController {
    private final ActivityService activityService;
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    @GetMapping
    public ResponseEntity<Page<ActivityResponse>> getAvailableActivities(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(activityService.getActivitiesForStudent(page, size));
    }
    @PostMapping("/{activityId}/register")
    public ResponseEntity<?> registerForActivity(@PathVariable Long activityId) {
        try {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy thông tin người dùng"));
            Student student = studentRepository.findByUser_Id(user.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Tài khoản này không phải là Sinh viên!"));
            activityService.registerActivity(activityId, student.getId(), "STUDENT");
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Đăng ký tham gia thành công!"
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("status", "error", "message", e.getMessage()));
        }
    }
    @GetMapping("/my-registrations")
    public ResponseEntity<List<MyActivityResponse>> getMyActivitiesForStudent() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy thông tin người dùng"));
        Student student = studentRepository.findByUser_Id(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Tài khoản này không phải là Sinh viên!"));
        List<MyActivityResponse> activities = activityService.getMyActivitiesForStudent(student.getId());
        return ResponseEntity.ok(activities);
    }
    @GetMapping("/my-support")
    public ResponseEntity<Page<MySupportActivityResponse>> getMySupportActivities(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(activityService.getMySupportActivities(username, pageable));
    }
}
