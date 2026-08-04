package com.ctsv.backend.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StudentExcelImportRequest {
    private String studentCode;
    private String fullName;
    private String birthDate;
    private String classCode;
    private String faculty;
    private String trainingType;
    private Integer startYear;
}
