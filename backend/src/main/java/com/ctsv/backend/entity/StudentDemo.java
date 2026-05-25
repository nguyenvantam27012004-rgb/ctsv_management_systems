package com.ctsv.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "students_demo")
public class StudentDemo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Ten sinh vien khong duoc de trong")
    @Column(name = "name_student", length = 100)
    private String name;

    @NotBlank(message = "Email khong duoc de trong")
    @Email(message = "Sai dinh dang email")
    @Column(length = 150)
    private String email;

    @Pattern(regexp = "0[0-9]{9}", message = "So dien thoai bat dau bang 0 va gom 10 so")
    @Column(length = 15)
    private String phone;

    @Column(length = 200)
    private String avatar;
}
