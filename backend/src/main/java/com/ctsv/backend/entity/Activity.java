package com.ctsv.backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "activities")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Activity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "banner_image", columnDefinition = "TEXT")
    private String bannerImage;

    @Column(name = "location", nullable = false)
    private String location;

    @Column(name = "activity_type", length = 100)
    private String activityType;

    @Column(name = "point_reward")
    private Double pointReward = 0.0;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    @Column(name = "registration_deadline", nullable = false)
    private LocalDateTime registrationDeadline;

    @Column(name = "max_participants")
    private Integer maxParticipants = 0;

    @Column(name = "checkin_token")
    private String checkinToken;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", columnDefinition = "enum('UPCOMING','ONGOING','COMPLETED','CANCELLED'")
    private ActivityStatus status = ActivityStatus.UPCOMING;

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum ActivityStatus {
        UPCOMING,ONGOING,COMPLETED,CANCELLED
    }
    @Column(name = "semester")
    private String semester;

    @Column(name ="is_unlimited")
    private Boolean isUnlimited = false;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "activity_assistants",
            joinColumns = @JoinColumn(name = "activity_id"),
            inverseJoinColumns = @JoinColumn(name = "student_id")
    )
    private List<Student> assignedAssistants = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

}
