package com.ctsv.backend.repository;

import com.ctsv.backend.entity.StudentDemo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentDemoRepository extends JpaRepository<StudentDemo, Long> {
}
