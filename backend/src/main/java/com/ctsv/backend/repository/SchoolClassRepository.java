package com.ctsv.backend.repository;

import com.ctsv.backend.entity.SchoolClass;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SchoolClassRepository extends JpaRepository<SchoolClass,Long> {
    boolean existsByClassCode(String classCode);
}
