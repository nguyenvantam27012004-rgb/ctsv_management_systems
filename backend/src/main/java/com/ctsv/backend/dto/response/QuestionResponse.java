package com.ctsv.backend.dto.response;

import com.ctsv.backend.entity.QuizQuestion;
import lombok.Data;

@Data
public class QuestionResponse {
    private Long id;
    private Long topicId;
    private String topicName;
    private String questionText;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private String correctKey;

}
