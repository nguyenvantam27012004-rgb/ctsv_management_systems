package com.ctsv.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class AdministrativeRequestResponse {
    private Long id;
    private String studentCode;
    private String studentName;
    private String classCode;
    private String typeCode;
    private String title;
    private String reason;
    private String fileUrl;
    private String status;
    private String adminNote;
    private String processedByName;
    private LocalDateTime processedAt;
    private LocalDateTime dueDate;
    private String signedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
