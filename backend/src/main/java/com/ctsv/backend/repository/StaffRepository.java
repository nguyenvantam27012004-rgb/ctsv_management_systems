package com.ctsv.backend.repository;

import com.ctsv.backend.entity.Staff;
import com.ctsv.backend.entity.Student;
import com.ctsv.backend.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StaffRepository extends JpaRepository<Staff,Long> {
    boolean existsByStudentId(String studentId);
    @Query("SELECT MAX(s.staffCode) FROM Staff s WHERE s.staffCode LIKE :prefix")
    String findMaxStaffCodeByPrefix(@Param("prefix") String prefix);
    @Query("SELECT s FROM Staff s JOIN FETCH s.user u WHERE u.status = 'ACTIVE' AND u.deletedAt IS NULL")
    Page<Staff> findAllActiveStaff(Pageable pageable);
    Optional<Staff> findByUser_Id(Long userId);
    @Query("SELECT s FROM Staff s LEFT JOIN FETCH s.user")
    List<Staff> findAllWithUser();
}
