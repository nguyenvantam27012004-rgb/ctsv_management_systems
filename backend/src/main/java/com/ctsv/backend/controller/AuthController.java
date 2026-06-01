package com.ctsv.backend.controller;

import com.ctsv.backend.dto.request.ChangePasswordRequest;
import com.ctsv.backend.dto.request.ForgotPasswordRequest;
import com.ctsv.backend.dto.request.LoginRequest;
import com.ctsv.backend.dto.request.ResetPasswordRequest;
import com.ctsv.backend.dto.response.AuthResponse;
import com.ctsv.backend.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    @Autowired
    private AuthService authService;

    private Map<String, String> createErrorBody(String message) {
        Map<String, String> errorMap = new HashMap<>();
        errorMap.put("status", "error");
        errorMap.put("message", message);
        return errorMap;
    }

    @PostMapping("/login")
    public ResponseEntity<?> authUser (@RequestBody LoginRequest loginRequest){
        try{
            AuthResponse authResponse=authService.handleLoginProgressing(loginRequest);
            Map<String,Object> successMap= new HashMap<>();
            successMap.put("status","success");
            successMap.put("message","Đăng nhập thành công");
            successMap.put("data",authResponse);
            return ResponseEntity.ok(successMap);
        }catch(IllegalArgumentException e){
            return ResponseEntity.badRequest().body(createErrorBody(e.getMessage()));// trả alt 1
        }catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(createErrorBody(e.getMessage())); //trả alt 2
        }
    }
    @PostMapping("/logout")
    public ResponseEntity<?> logoutUser(@RequestHeader("Authorization") String authorizationHeader) {
        try {
            String token = authorizationHeader;
            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                token = authorizationHeader.substring(7);
            }

            authService.handleLogoutProgressing(token);

            Map<String, Object> successMap = new HashMap<>();
            successMap.put("status", "success");
            successMap.put("message", "Đăng xuất thành công");
            return ResponseEntity.ok(successMap);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(createErrorBody(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorBody("Đăng xuất thất bại"));
        }
    }
    @PutMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody ChangePasswordRequest changePasswordRequest, Principal principal) {
        try {
            //Principal là hệ thống token bảo mật để lấy thằng này so với username
            String currentUsername = principal.getName();

            authService.handleChangePasswordProgressing(currentUsername, changePasswordRequest);

            Map<String, Object> successMap = new HashMap<>();
            successMap.put("status", "success");
            successMap.put("message", "Thay đổi mật khẩu thành công");
            return ResponseEntity.ok(successMap);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(createErrorBody(e.getMessage())); // Trả Alt 1
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(createErrorBody(e.getMessage())); // Trả Alt 2
        }
    }
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody ForgotPasswordRequest forgotPasswordRequest) {
        try {
            authService.yeuCauKhoiPhuc(forgotPasswordRequest);

            Map<String, Object> successMap = new HashMap<>();
            successMap.put("status", "success");
            successMap.put("message", "Mã khôi phục mật khẩu đã được gửi đến email của bạn");
            return ResponseEntity.ok(successMap);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(createErrorBody(e.getMessage())); // Trả Alt 1
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(createErrorBody(e.getMessage())); // Trả Alt 1
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest resetPasswordRequest) {
        try {
            authService.xacNhanDatLaiMatKhau(resetPasswordRequest);

            Map<String, Object> successMap = new HashMap<>();
            successMap.put("status", "success");
            successMap.put("message", "Khôi phục mật khẩu thành công");
            return ResponseEntity.ok(successMap);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(createErrorBody(e.getMessage())); // Trả Alt 2
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(createErrorBody(e.getMessage()));
        }
    }
}
