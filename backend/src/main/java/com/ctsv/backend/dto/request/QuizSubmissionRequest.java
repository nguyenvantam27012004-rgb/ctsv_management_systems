package com.ctsv.backend.dto.request;

import lombok.Data;

import java.util.Map;
@Data
public class QuizSubmissionRequest {
    private Long resultId;
    private Map<Long, String> studentAnswers;
}
