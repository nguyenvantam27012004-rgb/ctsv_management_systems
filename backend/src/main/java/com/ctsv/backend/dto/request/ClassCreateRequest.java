package com.ctsv.backend.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClassCreateRequest {
    private Long facultyId;         // VD: 1 (ID của Khoa CNTT)
    private String educationLevel;  // VD: "D"
    private Integer cohort;         // VD: 23
    private Integer classNumber;
}
