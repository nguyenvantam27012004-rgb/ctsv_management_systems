package com.ctsv.backend.dto.response;

import com.ctsv.backend.entity.ActivityRegistration;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StaffRegistrationResponse {
    private Long id;
    private Long staffId;
    private String staffCode;
    private String fullName;
    private String email;
    private String gender;
    private LocalDate birthDate;
    private LocalDateTime registrationTime;
    private ActivityRegistration.AttendanceStatus attendanceStatus;
    private boolean isLeader;
}
