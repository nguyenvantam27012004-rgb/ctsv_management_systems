package com.ctsv.backend.service;

import com.ctsv.backend.dto.request.ChangePasswordRequest;
import com.ctsv.backend.dto.request.ForgotPasswordRequest;
import com.ctsv.backend.dto.request.LoginRequest;
import com.ctsv.backend.dto.request.ResetPasswordRequest;
import com.ctsv.backend.dto.response.AuthResponse;
import com.ctsv.backend.entity.User;
import com.ctsv.backend.repository.UserRepository;
import com.ctsv.backend.security.JwtTokenProvider;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

@Service
public class AuthService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private JavaMailSender mailSender;


    private boolean kiemTraHopLe(String username, String password){
        return username!=null && !username.trim().isEmpty()
                &&password!=null &&password.trim().length()>=4;
    }
    private Optional<User> kiemTraTaiKhoanTonTai(String exam){
        Optional<User> userOptional=userRepository.findByUsername(exam);
        if(userOptional.isEmpty()){
            userOptional=userRepository.findByEmail(exam);
        }return userOptional;
    }
    private void kiemTraXacThuc(User user){
        if(user.getStatus()== User.UserStatus.LOCKED||user.getStatus()== User.UserStatus.INACTIVE){
            throw new RuntimeException("Tài khoản đã bị khóa");
        }
    }
    private boolean kiemTraMatKhau(String rawPassword, String hashPassword){
        return passwordEncoder.matches(rawPassword, hashPassword);
    }
    private User kiemTraEmailTonTai(String email) {
        return userRepository.findByEmail(email)
                .orElseGet(() -> userRepository.findByUsername(email)
                        .orElseThrow(() -> new RuntimeException("Email không tồn tại")));
    }
    private String taoTokenJWT(User user){
        return jwtTokenProvider.generateToken(user.getUsername(),user.getRole().getRoleName());
    }
    public AuthResponse handleLoginProgressing (LoginRequest loginRequest){
        if(!kiemTraHopLe(loginRequest.getUsername(), loginRequest.getPassword())){
            throw new IllegalArgumentException("Thông tin không hợp lệ");
        }
        User user = kiemTraTaiKhoanTonTai(loginRequest.getUsername()).orElseThrow(()->new RuntimeException("Tài khoản không tồn tại"));
            kiemTraXacThuc(user);
        if(!kiemTraMatKhau(loginRequest.getPassword(), user.getPassword())){
            throw new IllegalArgumentException("Sai mật khẩu");
        }
        String accessToken= taoTokenJWT(user);
        String roleName=user.getRole().getRoleName();
        return new AuthResponse(accessToken,user.getUsername(),roleName);
    }
    public void handleLogoutProgressing(String token){
        if(token==null||token.trim().isEmpty()){
            throw new IllegalArgumentException("Token không hợp lệ");
        }
    }

    private boolean kiemTraHopLeDoiMatKhau(String oldPassword, String newPassword) {
        return oldPassword != null && !oldPassword.trim().isEmpty()
                && newPassword != null && newPassword.trim().length() >= 4;
    }

    private boolean kiemTraVaCapNhatMatKhauMoi(User user, String oldPassword, String newPassword) {
        if (!passwordEncoder.matches(oldPassword.trim(), user.getPassword().trim())) {
            throw new IllegalArgumentException("Mật khẩu cũ không chính xác");
        }

        if (passwordEncoder.matches(newPassword.trim(), user.getPassword().trim())) {
            throw new IllegalArgumentException("Mật khẩu mới không được trùng với mật khẩu cũ");
        }

        String encryptedNewPassword = passwordEncoder.encode(newPassword.trim());
        user.setPassword(encryptedNewPassword);
        userRepository.save(user);
        return true;
    }

    public void handleChangePasswordProgressing(String username, ChangePasswordRequest request) {
        if (!kiemTraHopLeDoiMatKhau(request.getOldPassword(), request.getNewPassword())) {
            throw new IllegalArgumentException("Thông tin không hợp lệ");
        }
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Tài khoản không tồn tại"));
        kiemTraXacThuc(user);
        kiemTraVaCapNhatMatKhauMoi(user, request.getOldPassword(), request.getNewPassword());
    }
    private String taoVaLuuMaOTP(User user) {
        String otp = String.format("%06d", new Random().nextInt(999999));
        user.setOtp_code(otp);
        user.setOtp_expiry(LocalDateTime.now().plusDays(1));
        userRepository.save(user);
        return otp;
    }
    private void guiEmailChuaOTP(String toEmail, String token) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");

            helper.setTo(toEmail);
            helper.setSubject("Mã xác thực khôi phục mật khẩu");

            String plainTextContent = "Ma OTP xác thực khôi phục mật khẩu của bạn là: " + token;
            helper.setText(plainTextContent, false);

            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException("Không thể gửi email xác thực vào lúc này");
        }
    }
    private void kiemTraOTPHieuLuc(User user, String otp) {
        if (user.getOtp_code() == null || !user.getOtp_code().equals(otp.trim())) {
            throw new IllegalArgumentException("Mã xác thực không đúng hoặc đã hết hạn"); // Alt 2
        }
        if (user.getOtp_expiry() == null || user.getOtp_expiry().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Mã xác thực không đúng hoặc đã hết hạn"); // Alt 2
        }
    }
    private void maHoaVaUpdateMatKhau(User user, String newPassword) {
        if (passwordEncoder.matches(newPassword.trim(), user.getPassword().trim())) {
            throw new IllegalArgumentException("Mật khẩu mới không được trùng với mật khẩu cũ");
        }
        String encryptedPassword = passwordEncoder.encode(newPassword.trim());
        user.setPassword(encryptedPassword);
    }
    private void huyHieuLucOTP(User user) {
        user.setOtp_code(null);
        user.setOtp_expiry(null);
        userRepository.save(user);
    }
    public void yeuCauKhoiPhuc(ForgotPasswordRequest request) {
        if (request.getExam() == null || request.getExam().trim().isEmpty()) {
            throw new IllegalArgumentException("Thông tin không hợp lệ");
        }
        User user = kiemTraEmailTonTai(request.getExam().trim());
        kiemTraXacThuc(user);

        String otp = taoVaLuuMaOTP(user);
        guiEmailChuaOTP(user.getEmail().trim(), otp);
    }
    public void xacNhanDatLaiMatKhau(ResetPasswordRequest request) {
        if (request.getExam() == null || request.getResetToken() == null || request.getNewPassword() == null
                || request.getNewPassword().trim().length() < 4) {
            throw new IllegalArgumentException("Thông tin không hợp lệ");
        }

        User user = kiemTraEmailTonTai(request.getExam().trim());
        kiemTraXacThuc(user);
        kiemTraOTPHieuLuc(user, request.getResetToken());
        maHoaVaUpdateMatKhau(user, request.getNewPassword());
        huyHieuLucOTP(user);
    }


}
