package com.ctsv.backend.service;

import com.ctsv.backend.dto.request.AcademicYearCreateRequest;
import com.ctsv.backend.entity.AcademicYear;
import com.ctsv.backend.repository.SchoolAcademicYearRepository;
import jakarta.transaction.Transactional;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AcademicYearService {
    private final SchoolAcademicYearRepository academicYearRepository;
    @Transactional
    public void createAcademicYear(AcademicYearCreateRequest request) {
        if (request.getStartYear() == null) {
            throw new IllegalArgumentException("Năm bắt đầu không được để trống!");
        }

        int calculatedEndYear = request.getStartYear() + 4;

        String generatedName = request.getStartYear() + " - " + calculatedEndYear;

        if (academicYearRepository.findByName(generatedName).isPresent()) {
            throw new IllegalArgumentException("Niên khóa " + generatedName + " này đã tồn tại!");
        }

        AcademicYear ay = new AcademicYear();
        ay.setName(generatedName);
        ay.setStartYear(request.getStartYear());
        ay.setEndYear(calculatedEndYear);

        if (request.getStatus() != null && !request.getStatus().trim().isEmpty()) {
            try {
                ay.setStatus(AcademicYear.AcademicYearStatus.valueOf(request.getStatus().toUpperCase().trim()));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Trạng thái không hợp lệ! Vui lòng chọn UPCOMING, ACTIVE hoặc CONCLUDED.");
            }
        } else {
            ay.setStatus(AcademicYear.AcademicYearStatus.UPCOMING);
        }

        academicYearRepository.save(ay);
    }
    @Transactional
    public org.springframework.data.domain.Page<AcademicYear> getAllAcademicYears(int page, int size) {
        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(page, size);
        return academicYearRepository.findAll(pageable);
    }
    public List<AcademicYear> getLatest10AcademicYears() {
        // Gọi hàm từ repository để lấy top 10 năm mới nhất
        return academicYearRepository.findTop10ByOrderByStartYearDesc();
    }
}
