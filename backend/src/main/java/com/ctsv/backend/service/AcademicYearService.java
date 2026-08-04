package com.ctsv.backend.service;

import com.ctsv.backend.dto.request.AcademicYearCreateRequest;
import com.ctsv.backend.entity.AcademicYear;
import com.ctsv.backend.repository.SchoolAcademicYearRepository;
import com.ctsv.backend.repository.SchoolClassRepository;
import jakarta.transaction.Transactional;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AcademicYearService {
    private final SchoolAcademicYearRepository academicYearRepository;
    private final SchoolClassRepository classRepository;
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
        return academicYearRepository.findTop10ByOrderByStartYearDesc();
    }
    @Transactional
    public void updateStatus(Long id, String status) {
        AcademicYear ay = academicYearRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy niên khóa với ID: " + id));

        try {
            AcademicYear.AcademicYearStatus newStatus = AcademicYear.AcademicYearStatus.valueOf(status.toUpperCase().trim());
            ay.setStatus(newStatus);
            academicYearRepository.save(ay);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Trạng thái không hợp lệ! Vui lòng chọn UPCOMING, ACTIVE hoặc CONCLUDED.");
        }
    }
    @Transactional
    public void deleteAcademicYear(Long id) {
        AcademicYear ay = academicYearRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy niên khóa để xóa"));

        boolean hasClasses = classRepository.existsByAcademicYear(ay.getName());
        if (hasClasses) {
            throw new IllegalArgumentException("Không thể xóa! Đã có lớp học thuộc niên khóa " + ay.getName());
        }

        academicYearRepository.delete(ay);
    }

    public AcademicYear getByStartYear(Integer startYear) {
        return academicYearRepository.findByStartYear(startYear)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy niên khóa bắt đầu từ năm " + startYear));
    }
}
