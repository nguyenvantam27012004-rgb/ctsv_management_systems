package com.ctsv.backend.dto.response;

import lombok.Data;

import java.util.List;
@Data
public class ExamQuestionResponse {
    private Long id;
    private String questionText;
    private List<ExamOptionResponse> options;
}
