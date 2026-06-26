package com.ctsv.backend.repository;

import com.ctsv.backend.entity.ActivityRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ActivityRegistrationRepository extends JpaRepository<ActivityRegistration, Long> {
    @Query("SELECT COUNT(ar) FROM ActivityRegistration ar WHERE ar.activityId = :activityId AND ar.studentId IS NOT NULL")
    long countStudentsByActivityId(@Param("activityId") Long activityId);
    @Query("SELECT COUNT(ar) FROM ActivityRegistration ar WHERE ar.activityId = :activityId AND (ar.leaderId IS NOT NULL OR ar.memberId IS NOT NULL)")
    long countStaffsByActivityId(@Param("activityId") Long activityId);
    @Query("SELECT COUNT(ar) > 0 FROM ActivityRegistration ar WHERE ar.activityId = :activityId AND (ar.studentId = :studentId)")
    boolean existsByActivityIdAndStudentId(Long activityId, Long studentId);
    @Query("SELECT COUNT(ar) > 0 FROM ActivityRegistration ar " +
            "WHERE ar.activityId = :activityId AND (ar.leaderId = :staffId OR ar.memberId = :staffId)")
    boolean existsByActivityIdAndStaffId(@Param("activityId") Long activityId, @Param("staffId") Long staffId);
}
