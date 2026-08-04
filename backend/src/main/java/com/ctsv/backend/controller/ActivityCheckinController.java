package com.ctsv.backend.controller;

import com.ctsv.backend.service.ActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/activities")
public class ActivityCheckinController {
    @Autowired
    private ActivityService activityService;
    @PostMapping("/{activityId}/checkin/qr")
    public ResponseEntity<?> checkinByQR(@PathVariable Long activityId, @RequestBody Map<String, String> request) {
        String qrToken = request.get("qrToken");
        try {
            String studentCode = activityService.checkinStudentByQR(activityId, qrToken);
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Điểm danh thành công!",
                    "studentCode", studentCode
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("status", "error", "message", e.getMessage()));
        }
    }
    @PostMapping("/{activityId}/checkin/manual")
    public ResponseEntity<?> checkinByManual(@PathVariable Long activityId, @RequestBody Map<String, String> request) {
        String studentCode = request.get("studentCode");
        try {
            activityService.checkinStudentByInputCode(activityId, studentCode);
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Điểm danh thủ công thành công cho SV: " + studentCode
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("status", "error", "message", e.getMessage()));
        }
    }
}
