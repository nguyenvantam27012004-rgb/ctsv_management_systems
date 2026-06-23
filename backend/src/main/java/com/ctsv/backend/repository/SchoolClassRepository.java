package com.ctsv.backend.repository;

import com.ctsv.backend.entity.SchoolClass;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SchoolClassRepository extends JpaRepository<SchoolClass,Long> {
    boolean existsByClassCode(String classCode);

    Optional<SchoolClass> findByClassCode(String classcode);
}
