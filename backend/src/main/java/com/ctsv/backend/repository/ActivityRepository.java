package com.ctsv.backend.repository;

import com.ctsv.backend.dto.response.ActivityMonthYearResponse;
import com.ctsv.backend.entity.Activity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ActivityRepository extends JpaRepository<Activity, Long> {
    @Query("SELECT a FROM Activity a WHERE a.status != :status " +
            "AND (:keyword IS NULL OR LOWER(a.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(a.location) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(a.activityType) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Activity> searchActivities(@Param("status") Activity.ActivityStatus status,
                                    @Param("keyword") String keyword,
                                    Pageable pageable);
    Page<Activity> findByStatusNot(Activity.ActivityStatus status, Pageable pageable);
    @Query("SELECT DISTINCT a FROM Activity a " +
            "JOIN FETCH a.assignedAssistants s " +
            "WHERE s.id = :studentId")
    Page<Activity> findByAssignedAssistants_Id(@Param("studentId") Long studentId, Pageable pageable);
    List<Activity> findAllByEndTimeBeforeAndStatusNotIn(LocalDateTime time, List<Activity.ActivityStatus> statuses);
    @Query("SELECT new com.ctsv.backend.dto.response.ActivityMonthYearResponse(a.id, a.title) " +
            "FROM Activity a " +
            "WHERE MONTH(a.startTime) = :month AND YEAR(a.startTime) = :year")
    List<ActivityMonthYearResponse> findByMonthAndYear(@Param("month") Integer month, @Param("year") Integer year);
}
