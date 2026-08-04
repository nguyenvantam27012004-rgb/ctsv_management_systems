package com.ctsv.backend.dto.request;

import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ActivityRequest {
    private String title;
    private String bannerImage;
    private String location;
    private String activityType;
    private Double pointReward;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime registrationDeadline;
    private Integer maxParticipants;
    @Pattern(regexp = "^HK[1-3]_\\d{4}_\\d{4}$", message = " định dạng quy định  HK1_2025_2026)")
    private String semester;
    private Boolean isUnlimited = false;
    private List<Long> assignedAssistantIds;
}
