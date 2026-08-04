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

    @ManyToOne
    @JoinColumn(name = "quiz_id", nullable = false)
    private Quiz quiz;

    @ManyToOne
    @JoinColumn(name = "class_id", nullable = false)
    private SchoolClass studentClass;

    @Column(name = "target_group", nullable = false)
    private Integer targetGroup;

    @Column(name = "school_year", nullable = false)
    private Integer schoolYear;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;
    @Column(name = "allow_others_in_group")
    private Boolean allowOthersInGroup = false;
}
