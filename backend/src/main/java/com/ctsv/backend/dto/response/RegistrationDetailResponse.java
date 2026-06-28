package com.ctsv.backend.dto.response;

import com.ctsv.backend.entity.ActivityRegistration;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class RegistrationDetailResponse {
    private Long id;
    private String fullName;
    private String studentCode;
    private String email;
    private String classCode;
    private String gender;
    private LocalDate birthDate;
    private LocalDateTime registrationTime;
    private ActivityRegistration.AttendanceStatus attendanceStatus;
}
