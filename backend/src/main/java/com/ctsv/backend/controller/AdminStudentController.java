package com.ctsv.backend.controller;

import com.ctsv.backend.dto.request.StudentCreateRequest;
import com.ctsv.backend.dto.request.StudentUpdateRequest;
import com.ctsv.backend.dto.response.ProfileResponse;
import com.ctsv.backend.entity.Student;
import com.ctsv.backend.entity.StudentGroupHistory;
import com.ctsv.backend.repository.StudentRepository;
import com.ctsv.backend.service.QRCodeService;
import com.ctsv.backend.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/students")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class AdminStudentController {
    private final StudentService studentService;

    private Map<String, String> createErrorBody(String message) {
        Map<String, String> errorMap = new HashMap<>();
        errorMap.put("status", "error");
        errorMap.put("message", message);
        return errorMap;
    }

    @PostMapping
    public ResponseEntity<?> addStudent(@Valid @RequestBody StudentCreateRequest request){
        try{
            studentService.createStudent(request);
            Map<String, Object> successMap = new HashMap<>();
            successMap.put("status", "success");
            successMap.put("message", "Thêm mới sinh viên thành công!");
            return ResponseEntity.ok(successMap);

        } catch (IllegalArgumentException e) {
        // Bắt lỗi validate (Trùng email, MSSV...)
            return ResponseEntity.badRequest().body(createErrorBody(e.getMessage()));
        } catch (RuntimeException e) {
            // Bắt lỗi hệ thống (Không tìm thấy role...)
            return ResponseEntity.internalServerError().body(createErrorBody(e.getMessage()));
        }
    }
    @PostMapping("/import")
    public ResponseEntity<?> importStudentCsv(@RequestParam("file")MultipartFile file){
        if (file.isEmpty()){
            return ResponseEntity.badRequest().body(createErrorBody("File tải lên trống"));
        }
        if ((!file.getOriginalFilename().endsWith(".xlsx")) &&(!file.getOriginalFilename().endsWith(".xls")) ){
            return ResponseEntity.badRequest().body(createErrorBody("Chỉ hỗ trợ file .xlsx, .xls"));
        }
        try{
            studentService.importStudentFromExcel(file);
            Map<String,Object> success=new HashMap<>();
            success.put("status","success");
            success.put("message", "Nhập danh sách sinh viên thành công.");
            return ResponseEntity.ok(success);
        }catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().body(createErrorBody(e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(createErrorBody(e.getMessage()));
        }
    }
    @GetMapping("/{id}")
    public ResponseEntity<?> getStudentById(@PathVariable("id") Long id){
        try{
            return ResponseEntity.ok(studentService.getStudentDetailById(id));
        } catch (IllegalArgumentException e) {
           return ResponseEntity.badRequest().body(createErrorBody(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateStudent(@Valid @PathVariable("id") Long id,@RequestBody StudentUpdateRequest request){
        try{
            studentService.updateStudent(id,request);
            Map<String, Object> successMap = new HashMap<>();
            successMap.put("status", "success");
            successMap.put("message", "Sửa thông tin sinh viên thành công!");
            return ResponseEntity.ok(successMap);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(createErrorBody(e.getMessage()));
        } catch (RuntimeException e) {
            return  ResponseEntity.internalServerError().body(createErrorBody(e.getMessage()));
        }
    }
    @GetMapping("/search")
    public ResponseEntity<?> searchStudents(@RequestParam(value = "keyword", defaultValue = "") String keyword){
        try{
            List<ProfileResponse> result= studentService.searchStudents(keyword);
            Map<String, Object> successMap = new HashMap<>();
            successMap.put("status", "success");
            successMap.put("data", result);
            return ResponseEntity.ok(successMap);
        }catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(createErrorBody(e.getMessage()));
        }
    }
    @GetMapping
    public ResponseEntity<Page<ProfileResponse>> getAllStudents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<ProfileResponse> studentsPage = studentService.getAllStudents(page, size);
        return ResponseEntity.ok(studentsPage);
    }
    @PutMapping("/{studentCode}/soft-delete")
    public ResponseEntity<?> softDeleteStudent(@PathVariable String studentCode) {
        studentService.softDeleteStudent(studentCode);
        return ResponseEntity.ok().body("{\"message\": \"Xóa sinh viên thành công\"}");
    }
    @PutMapping("/delete-multiple")
    public ResponseEntity<String> deleteMultipleStudents(@RequestBody List<String> studentCodes) {
        if (studentCodes == null || studentCodes.isEmpty()) {
            return ResponseEntity.badRequest().body("Danh sách mã sinh viên không được để trống");
        }
        studentService.softDeleteMultipleStudents(studentCodes);
        return ResponseEntity.ok("Đã xóa thành công các sinh viên đã chọn.");
    }
    @PutMapping("/{userId}/lock")
    public ResponseEntity<?> lockUserAccount(@PathVariable Long userId,@RequestParam(required = false) String reason) {
        String result = studentService.lockUser(userId, reason);
        if ("successResult".equals(result)) {
            return ResponseEntity.ok("Khóa tài khoản và cập nhật trạng thái thành công!");
        } else if ("alreadyLocked".equals(result)) {
            return ResponseEntity.badRequest().body("Tài khoản này đã bị khóa từ trước!");
        } else if ("notfound".equals(result)) {
            return ResponseEntity.badRequest().body("Không tìm thấy sinh viên hoặc tài khoản!");
        } else {
            return ResponseEntity.badRequest().body("Lỗi hệ thống: Không thể khóa tài khoản!");
        }
    }
    @GetMapping("/academic-statuses")
    public ResponseEntity<List<String>> getAcademicStatuses() {
        List<String> statuses = Arrays.stream(StudentGroupHistory.AcademicStatus.values())
                .map(Enum::name)
                .toList();
        return ResponseEntity.ok(statuses);
    }
    @PutMapping("/{userId}/unlock")
    public ResponseEntity<?> unlockUserAccount(@PathVariable Long userId) {
        String result = studentService.unlockUser(userId);
        if ("successResult".equals(result)) {
            return ResponseEntity.ok("Mở khóa tài khoản thành công!");
        } else if ("alreadyActive".equals(result)) {
            return ResponseEntity.badRequest().body("Tài khoản này đang hoạt động bình thường!");
        } else if ("notfound".equals(result)) {
            return ResponseEntity.badRequest().body("Không tìm thấy tài khoản trong hệ thống!");
        } else {
            return ResponseEntity.badRequest().body("Lỗi hệ thống: Không thể mở khóa tài khoản!");
        }
    }

}
