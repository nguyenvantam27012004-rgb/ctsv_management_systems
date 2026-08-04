package com.ctsv.backend.repository;

import com.ctsv.backend.entity.Faculty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FacultyRepository extends JpaRepository<Faculty,Long> {
    Optional<Faculty> findById(Long id);
    boolean existsByFacultyCode(String facultycode);
//    Page<Faculty> findAll(Pageable pageable);
}
