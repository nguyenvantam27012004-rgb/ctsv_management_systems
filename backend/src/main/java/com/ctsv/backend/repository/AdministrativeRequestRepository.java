package com.ctsv.backend.repository;

import com.ctsv.backend.entity.AdministrativeRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface AdministrativeRequestRepository extends JpaRepository<AdministrativeRequest, Long> {
    @Query("SELECT r FROM AdministrativeRequest r WHERE r.student.id = :studentId AND r.isDeleted = false")
    Page<AdministrativeRequest> findByStudentIdActive(@Param("studentId") Long studentId, Pageable pageable);
    @Query("SELECT r FROM AdministrativeRequest r WHERE r.id = :id AND r.student.id = :studentId AND r.isDeleted = false")
    Optional<AdministrativeRequest> findByIdAndStudentIdActive(@Param("id") Long id, @Param("studentId") Long studentId);
    @Query("SELECT r FROM AdministrativeRequest r WHERE r.isDeleted = false")
    Page<AdministrativeRequest> findAllActive(Pageable pageable);
    @Query("SELECT r FROM AdministrativeRequest r WHERE r.status = :status AND r.isDeleted = false")
    Page<AdministrativeRequest> findByStatusActive(@Param("status") AdministrativeRequest.RequestStatus status, Pageable pageable);
    @Query("SELECT r FROM AdministrativeRequest r WHERE r.id = :id AND r.isDeleted = false")
    Optional<AdministrativeRequest> findByIdActive(@Param("id") Long id);
    @Query("SELECT COUNT(r) FROM AdministrativeRequest r " + "WHERE r.student.id = :studentId " +
            "AND r.requestType.id = :typeId " + "AND r.createdAt >= :startOfSemester " +
            "AND r.isDeleted = false " + "AND r.status != 'REJECTED'")
    long countRequestsInCurrentSemester(@Param("studentId") Long studentId,
                                        @Param("typeId") Long typeId,
                                        @Param("startOfSemester") LocalDateTime startOfSemester);
    @Query("SELECT COUNT(r) FROM AdministrativeRequest r WHERE r.status = 'PENDING' AND r.isDeleted = false")
    long countPendingRequests();
}
