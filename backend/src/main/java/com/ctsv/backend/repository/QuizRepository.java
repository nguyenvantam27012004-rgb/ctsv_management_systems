package com.ctsv.backend.repository;

import com.ctsv.backend.dto.response.QuizResponse;
import com.ctsv.backend.entity.Quiz;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuizRepository extends JpaRepository<Quiz, Long> {
    Page<Quiz> findByDeletedAtIsNull(Pageable pageable);
    Optional<Quiz> findByIdAndDeletedAtIsNull(Long id);

}
