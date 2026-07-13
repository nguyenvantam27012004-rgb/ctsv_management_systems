package com.ctsv.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "student_group_histories", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"student_id", "school_year"})
})
@Getter
@Setter
public class StudentGroupHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "school_year", nullable = false)
    private Integer schoolYear;

    @Enumerated(EnumType.STRING)
    @Column(name = "academic_status", columnDefinition = "enum('STUDYING','GRADUATED','SUSPENDED','DROPPED_OUT') DEFAULT 'STUDYING'")
    private AcademicStatus academicStatus = AcademicStatus.STUDYING;

    @Column(name = "`group` ") // Dùng backtick vì group trùng từ khóa SQL
    private Integer group;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    public enum AcademicStatus {
      STUDYING,GRADUATED,SUSPENDED,DROPPED_OUT;
    }
}