package com.ctsv.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StudentFilterResponse {
    private Long id;
    private String studentCode;
    private String fullName;
    private LocalDate birthDate;
    private String gender;
    private String classCode;
    private String academicYearName;
    private String accommodationStatus;
    private String accommodationType;
    private String activityTitle;
    private LocalDateTime checkinTime;
    private Double pointsEarned;
    private Double pointsMissing;
    private Long groupId;
}
