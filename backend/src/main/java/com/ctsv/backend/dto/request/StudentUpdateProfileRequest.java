package com.ctsv.backend.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
@Getter
@Setter
public class StudentUpdateProfileRequest {
    private String fullName;
    private String phone;
    private String gender;
    private LocalDate birthDate;
}
