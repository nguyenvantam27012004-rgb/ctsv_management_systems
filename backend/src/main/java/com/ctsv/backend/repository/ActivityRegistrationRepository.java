package com.ctsv.backend.repository;

import com.ctsv.backend.dto.response.RegistrationDetailResponse;
import com.ctsv.backend.entity.ActivityRegistration;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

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
    @Query("SELECT new com.ctsv.backend.dto.response.RegistrationDetailResponse(" +
            "r.id, u.fullName, s.studentCode, u.email, s.classCode, CAST(u.gender AS string), u.birthDate, r.registrationTime, r.attendanceStatus) " +
            "FROM ActivityRegistration r " +
            "JOIN User u ON r.studentId = u.id " +
            "JOIN Student s ON s.user.id = u.id "+
            "WHERE r.activityId = :activityId AND r.studentId IS NOT NULL")
    Page<RegistrationDetailResponse> findDetailsByActivityId(@Param("activityId") Long activityId, Pageable pageable);
}
