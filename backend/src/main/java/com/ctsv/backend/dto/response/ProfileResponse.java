package com.ctsv.backend.dto.response;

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
    private String email;
    private String fullname;
    private String phone;
    private String gender;
    private LocalDate birthDate;
    private Long userId;
    private String userStatus;
    private Integer group;          // Thêm trường group
    private String academicStatus;
}
