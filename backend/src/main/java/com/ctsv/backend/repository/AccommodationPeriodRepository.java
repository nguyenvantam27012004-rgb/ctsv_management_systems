package com.ctsv.backend.repository;

import com.ctsv.backend.entity.AccommodationPeriod;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccommodationPeriodRepository extends JpaRepository<AccommodationPeriod, Long> {
    Optional<AccommodationPeriod> findTopByOrderByIdDesc();
}
