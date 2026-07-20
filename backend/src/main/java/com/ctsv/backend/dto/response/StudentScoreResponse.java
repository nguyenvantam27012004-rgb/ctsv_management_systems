package com.ctsv.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class StudentScoreResponse {
    private String fullName;
    private String quizTitle;
    private Float score;
}
