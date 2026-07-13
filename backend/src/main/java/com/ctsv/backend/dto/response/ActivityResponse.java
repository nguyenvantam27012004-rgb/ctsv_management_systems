package com.ctsv.backend.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ActivityResponse {
    private Long id;
    private String title;
    private String bannerImage;
    private String location;
    private String activityType;
    private Double pointReward;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime registrationDeadline;
    private Integer maxParticipants;
    private long currentParticipants;
    private long  staffCount;
    private String status;
    private String checkinToken;
    private String semester;
    private Boolean isUnlimited;
    private Long assignedStaffId;
    private String assignedStaffName;
}
