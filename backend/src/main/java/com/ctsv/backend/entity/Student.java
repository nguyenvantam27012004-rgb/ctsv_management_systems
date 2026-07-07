package com.ctsv.backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "students")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "student_code", unique = true, length = 30)
    private String studentCode;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id", nullable = false)
    private SchoolClass classId;

    @ManyToOne
    @JoinColumn(name = "academic_year_id") // Tên cột khóa ngoại trong DB
    private AcademicYear academicYear;

    @Enumerated(EnumType.STRING)
    @Column(name = "academic_status", columnDefinition = "enum('STUDYING','GRADUATED','SUSPENDED','DROPPED_OUT') DEFAULT 'STUDYING'")
    private AcademicStatus academicStatus = AcademicStatus.STUDYING;

    @Column(name = "created_at", insertable = false, updatable = false, columnDefinition = "timestamp DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false, columnDefinition = "timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP")
    private LocalDateTime updatedAt;

    @Column(name = "qr_token", unique = true)
    private String qrToken;

    public enum AcademicStatus {
        STUDYING, GRADUATED, SUSPENDED, DROPPED_OUT
    }

}
