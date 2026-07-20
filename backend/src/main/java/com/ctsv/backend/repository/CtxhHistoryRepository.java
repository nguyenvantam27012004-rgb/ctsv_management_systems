package com.ctsv.backend.repository;

import com.ctsv.backend.entity.CtxhHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CtxhHistoryRepository extends JpaRepository<CtxhHistory, Long> {


    @Query("SELECT COALESCE(SUM(c.pointsEarned), 0.0) FROM CtxhHistory c WHERE c.student.id = :studentId")
    Double calculateTotalPointsByStudentId(@Param("studentId") Long studentId);

    @Query("SELECT COALESCE(SUM(c.pointsEarned), 0.0) FROM CtxhHistory c WHERE c.student.id = :studentId AND c.semester = :semesterCode")
    Double calculateTotalPointsBySemester(@Param("studentId") Long studentId, @Param("semesterCode") String semesterCode);
    List<CtxhHistory> findAllByStudentIdOrderByCreatedAtDesc(Long studentId);
    boolean existsByStudentIdAndActivityId(Long studentId, Long activityId);
}
