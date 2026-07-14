package com.ctsv.backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
@Entity
@Table(name = "quiz_assignment")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class QuizAssignment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Khóa ngoại trỏ đến đề thi
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_id", nullable = false)
    private Quiz quiz;

    // KHÓA NGOẠI TRỎ ĐẾN BẢNG LỚP HỌC
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id", nullable = false)
    private SchoolClass studentClass; // Đổi thành tên Entity lớp học thực tế của bạn

    @Column(name = "target_group", nullable = false)
    private Integer targetGroup;

    @Column(name = "school_year", nullable = false)
    private Integer schoolYear;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;
}
