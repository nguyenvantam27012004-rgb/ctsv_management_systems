package com.ctsv.backend.dto.response;

import com.ctsv.backend.entity.Notification;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class NotificationResponse {
    private Long id;
    private String title;
    private String summary;
    private String content;
    //JsonProperty là để đồng nhất khi mình khai báo đây là không có _ thì bên frontend có _ cũng không bị xung đột với nhau
    @JsonProperty("thumbnail_url")
    private String thumbnailUrl;
    private Notification.Status status;
    @JsonProperty("created_at")
    private LocalDateTime createdAt;
    private String createdByFullname;
}
