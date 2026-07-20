package com.ctsv.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "classes")
@Getter
@Setter
public class SchoolClass {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "class_code")
    private String classCode;
    @Column(name = "class_name")
    private String className;
    @ManyToOne
    @JoinColumn(name = "faculty_id")
    private Faculty faculty;
    @ManyToOne
    @JoinColumn(name = "academic_year_id")
    private AcademicYear academicYear;
    @Column(name = "education_level")
    private String educationLevel;
    @Column(name = "class_number")
    private Integer classNumber;
    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

}
