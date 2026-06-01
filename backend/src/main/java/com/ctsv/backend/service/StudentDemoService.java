package com.ctsv.backend.service;

import com.ctsv.backend.dto.request.StudentDemoCreateRequest;
import com.ctsv.backend.dto.request.StudentDemoUpdateRequest;
import com.ctsv.backend.entity.StudentDemo;
import com.ctsv.backend.repository.StudentDemoRepository;
import jakarta.transaction.Transactional;
import java.io.IOException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StudentDemoService {
    private final StudentDemoRepository repository;
    private final FileUploadService fileUploadService;

    public StudentDemoService(
            StudentDemoRepository repository,
            FileUploadService fileUploadService
    ) {
        this.repository = repository;
        this.fileUploadService = fileUploadService;
    }

    public List<StudentDemo> getAllStudents() {
        return repository.findAll();
    }

    public StudentDemo getStudentById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Khong tim thay sinh vien voi ID: " + id
                ));
    }

    public StudentDemo createStudent(StudentDemoCreateRequest request) {
        StudentDemo student = StudentDemo.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .build();

        return repository.save(student);
    }

    public StudentDemo updateStudent(Long id, StudentDemoUpdateRequest request) {
        StudentDemo existingStudent = getStudentById(id);

        if (request.getName() != null) {
            existingStudent.setName(request.getName());
        }
        if (request.getEmail() != null) {
            existingStudent.setEmail(request.getEmail());
        }
        if (request.getPhone() != null) {
            existingStudent.setPhone(request.getPhone());
        }

        return repository.save(existingStudent);
    }

    @Transactional
    public StudentDemo uploadAvatar(Long id, MultipartFile file) throws IOException {
        StudentDemo student = getStudentById(id);
        String targetFileName = "avatar_" + id;
        String savedFileName = fileUploadService.storeFile(file, targetFileName);
        student.setAvatar(savedFileName);
        return repository.save(student);
    }

    @Transactional
    public void deleteStudent(Long id) {
        StudentDemo student = getStudentById(id);
        if (student.getAvatar() != null) {
            fileUploadService.deleteFile(student.getAvatar());
        }
        repository.delete(student);
    }
}
