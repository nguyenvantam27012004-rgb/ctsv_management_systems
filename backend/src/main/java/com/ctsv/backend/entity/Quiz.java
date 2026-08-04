package com.ctsv.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.sql.Timestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "quizzes")
@Data
public class Quiz {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title")
    private String title;
    @Column(name = "description")
    private String description;
    @Column(name = "duration")
    private Integer duration;

    @Column(name = "min_score")
    private Float minScore; // Điểm đạt

    @Column(name = "max_attempts", nullable = false, columnDefinition = "INT DEFAULT 1")
    private Integer maxAttempts = 1;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
}
