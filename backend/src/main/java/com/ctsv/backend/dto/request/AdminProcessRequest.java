package com.ctsv.backend.dto.request;

import lombok.Data;

import java.time.LocalDateTime;
@Data
public class AdminProcessRequest {
    private String status;
    private String adminNote;
    private LocalDateTime dueDate;
    private String signedBy;
}
