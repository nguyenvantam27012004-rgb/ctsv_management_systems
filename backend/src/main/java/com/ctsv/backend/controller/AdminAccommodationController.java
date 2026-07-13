package com.ctsv.backend.controller;

import com.ctsv.backend.dto.response.AdminAccommodationResponse;
import com.ctsv.backend.service.AccommodationHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/accommodation")
@RequiredArgsConstructor
public class AdminAccommodationController {
    private final AccommodationHistoryService accommodationService;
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
}
