package com.ctsv.backend.service;

import com.ctsv.backend.dto.request.StudentAccommodationRequest;
import com.ctsv.backend.dto.response.AdminAccommodationResponse;
import com.ctsv.backend.entity.AcademicYear;
import com.ctsv.backend.entity.AccommodationHistory;
import com.ctsv.backend.entity.AccommodationPeriod;
import com.ctsv.backend.entity.Student;
import com.ctsv.backend.repository.AccommodationHistoryRepository;
import com.ctsv.backend.repository.AccommodationPeriodRepository;
import com.ctsv.backend.repository.SchoolAcademicYearRepository;
import com.ctsv.backend.repository.StudentRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AccommodationHistoryService {
    private final AccommodationHistoryRepository accommodationRepository;
    private final StudentRepository studentRepository;
    private final SchoolAcademicYearRepository schoolAcademicYearRepository;
    private final AccommodationPeriodRepository accommodationPeriodRepository;
    @Transactional
    public void studentUpdate(String username, StudentAccommodationRequest request) {
        Student student = studentRepository.findByUserUsername(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin sinh viên có tài khoản: " + username));
        AcademicYear academicYear = schoolAcademicYearRepository.findById(request.getAcademicYearId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin niên khóa hợp lệ"));
        if (academicYear.getStatus() != AcademicYear.AcademicYearStatus.ACTIVE) {
            throw new RuntimeException("Cổng khai báo cư trú của niên khóa này hiện đang đóng hoặc đã kết thúc!");
        }
        AccommodationPeriod period = accommodationPeriodRepository.findById(1L)
                .orElseThrow(() -> new RuntimeException("Hệ thống chưa thiết lập thời hạn khai báo!"));
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(period.getStartDate()) || now.isAfter(period.getEndDate())) {
            java.time.format.DateTimeFormatter dtf = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
            throw new RuntimeException("Cổng đang khóa! Cổng khai báo nơi ở chỉ mở từ ngày "
                    + period.getStartDate().format(dtf) + " đến hết ngày " + period.getEndDate().format(dtf));
        }
        AccommodationHistory record = accommodationRepository
                .findByStudentIdAndAcademicYearId(student.getId(), academicYear.getId())
                .orElse(new AccommodationHistory());
        record.setStudent(student);
        record.setAcademicYear(academicYear);
        record.setType(request.getType());
        record.setCityProvince(request.getCityProvince());
        record.setDistrict(request.getDistrict());
        record.setAddressDetail(request.getAddressDetail());
        if (AccommodationHistory.AccommodationType.EXTERNAL == request.getType()) {
            record.setHostName(request.getHostName());
            record.setHostPhone(request.getHostPhone());
        } else {
            record.setHostName(null);
            record.setHostPhone(null);
        }
        Timestamp currentTimestamp = new Timestamp(System.currentTimeMillis());
        if (record.getId() == null) {
            record.setCreatedAt(currentTimestamp);
        }
        record.setUpdatedAt(currentTimestamp);
        accommodationRepository.save(record);
    }

    @Transactional
    public Page<AdminAccommodationResponse> getAdminList(Long facultyId, Long classId, Long academicYearId, AccommodationHistory.AccommodationType type, String keyword, Pageable pageable) {
        return accommodationRepository.findByFilters(facultyId, classId, academicYearId, type, keyword, pageable);
    }
    @Transactional
    public AccommodationHistory getStudentCurrentDeclaration(String username, Long academicYearId) {
        Student student = studentRepository.findByUserUsername(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin sinh viên!"));
        return accommodationRepository.findByStudentIdAndAcademicYearId(student.getId(), academicYearId)
                .orElse(null);
    }
    @Transactional
    public AccommodationPeriod getCurrentPeriod() {
        return accommodationPeriodRepository.findById(1L).orElse(null);
    }

    @Transactional
    public AccommodationPeriod getPeriod() {
        return accommodationPeriodRepository.findById(1L).orElse(new AccommodationPeriod());
    }
    @Transactional
    public void updatePeriod(AccommodationPeriod request) {
        AccommodationPeriod period = accommodationPeriodRepository.findById(1L).orElse(new AccommodationPeriod());
        period.setId(1L);
        period.setStartDate(request.getStartDate());
        period.setEndDate(request.getEndDate());
        period.setUpdatedAt(LocalDateTime.now());
        accommodationPeriodRepository.save(period);
    }

}
