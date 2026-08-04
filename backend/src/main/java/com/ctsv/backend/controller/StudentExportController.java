package com.ctsv.backend.controller;

import com.ctsv.backend.dto.request.StudentFilterRequest;
import com.ctsv.backend.dto.response.StudentFilterResponse;
import com.ctsv.backend.service.StudentExportService;
import com.ctsv.backend.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("admin/students")
@RequiredArgsConstructor
public class StudentExportController {
    private final StudentService studentService;
    private final StudentExportService exportService;

    @PostMapping("/advanced-search")
    public ResponseEntity<Page<StudentFilterResponse>> searchStudentsBeforeExport(
            @RequestBody StudentFilterRequest filterRequest,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<StudentFilterResponse> data = studentService.searchStudentsAdvanced(filterRequest, page, size);
        return ResponseEntity.ok(data);
    }
    @PostMapping("/export-excel")
    public ResponseEntity<InputStreamResource> exportStudentsExcelAdvanced(@RequestBody StudentFilterRequest filterRequest) {
        try {
            ByteArrayInputStream in = exportService.exportStudentsToExcel(filterRequest);
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String filename = "bao_cao_danh_sach_sv_" + timestamp + ".xlsx";
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(new InputStreamResource(in));
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
