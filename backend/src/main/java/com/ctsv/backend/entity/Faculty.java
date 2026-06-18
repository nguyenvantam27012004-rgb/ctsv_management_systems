package com.ctsv.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "faculties")
@Getter
@Setter
public class Faculty {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY )
    private  Long id;
    @Column(name = "faculty_code")
    private  String facultyCode;
    @Column(name = "faculty_name")
    private String facultyName;
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
