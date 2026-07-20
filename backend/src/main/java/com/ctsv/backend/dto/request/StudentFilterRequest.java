package com.ctsv.backend.dto.request;

import lombok.Data;

@Data
public class StudentFilterRequest {
    private Long facultyId;
    private Long classId;
    private Long academicYearId;
    private String academicStatus;
    private Integer schoolYear;
    private String accommodationType;
    private Boolean isDeclared;
    private Long activityId;
    private Boolean isDeficientPoints;
    private Long groupId;
    private Integer month;
    private Integer year;
}
