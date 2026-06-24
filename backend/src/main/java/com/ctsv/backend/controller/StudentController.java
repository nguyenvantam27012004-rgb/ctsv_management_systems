package com.ctsv.backend.controller;

import com.ctsv.backend.dto.response.NotificationResponse;
import com.ctsv.backend.dto.response.ProfileResponse;
import com.ctsv.backend.service.NotificationService;
import com.ctsv.backend.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/student")
@RequiredArgsConstructor
public class StudentController {
    private final StudentService studentService;
    private final NotificationService notificationService;

    @GetMapping("/profile")
    public ResponseEntity<ProfileResponse> layThongTinCaNhan() {
        ProfileResponse profileResponse = studentService.getStudentProfile();
        return ResponseEntity.ok(profileResponse);
    }
    @GetMapping
    public ResponseEntity<Page<NotificationResponse>> getStudentNotifications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "6") int size) {

        Page<NotificationResponse> notificationsPage = notificationService.findNotificationsForStudent(page, size);
        return ResponseEntity.ok(notificationsPage);
    }
}
