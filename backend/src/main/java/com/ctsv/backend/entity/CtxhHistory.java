package com.ctsv.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "ctxh_history")
public class CtxhHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    // Liên kết với Sự kiện (Có thể null nếu Admin cộng điểm thủ công không qua sự kiện)
    @ManyToOne
    @JoinColumn(name = "activity_id")
    private Activity activity;

    // Số ngày/điểm CTXH nhận được
    @Column(name = "points_earned", nullable = false)
    private Double pointsEarned;

    // Lý do (Ví dụ: "Tham gia sự kiện Mùa hè xanh", "Admin cộng thưởng")
    @Column(columnDefinition = "TEXT")
    private String reason;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "semester")
    private String semester;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}