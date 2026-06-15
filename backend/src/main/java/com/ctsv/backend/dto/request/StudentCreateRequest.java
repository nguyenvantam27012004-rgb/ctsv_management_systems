package com.ctsv.backend.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
@Getter
@Setter
public class StudentCreateRequest {
    private String studentCode;
    private String fullName;
    private String email;
    private String phone;
    private String gender;
    private LocalDate birthDate;

    private String classCode;
    private Long classId;
}
