package com.ctsv.backend.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class StudentUpdateRequest {
    private String fullName;
    private String email;
    private String phone;
    private  String gender;
    private LocalDate birthDate;
    private String userStatus;

    private String classCode;
    private String academicStatus;

}
