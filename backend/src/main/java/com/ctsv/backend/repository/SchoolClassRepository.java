package com.ctsv.backend.repository;

import com.ctsv.backend.entity.Faculty;
import com.ctsv.backend.entity.SchoolClass;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface SchoolClassRepository extends JpaRepository<SchoolClass,Long> {
    boolean existsById(Long classId);
    boolean existsByFaculty(Faculty faculty);
    Optional<SchoolClass> findById(Long id);
    Optional<SchoolClass> findByClassCode(String classcode);
    Page<SchoolClass> findAll(Pageable pageable);
    List<SchoolClass> findByAcademicYear_StartYearIn(List<Integer> startYears);
    List<SchoolClass> findByFacultyId(Long facultyId);
    boolean existsByAcademicYear(String academicYear);
}
