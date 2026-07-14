package com.ctsv.backend.controller;

import com.ctsv.backend.dto.response.AdminAccommodationResponse;
import com.ctsv.backend.entity.AccommodationPeriod;
import com.ctsv.backend.repository.AccommodationPeriodRepository;
import com.ctsv.backend.service.AccommodationHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/admin/accommodation")
@RequiredArgsConstructor
public class AdminAccommodationController {
    private final AccommodationHistoryService accommodationService;
    private final AccommodationPeriodRepository periodRepository;
    @GetMapping("/list")
    public ResponseEntity<Page<AdminAccommodationResponse>> list(
            @RequestParam(value = "facultyId", required = false) Long facultyId,
            @RequestParam(value = "classId", required = false) Long classId,
            @RequestParam(value = "academicYearId", required = false) Long academicYearId,
            @RequestParam(value = "type", required = false) String type,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("updatedAt").descending());
        Page<AdminAccommodationResponse> resultPage = accommodationService
                .getAdminList(facultyId, classId, academicYearId, type, keyword, pageable);
        return ResponseEntity.ok(resultPage);
    }
    @GetMapping("/period")
    public ResponseEntity<?> getPeriod() {
        return ResponseEntity.ok(periodRepository.findById(1L).orElse(new AccommodationPeriod()));
    }
    @PutMapping("/period/update")
    public ResponseEntity<?> updatePeriod(@RequestBody AccommodationPeriod request) {
        try {
            AccommodationPeriod period = periodRepository.findById(1L).orElse(new AccommodationPeriod());
            period.setId(1L);
            period.setStartDate(request.getStartDate());
            period.setEndDate(request.getEndDate());
            periodRepository.save(period);
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Cập nhật thời hạn khai báo thành công!"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "status", "error",
                    "message", e.getMessage()
            ));
        }
    }
}
