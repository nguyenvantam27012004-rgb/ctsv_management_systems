package com.ctsv.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ExamOptionResponse {
    private String key;
    private String optionText;
}
