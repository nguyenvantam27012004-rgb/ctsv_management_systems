package com.ctsv.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StudentSearchResponse {
    private Long id;
    private String fullName;
    private String studentCode;
    private String classCode;
}
