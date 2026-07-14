package com.ctsv.backend.controller;

import com.ctsv.backend.dto.request.AdministrativeSubmitRequest;
import com.ctsv.backend.dto.request.StudentAccommodationRequest;
import com.ctsv.backend.dto.request.StudentUpdateRequest;
import com.ctsv.backend.dto.response.AdministrativeRequestResponse;
import com.ctsv.backend.entity.AccommodationHistory;
import com.ctsv.backend.service.AccommodationHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/student/accommodation")
@RequiredArgsConstructor
public class StudentAccommodationController {
    private final AccommodationHistoryService accommodationService;
    @PostMapping("/update")
    public ResponseEntity<?> updateRequestAccommodation(@RequestBody StudentAccommodationRequest requestDTO,@RequestParam("startYear") int startYear) {
        try {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            accommodationService.studentUpdate(username, requestDTO);
            return ResponseEntity.ok(Map.of("status", "success", "message", "Cập nhật thông tin nơi ở thành công!"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("status", "error", "message", e.getMessage()
            ));
        }
    }
    @GetMapping("/current")
    public ResponseEntity<?> getCurrentDeclaration(java.security.Principal principal, @RequestParam Long academicYearId) {
        try {
            AccommodationHistory history = accommodationService.getStudentCurrentDeclaration(principal.getName(), academicYearId);
            if (history == null) {
                return ResponseEntity.ok(Map.of());
            }
            return ResponseEntity.ok(Map.of("type", history.getType(), "cityProvince", history.getCityProvince(), "district", history.getDistrict(), "addressDetail", history.getAddressDetail(), "hostName", history.getHostName() != null ? history.getHostName() : "", "hostPhone", history.getHostPhone() != null ? history.getHostPhone() : ""
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", e.getMessage()));
        }
    }
    @GetMapping("/period")
    public ResponseEntity<?> getPeriod() {
        try {
            return ResponseEntity.ok(accommodationService.getCurrentPeriod());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("status", "error", "message", e.getMessage()));
        }
    }
}
