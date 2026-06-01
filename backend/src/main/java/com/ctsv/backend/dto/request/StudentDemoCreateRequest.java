package com.ctsv.backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StudentDemoCreateRequest {
    @NotBlank(message = "Ten sinh vien khong duoc de trong")
    private String name;

    @NotBlank(message = "Email khong duoc de trong")
    @Email(message = "Sai dinh dang email")
    private String email;

    @Pattern(regexp = "0[0-9]{9}", message = "So dien thoai bat dau bang 0 va gom 10 so")
    private String phone;
}
