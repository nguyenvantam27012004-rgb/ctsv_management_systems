package com.ctsv.backend.service;

import com.ctsv.backend.dto.request.StudentFilterRequest;
import com.ctsv.backend.entity.*;
import com.ctsv.backend.repository.*;
import com.ctsv.backend.repository.specification.StudentSpecification;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentExportService {
    private final StudentRepository studentRepository;
    private final CtxhHistoryRepository ctxhHistoryRepository;
    private final AccommodationHistoryRepository accommodationHistoryRepository;
    private final ActivityRegistrationRepository activityRegistrationRepository;
    private final StudentGroupHistoryRepository studentGroupHistoryRepository;
    private final AccommodationPeriodRepository accommodationPeriodRepository;
    @Transactional
    public ByteArrayInputStream exportStudentsToExcel(StudentFilterRequest filter) throws IOException {
        AccommodationPeriod latestPeriod = accommodationPeriodRepository.findTopByOrderByIdDesc().orElse(null);// lấy đơt khai báo gần nhất
        Specification<Student> spec = StudentSpecification.getStudentsByFilters(filter, latestPeriod);
        List<Student> students = studentRepository.findAll(spec);
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Báo cáo");
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);

            // Thiết lập Style cho ô dữ liệu
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);

            //TỰ ĐỘNG KHỞI TẠO TIÊU ĐỀ CỘT ĐỘNG
            List<String> headers = new ArrayList<>(List.of("STT", "MSSV", "Họ và tên", "Ngày sinh", "Lớp học"));

            if (filter.getFacultyId() != null || filter.getClassId() != null || filter.getGroupId() != null) {
                headers.add("Nhóm");
            }

            if (filter.getAccommodationType() != null || filter.getIsDeclared() != null) {
                headers.add("Tình trạng cư trú");
                headers.add("Hình thức");
            }
            if (filter.getActivityId() != null) {
                headers.add("Khoa");
                headers.add("Thời gian tham gia");
                headers.add("Số ngày CTXH được tính");
            }
            if (filter.getActivityId() == null && Boolean.TRUE.equals(filter.getIsDeficientPoints())) {
                headers.add("Tổng số ngày tích lũy");
                headers.add("Số ngày còn thiếu");
            }
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.size(); i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers.get(i));
                cell.setCellStyle(headerStyle);
            }
            //ĐỔ DỮ LIỆU ĐỘNG VÀO TỪNG DÒNG
            int rowIdx = 1;
            for (Student student : students) {
                Row row = sheet.createRow(rowIdx++);
                int cellIdx = 0;

                // Các cột dữ liệu cơ bản luôn hiển thị
                row.createCell(cellIdx++).setCellValue(rowIdx - 1);
                row.createCell(cellIdx++).setCellValue(student.getStudentCode());
                row.createCell(cellIdx++).setCellValue(student.getUser() != null ? student.getUser().getFullName() : "---");
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                String birthDateStr = "---";
                if (student.getUser() != null && student.getUser().getBirthDate() != null) {
                    birthDateStr = student.getUser().getBirthDate().format(formatter);
                }
                row.createCell(cellIdx++).setCellValue(birthDateStr);
                row.createCell(cellIdx++).setCellValue(student.getClassId() != null ? student.getClassId().getClassCode() : "---");

                if (filter.getFacultyId() != null || filter.getClassId() != null || filter.getGroupId() != null || filter.getAcademicYearId() != null) {
                    row.createCell(cellIdx++).setCellValue(student.getClassId() != null && student.getClassId().getFaculty() != null ? student.getClassId().getFaculty().getFacultyName() : "---");
                    row.createCell(cellIdx++).setCellValue(student.getAcademicYear() != null ? student.getAcademicYear().getName() : "---");
                }

                Integer targetYear = filter.getSchoolYear();
                if (targetYear == null) {
                    targetYear = Year.now().getValue();
                }
                if (filter.getFacultyId() != null || filter.getClassId() != null || filter.getGroupId() != null) {
                    StudentGroupHistory groupHistory = studentGroupHistoryRepository
                            .findByStudentIdAndSchoolYear(student.getId(), targetYear)
                            .orElse(null);
                    String groupName = "Chưa phân loại";
                    if (groupHistory != null && groupHistory.getGroup() != null) {
                        int groupId = groupHistory.getGroup();
                        if (groupId == 1) groupName = "Đầu khóa";
                        else if (groupId == 2) groupName = "Giữa khóa";
                        else if (groupId == 3) groupName = "Cuối khóa";
                    }
                    row.createCell(cellIdx++).setCellValue(groupName);
                }
                if (filter.getAccommodationType() != null || filter.getIsDeclared() != null) {
                    Timestamp start = Timestamp.valueOf(latestPeriod.getStartDate());
                    Timestamp end = Timestamp.valueOf(latestPeriod.getEndDate());
                    AccommodationHistory acc = accommodationHistoryRepository
                            .findFirstByStudentIdAndCreatedAtBetween(student.getId(), start, end).orElse(null);
                    String label ="---";
                    if (acc != null && acc.getType() != null ) {
                        if(acc.getType().name().equals("INTERNAL")){
                            label="Nội Trú";
                        }else if (acc.getType().name().equals("EXTERNAL")){
                            label="Ngoại Trú";
                        }
                    }
                    row.createCell(cellIdx++).setCellValue(acc != null ? "Đã khai báo" : "Chưa khai báo");
                    row.createCell(cellIdx++).setCellValue(label);
                }
                List<CtxhHistory> ctxhList = ctxhHistoryRepository.findAllByStudentIdOrderByCreatedAtDesc(student.getId());
                double totalPointsFiltered = ctxhList.stream()
                        .filter(h -> {
                            boolean matchActivity = (filter.getActivityId() == null ||
                                    (h.getActivity() != null && h.getActivity().getId().equals(filter.getActivityId())));
                            boolean matchMonth = true;
                            boolean matchYear = true;
                            if (h.getCreatedAt() != null) {
                                LocalDate ldt = h.getCreatedAt().toLocalDate();
                                matchMonth = (filter.getMonth() == null || ldt.getMonthValue() == filter.getMonth());
                                matchYear = (filter.getYear() == null || ldt.getYear() == filter.getYear());
                            }
                            return matchActivity && matchMonth && matchYear;
                        })
                        .mapToDouble(CtxhHistory::getPointsEarned)
                        .sum();
                if (filter.getActivityId() != null) {
                    row.createCell(cellIdx++).setCellValue(student.getClassId() != null && student.getClassId().getFaculty() != null
                            ? student.getClassId().getFaculty().getFacultyName() : "---");
                    CtxhHistory specificActivityHistory = ctxhList.stream()
                            .filter(h -> h.getActivity() != null && h.getActivity().getId().equals(filter.getActivityId()))
                            .findFirst().orElse(null);
                    row.createCell(cellIdx++).setCellValue(specificActivityHistory != null && specificActivityHistory.getCreatedAt() != null
                            ? specificActivityHistory.getCreatedAt().toLocalDate().toString() : "---");
                    double pointsEarned = (specificActivityHistory != null) ? specificActivityHistory.getPointsEarned() : 0.0;
                    row.createCell(cellIdx++).setCellValue(pointsEarned);
                }
                if (filter.getActivityId() == null && Boolean.TRUE.equals(filter.getIsDeficientPoints())) {
                    row.createCell(cellIdx++).setCellValue(totalPointsFiltered + " ngày");
                    double missingPoints = Math.max(0.0, 10.0 - totalPointsFiltered);
                    if (missingPoints > 0) {
                        row.createCell(cellIdx++).setCellValue("Thiếu " + missingPoints + " ngày");
                    } else {
                        row.createCell(cellIdx++).setCellValue("Đủ chỉ tiêu");
                    }
                }
                // Set viền cho toàn bộ ô trong dòng
                for(int k = 0; k < cellIdx; k++) {
                    Cell cell = row.getCell(k);
                    if(cell != null) cell.setCellStyle(dataStyle);
                }

            }

            // Tự động giãn rộng cột
            for (int i = 0; i < headers.size(); i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());
        }
    }
}
