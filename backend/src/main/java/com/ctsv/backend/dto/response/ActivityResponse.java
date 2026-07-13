package com.ctsv.backend.dto.response;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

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
    private List<String> assignedStaffNames;
    private List<Long> assignedStaffIds;
}
