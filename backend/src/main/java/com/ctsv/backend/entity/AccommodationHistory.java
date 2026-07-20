package com.ctsv.backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;

@Data
@Entity
@Table(name = "accommodation_histories")
@AllArgsConstructor
@NoArgsConstructor
public class AccommodationHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "academic_year_id", nullable = false)
    private AcademicYear academicYear;

    @Column(name = "type", nullable = false)
    @Enumerated(EnumType.STRING)
    private AccommodationType type;

    @Column(name = "city_province", nullable = false, length = 100)
    private String cityProvince;

    @Column(name = "district", nullable = false, length = 100)
    private String district;

    @Column(name = "address_detail", nullable = false, length = 255)
    private String addressDetail;

    @Column(name = "host_name", length = 100)
    private String hostName;

    @Column(name = "host_phone", length = 15)
    private String hostPhone;

    @Column(name = "created_at", updatable = false)
    private Timestamp createdAt;

    @Column(name = "updated_at")
    private Timestamp updatedAt;

    public enum AccommodationType {
        INTERNAL,
        EXTERNAL
    }
}
