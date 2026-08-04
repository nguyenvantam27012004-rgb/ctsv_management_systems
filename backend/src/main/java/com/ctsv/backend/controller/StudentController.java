package com.ctsv.backend.controller;

import com.ctsv.backend.dto.request.StudentUpdateProfileRequest;
import com.ctsv.backend.dto.response.CtxhResponse;
import com.ctsv.backend.dto.response.NotificationResponse;
import com.ctsv.backend.dto.response.ProfileResponse;
import com.ctsv.backend.entity.Student;
import com.ctsv.backend.repository.StudentRepository;
import com.ctsv.backend.service.QRCodeService;
import com.ctsv.backend.service.NotificationService;
import com.ctsv.backend.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/student")
@RequiredArgsConstructor
public class StudentController {
    private final StudentService studentService;
    private final StudentRepository studentRepository;
    private final QRCodeService qrCodeService;
    private Map<String, String> createErrorBody(String message) {
        Map<String, String> errorMap = new HashMap<>();
        errorMap.put("status", "error");
        errorMap.put("message", message);
        return errorMap;
    }

    private final NotificationService notificationService;

    @GetMapping("/profile")
    public ResponseEntity<ProfileResponse> layThongTinCaNhan() {
        ProfileResponse profileResponse = studentService.getStudentProfile();
        return ResponseEntity.ok(profileResponse);
    }
    @GetMapping("/{id}/qrcode")
    public ResponseEntity<byte[]> getQRCode(@PathVariable Long id) {
        try {
            Student student = studentRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy sinh viên"));

            if (student.getQrToken() == null) {
                return ResponseEntity.notFound().build(); // Sinh viên cũ chưa có Token
            }
            byte[] qrImage = qrCodeService.generateQRCode(student.getQrToken());

            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_PNG)
                    .body(qrImage);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    @PutMapping("/profile")
    public ResponseEntity<?> updateMyProfile(@Valid @RequestBody StudentUpdateProfileRequest request) {
        try {
            studentService.updateOwnProfile(request);
            Map<String, Object> successMap = new HashMap<>();
            successMap.put("status", "success");
            successMap.put("message", "Cập nhật thông tin cá nhân thành công!");
            return ResponseEntity.ok(successMap);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(createErrorBody(e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.internalServerError().body(createErrorBody(e.getMessage()));
        }
    }
    @GetMapping
    public ResponseEntity<Page<NotificationResponse>> getStudentNotifications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "6") int size) {
        Page<NotificationResponse> notificationsPage = notificationService.findNotificationsForStudent(page, size);
        return ResponseEntity.ok(notificationsPage);
    }
    @GetMapping("/me/ctxh")
    public ResponseEntity<CtxhResponse> getMyCtxhSummary() {
        try {
            CtxhResponse summary = studentService.getMyCtxhSummary();
            return ResponseEntity.ok(summary);
        } catch (org.springframework.web.server.ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(null);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(null);
        }
    }
}
