package com.ctsv.backend.repository;

import com.ctsv.backend.dto.response.AdminAccommodationResponse;
import com.ctsv.backend.entity.AccommodationHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.Optional;

@Repository
public interface AccommodationHistoryRepository extends JpaRepository<AccommodationHistory, Long> {
    Optional<AccommodationHistory> findByStudentIdAndAcademicYearId(Long studentId, Long academicYearId);
    @Query("SELECT new com.ctsv.backend.dto.response.AdminAccommodationResponse(" +
            "s.studentCode, u.fullName, f.facultyName, c.classCode, ah.type, " +
            "CONCAT(ah.addressDetail, ', ', ah.district, ', ', ah.cityProvince), " +
            "ah.hostName, ah.hostPhone, ah.updatedAt) " +
            "FROM AccommodationHistory ah " +
            "JOIN ah.student s " +
            "JOIN s.user u " +
            "JOIN s.classId c " +
            "JOIN c.faculty f " +
            "JOIN ah.academicYear ay " +
            "WHERE (:facultyId IS NULL OR f.id = :facultyId) " +
            "AND (:classId IS NULL OR c.id = :classId) " +
            "AND (:academicYearId IS NULL OR ay.id = :academicYearId) " +
            "AND (:type IS NULL OR ah.type = :type) " +
            "AND (:keyword IS NULL OR u.fullName LIKE CONCAT('%', :keyword, '%') OR s.studentCode LIKE CONCAT('%', :keyword, '%'))")
    Page<AdminAccommodationResponse> findByFilters(
            @Param("facultyId") Long facultyId,
            @Param("classId") Long classId,
            @Param("academicYearId") Long academicYearId,
            @Param("type") AccommodationHistory.AccommodationType type,
            @Param("keyword") String keyword,
            Pageable pageable);
    Optional<AccommodationHistory> findFirstByStudentIdAndCreatedAtBetween(Long studentId, Timestamp startDate, Timestamp endDate);
}
