package com.ctsv.backend.repository;

import com.ctsv.backend.dto.response.MyActivityResponse;
import com.ctsv.backend.dto.response.RegistrationDetailResponse;
import com.ctsv.backend.entity.ActivityRegistration;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ActivityRegistrationRepository extends JpaRepository<ActivityRegistration, Long> {
    @Query("SELECT COUNT(ar) FROM ActivityRegistration ar WHERE ar.activity.id = :activityId AND ar.student.id IS NOT NULL")
    long countStudentsByActivityId(@Param("activityId") Long activityId);

    @Query("SELECT COUNT(ar) > 0 FROM ActivityRegistration ar WHERE ar.activity.id = :activityId AND ar.student.id = :studentId")
    boolean existsByActivityIdAndStudentId(@Param("activityId") Long activityId, @Param("studentId") Long studentId);

    @Query("SELECT new com.ctsv.backend.dto.response.RegistrationDetailResponse(" +
            "r.id, u.fullName, s.studentCode, u.email, CAST(u.gender AS string), u.birthDate, r.registrationTime, r.attendanceStatus) " +
            "FROM ActivityRegistration r " +
            "JOIN r.student s " +
            "JOIN s.user u " +
            "WHERE r.activity.id = :activityId")
    Page<RegistrationDetailResponse> findDetailsByActivityId(@Param("activityId") Long activityId, Pageable pageable);
    @Query("SELECT new com.ctsv.backend.dto.response.MyActivityResponse(" +
            "ar.activity.id, ar.activity.title, ar.activity.startTime, ar.activity.endTime, ar.activity.location, ar.attendanceStatus) " +
            "FROM ActivityRegistration ar " +
            "WHERE ar.student.id = :studentId " +
            "ORDER BY ar.activity.startTime ASC")
    List<MyActivityResponse> findMyActivitiesAsStudent(@Param("studentId") Long studentId);
    Optional<ActivityRegistration> findByActivityIdAndStudentQrToken(Long activityId, String qrToken);
    Optional<ActivityRegistration> findByActivityIdAndStudentStudentCode(Long activityId, String studentCode);
    List<ActivityRegistration> findByActivityIdAndAttendanceStatus(Long activityId, ActivityRegistration.AttendanceStatus status);
    @Modifying
    @Transactional
    @Query("UPDATE ActivityRegistration r SET r.attendanceStatus = 'ABSENT' " +
            "WHERE r.activity.id = :activityId AND r.attendanceStatus = 'REGISTERED'")
    int updateStatusToAbsentForActivity(@Param("activityId") Long activityId);
}
