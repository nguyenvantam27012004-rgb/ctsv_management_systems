package com.ctsv.backend.repository;

import com.ctsv.backend.entity.Activity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ActivityRepository extends JpaRepository<Activity, Long> {
    Page<Activity> findByStatusNot(Activity.ActivityStatus status, Pageable pageable);
    Page<Activity> findByAssignedStaffs_Id(Long staffId, Pageable pageable);
}
