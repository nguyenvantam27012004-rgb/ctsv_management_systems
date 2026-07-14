package com.ctsv.backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.sql.Timestamp;

@Entity
@Table(name = "quizzes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Quiz {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private Integer duration; // Thời gian làm bài (phút)

    @Column(nullable = false)
    private Float minScore; // Điểm đạt

    @Column(name = "max_attempts", nullable = false, columnDefinition = "INT DEFAULT 1")
    private Integer maxAttempts = 1;

    @CreationTimestamp
    @Column(updatable = false)
    private Timestamp createdAt;
}
