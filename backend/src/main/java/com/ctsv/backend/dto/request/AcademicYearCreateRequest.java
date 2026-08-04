package com.ctsv.backend.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AcademicYearCreateRequest {
    private Integer startYear;
    private String status;
}
