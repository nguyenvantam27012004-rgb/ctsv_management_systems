package com.ctsv.backend.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "activity_registrations")
@Data
public class ActivityRegistration {
    public enum AttendanceStatus {
        REGISTERED, ATTENDED, ABSENT, CANCELLED
    }
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "leader_id", nullable = false)
    private Long leaderId;

    @Column(name = "member_id", nullable = false)
    private Long memberId;

    @Column(name = "activity_id", nullable = false)
    private Long activityId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "registration_time")
    private LocalDateTime registrationTime;

    @Column(name = "checkin_time")
    private LocalDateTime checkinTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "attendance_status")
    private AttendanceStatus attendanceStatus = AttendanceStatus.REGISTERED; // Sử dụng Inner Enum ở đây

    @Column(name = "note", columnDefinition = "TEXT")
    private String note;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.registrationTime = LocalDateTime.now();
        this.createdAt = LocalDateTime.now();
    }
}
