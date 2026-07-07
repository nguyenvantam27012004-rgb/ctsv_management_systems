package com.ctsv.backend.dto.request;

import com.ctsv.backend.entity.Role;
import com.ctsv.backend.entity.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
@Getter
@Setter
public class StaffCreateRequest {
    private String username;
    @Email
    private String email;
    private String fullName;
    @Pattern(regexp="^$|0[0-9]{9}", message = "So dien thoai bat dau bang 0 va gom 10 so")
    private String phone;
    private String gender;
    private LocalDate birthDate;
    private  String studentId;
}
