package com.ctsv.backend.controller;

import com.ctsv.backend.dto.request.ClassCreateRequest;
import com.ctsv.backend.entity.SchoolClass;
import com.ctsv.backend.repository.SchoolClassRepository;
import com.ctsv.backend.service.SchoolClassService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/classes")
@RequiredArgsConstructor
public class AdminClassController {
    private final SchoolClassService classService;
    private final SchoolClassRepository classRepository;
    private Map<String, String> createErrorBody(String message) {
        Map<String, String> errorMap = new HashMap<>();
        errorMap.put("status", "error");
        errorMap.put("message", message);
        return errorMap;
    }
    @PostMapping("/create")
    public ResponseEntity<?> createClasses(@RequestBody ClassCreateRequest request){
        try {
            classService.createClass(request);

            return ResponseEntity.ok(Map.of("status", "success", "message", "Tạo lớp thành công!"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(createErrorBody(e.getMessage()));
        }
    }
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteClasses(@PathVariable Long id){
        try {
            classService.deleteClasses(id);
            return ResponseEntity.ok(Map.of("status", "success", "message", "Xóa lớp thành công!"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(createErrorBody(e.getMessage()));
        }
    }
    @GetMapping
    public ResponseEntity<Page<SchoolClass>> getAllClasses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(classService.getAllClasses(page, size));
    }
    @GetMapping("/bystartyears")
    public ResponseEntity<List<SchoolClass>> getClassesByStartYears(@RequestParam List<Integer> startYears) {
        List<SchoolClass> classes = classService.getClassesByStartYears(startYears);
        return ResponseEntity.ok(classes);
    }
    @GetMapping("/by-faculty")
    public ResponseEntity<?> getClassesByFaculty(@RequestParam Long facultyId) {
        return ResponseEntity.ok(classRepository.findByFacultyId(facultyId));
    }
}
