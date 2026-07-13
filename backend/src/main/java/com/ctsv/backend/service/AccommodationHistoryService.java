package com.ctsv.backend.service;

import com.ctsv.backend.dto.request.StudentAccommodationRequest;
import com.ctsv.backend.dto.response.AdminAccommodationResponse;
import com.ctsv.backend.entity.AcademicYear;
import com.ctsv.backend.entity.AccommodationHistory;
import com.ctsv.backend.entity.Student;
import com.ctsv.backend.repository.AccommodationHistoryRepository;
import com.ctsv.backend.repository.SchoolAcademicYearRepository;
import com.ctsv.backend.repository.StudentRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AccommodationHistoryService {
    private final AccommodationHistoryRepository accommodationRepository;
    private final StudentRepository studentRepository;
    private final SchoolAcademicYearRepository schoolAcademicYearRepository;

    @Transactional
    public void studentUpdate(String username, StudentAccommodationRequest request) {
        Student student = studentRepository.findByUserUsername(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin sinh viên có tài khoản: " + username));
        AcademicYear academicYear = schoolAcademicYearRepository.findById(request.getAcademicYearId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin niên khóa hợp lệ"));
        if (academicYear.getStatus() != AcademicYear.AcademicYearStatus.ACTIVE) {
            throw new RuntimeException("Cổng khai báo cư trú của niên khóa này hiện đang đóng hoặc đã kết thúc!");
        }
        LocalDateTime now = LocalDateTime.now();
        int currentMonth = now.getMonthValue();
        if (currentMonth < 6 || currentMonth > 10) {
            throw new RuntimeException("Hệ thống đã khóa! Cổng khai báo nơi ở đầu năm học mới chỉ mở từ Tháng 8 đến hết Tháng 10 hàng năm.");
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
        if ("EXTERNAL".equalsIgnoreCase(request.getType())) {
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
    public Page<AdminAccommodationResponse> getAdminList(Long facultyId, Long classId, Long academicYearId, String type, String keyword, Pageable pageable) {
        return accommodationRepository.findByFilters(facultyId, classId, academicYearId, type, keyword, pageable);
    }
    @Transactional
    public AccommodationHistory getStudentCurrentDeclaration(String username, Long academicYearId) {
        Student student = studentRepository.findByUserUsername(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin sinh viên!"));
        return accommodationRepository.findByStudentIdAndAcademicYearId(student.getId(), academicYearId)
                .orElse(null);
    }
}
