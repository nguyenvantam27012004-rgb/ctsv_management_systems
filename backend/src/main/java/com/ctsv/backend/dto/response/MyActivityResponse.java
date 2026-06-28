package com.ctsv.backend.dto.response;

import com.ctsv.backend.entity.ActivityRegistration.AttendanceStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MyActivityResponse {
    private Long activityId;
    private String title;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String location;
    private AttendanceStatus attendanceStatus; // REGISTERED, ATTENDED, ABSENT, CANCELLED
}