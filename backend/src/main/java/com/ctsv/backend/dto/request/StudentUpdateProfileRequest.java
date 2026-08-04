package com.ctsv.backend.dto.request;

import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
@Getter
@Setter
public class StudentUpdateProfileRequest {
    private String fullName;
    @Pattern(regexp="^$|0[0-9]{9}", message = "So dien thoai bat dau bang 0 va gom 10 so")
    private String phone;
    private String gender;
    private LocalDate birthDate;
}
