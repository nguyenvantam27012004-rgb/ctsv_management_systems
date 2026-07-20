package com.ctsv.backend.repository;

import com.ctsv.backend.entity.AcademicYear;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SchoolAcademicYearRepository extends JpaRepository<AcademicYear, Long> {
    Optional<AcademicYear> findByName(String name);
    List<AcademicYear> findTop10ByOrderByStartYearDesc();
    Optional<AcademicYear> findByStartYear(Integer startYear);
    @Query("SELECT ay FROM AcademicYear ay WHERE ay.startYear = YEAR(CURRENT_DATE)")
    Optional<AcademicYear> findCurrentAcademicYear();
}
