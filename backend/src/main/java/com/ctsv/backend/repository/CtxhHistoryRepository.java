package com.ctsv.backend.repository;

import com.ctsv.backend.entity.CtxhHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CtxhHistoryRepository extends JpaRepository<CtxhHistory, Long> {

    // 1. Hàm tính tổng TẤT CẢ (Để hiển thị tổng quát nếu cần)
    @Query("SELECT COALESCE(SUM(c.pointsEarned), 0.0) FROM CtxhHistory c WHERE c.student.id = :studentId")
    Double calculateTotalPointsByStudentId(@Param("studentId") Long studentId);

    // 2. HÀM MỚI: Tính tổng theo HỌC KỲ
    @Query("SELECT COALESCE(SUM(c.pointsEarned), 0.0) FROM CtxhHistory c WHERE c.student.id = :studentId AND c.semester = :semesterCode")
    Double calculateTotalPointsBySemester(@Param("studentId") Long studentId, @Param("semesterCode") String semesterCode);
}
