package com.ctsv.backend.dto.response;

import com.ctsv.backend.entity.Student.AcademicStatus;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class ProfileResponse {
    private Long id;
    private String studentCode;
    private String classCode;
    private String qrToken;
    private AcademicStatus academicStatus;
    private String email;
    private String fullname;
    private String phone;
    private String gender;
    private LocalDate birthDate;
    private Long userId;
    private String userStatus;

}
