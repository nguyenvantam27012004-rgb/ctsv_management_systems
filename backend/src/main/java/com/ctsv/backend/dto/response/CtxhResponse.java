package com.ctsv.backend.dto.response;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
public class CtxhResponse {
    private Double totalPoints; // Tổng toàn khóa
    private Map<String, Double> pointsBySemester;
    private List<HistoryDetail> historyDetails;

    @Data
    public static class HistoryDetail {
        private String activityTitle;
        private Double pointsEarned;
        private String semester;
        private String reason;
        private LocalDateTime checkinTime;
    }
}
