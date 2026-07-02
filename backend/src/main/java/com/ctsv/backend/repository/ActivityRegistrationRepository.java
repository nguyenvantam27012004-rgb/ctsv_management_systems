package com.ctsv.backend.repository;

import com.ctsv.backend.dto.response.MyActivityResponse;
import com.ctsv.backend.dto.response.RegistrationDetailResponse;
import com.ctsv.backend.dto.response.StaffRegistrationResponse;
import com.ctsv.backend.entity.ActivityRegistration;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ActivityRegistrationRepository extends JpaRepository<ActivityRegistration, Long> {
    @Query("SELECT COUNT(ar) FROM ActivityRegistration ar WHERE ar.activity.id = :activityId AND ar.student.id IS NOT NULL")
    long countStudentsByActivityId(@Param("activityId") Long activityId);

    @Query("SELECT COUNT(ar) FROM ActivityRegistration ar WHERE ar.activity.id = :activityId AND (ar.leader.id IS NOT NULL OR ar.member.id IS NOT NULL)")
    long countStaffsByActivityId(@Param("activityId") Long activityId);

    @Query("SELECT COUNT(ar) > 0 FROM ActivityRegistration ar WHERE ar.activity.id = :activityId AND ar.student.id = :studentId")
    boolean existsByActivityIdAndStudentId(@Param("activityId") Long activityId, @Param("studentId") Long studentId);

    @Query("SELECT COUNT(ar) > 0 FROM ActivityRegistration ar " +
            "WHERE ar.activity.id = :activityId AND (ar.leader.id = :staffId OR ar.member.id = :staffId)")
    boolean existsByActivityIdAndStaffId(@Param("activityId") Long activityId, @Param("staffId") Long staffId);

    @Query("SELECT new com.ctsv.backend.dto.response.RegistrationDetailResponse(" +
            "r.id, u.fullName, s.studentCode, u.email, s.classCode, CAST(u.gender AS string), u.birthDate, r.registrationTime, r.attendanceStatus) " +
            "FROM ActivityRegistration r " +
            "JOIN r.student s " +
            "JOIN s.user u " +
            "WHERE r.activity.id = :activityId")
    Page<RegistrationDetailResponse> findDetailsByActivityId(@Param("activityId") Long activityId, Pageable pageable);
    @Query("SELECT new com.ctsv.backend.dto.response.StaffRegistrationResponse(" +
            "r.id, st.id, st.staffCode, u.fullName, u.email, CAST(u.gender AS string), u.birthDate, r.registrationTime, r.attendanceStatus, " +
            "CASE WHEN r.leader.id = st.id THEN true ELSE false END) " +
            "FROM ActivityRegistration r " +
            "JOIN r.member st " +
            "JOIN st.user u " +
            "WHERE r.activity.id = :activityId")
    Page<StaffRegistrationResponse> findStaffDetailsByActivityId(@Param("activityId") Long activityId, Pageable pageable);
    @Query("SELECT new com.ctsv.backend.dto.response.MyActivityResponse(" +
            "ar.activity.id, ar.activity.title, ar.activity.startTime, ar.activity.endTime, ar.activity.location, ar.attendanceStatus) " +
            "FROM ActivityRegistration ar " +
            // ĐỔI ar.memberId THÀNH ar.member.id
            "WHERE ar.member.id = :staffId " +
            "ORDER BY ar.activity.startTime ASC")
    List<MyActivityResponse> findMyActivitiesAsStaff(@Param("staffId") Long staffId);

    @Query("SELECT new com.ctsv.backend.dto.response.MyActivityResponse(" +
            "ar.activity.id, ar.activity.title, ar.activity.startTime, ar.activity.endTime, ar.activity.location, ar.attendanceStatus) " +
            "FROM ActivityRegistration ar " +
            "WHERE ar.student.id = :studentId " +
            "ORDER BY ar.activity.startTime ASC")
    List<MyActivityResponse> findMyActivitiesAsStudent(@Param("studentId") Long studentId);
    // Tìm bản ghi đăng ký của 1 Staff cụ thể trong 1 sự kiện với trạng thái nhất định
    Optional<ActivityRegistration> findByActivityIdAndMemberIdAndAttendanceStatus(
            Long activityId,
            Long memberId,
            ActivityRegistration.AttendanceStatus status
    );
    // Tìm danh sách đăng ký của nhiều Staff trong 1 sự kiện với trạng thái nhất định
    List<ActivityRegistration> findAllByActivityIdAndMemberIdInAndAttendanceStatus(
            Long activityId,
            List<Long> memberIds,
            ActivityRegistration.AttendanceStatus status
    );
    // Tìm bản ghi đăng ký dựa vào ID Sự kiện và QR Token cá nhân của Sinh viên
    Optional<ActivityRegistration> findByActivityIdAndStudentQrToken(Long activityId, String qrToken);
    Optional<ActivityRegistration> findByActivityIdAndStudentStudentCode(Long activityId, String studentCode);
    Optional<ActivityRegistration> findByActivityIdAndMemberIdAndLeaderId(
            Long activityId,
            Long memberId,
            Long leaderId
    );
    boolean existsByActivityIdAndLeaderId(Long activityId, Long leaderId);
}
