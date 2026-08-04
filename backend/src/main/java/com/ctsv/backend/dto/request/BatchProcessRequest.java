package com.ctsv.backend.dto.request;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class BatchProcessRequest {
    private List<Long> requestIds;
    private String status;
    private String adminNote;
    private LocalDateTime dueDate;
    private String signedBy;
}
