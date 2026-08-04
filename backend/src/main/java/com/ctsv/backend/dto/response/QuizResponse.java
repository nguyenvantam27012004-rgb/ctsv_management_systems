package com.ctsv.backend.dto.response;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
@Data
public class QuizResponse {
    private Long id;
    private String title;
    private String description;
    private Integer duration;
    private Float minScore;
    private Integer maxAttempts;
    private Integer targetGroup;
    private LocalDateTime startTime;    // TG bắt đầu
    private LocalDateTime endTime;
    private List<Long> questionIds;
    private Integer schoolYear;
    private List<Long> classIds;
    private Boolean allowOthersInGroup = false;
}
