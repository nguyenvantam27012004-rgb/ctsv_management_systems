package com.ctsv.backend.dto.request;

import com.ctsv.backend.entity.Role;
import com.ctsv.backend.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
@Getter
@Setter
public class StaffCreateRequest {
    private String username;
    private String email;
    private String fullName;
    private String phone;
    private String gender;
    private LocalDate birthDate;

    private  String studentId;
}
