package com.ctsv.backend.dto.request;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class QuestionRequest {
    private Long topicId;
    private String questionText;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private String correctKey;
}
