package com.ctsv.backend.dto.request;

import lombok.Data;

import java.time.LocalDateTime;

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
    private Integer maxStaffParticipants;
}
