package com.ctsv.backend.controller;

import com.ctsv.backend.dto.response.ProfileResponse;
import com.ctsv.backend.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/student")
public class StudentController {
    @Autowired
    private StudentService studentService;

    @GetMapping("/profile")
    public ResponseEntity<ProfileResponse> layThongTinCaNhan() {
        ProfileResponse profileResponse = studentService.getStudentProfile();
        return ResponseEntity.ok(profileResponse);
    }
}
