package com.ctsv.backend.dto.response;

import lombok.Data;

import java.util.List;
@Data
public class ExamRoomDetailResponse {
    private String title;
    private Integer duration;
    private Long timeLeftSeconds;
    private List<ExamQuestionResponse> questions;
}
