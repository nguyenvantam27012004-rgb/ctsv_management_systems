package com.ctsv.backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
@Getter
@Setter
public class StudentCreateRequest {
    @Pattern(regexp="^(DH|CD|LT)\\d{8}$", message = "Mã số sinh viên phải có dạng DH/CD/LT + 8 chữ số")
    private String studentCode;
    @NotBlank
    private String fullName;
    @Email(message = "Sai dinh dang email")
    private String email;
    @Pattern(regexp="^$|0[0-9]{9}", message = "So dien thoai bat dau bang 0 va gom 10 so")
    private String phone;
    private String gender;
    private LocalDate birthDate;

    private Long classId;
    private Long academicYearId;
    private Integer schoolYear;
    private Integer group;
}
