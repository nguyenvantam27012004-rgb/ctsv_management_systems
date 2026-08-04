package com.ctsv.backend.service;

import com.ctsv.backend.dto.request.FacultyRequest;
import com.ctsv.backend.entity.Faculty;
import com.ctsv.backend.repository.FacultyRepository;
import com.ctsv.backend.repository.SchoolClassRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FacultyService {
    private final FacultyRepository facultyRepository;
    private final SchoolClassRepository classRepository;
    public Faculty create(FacultyRequest request){
        if (facultyRepository.existsByFacultyCode(request.getFacultyCode())){
            throw  new IllegalArgumentException("Mã khoa đã tồn tại");
        }
        Faculty newFaculty=new Faculty();
        newFaculty.setFacultyCode(request.getFacultyCode());
        newFaculty.setFacultyName(request.getFacultyName());
        return facultyRepository.save(newFaculty);
    }
    public void delete(Long id){
        Faculty faculty=facultyRepository.findById(id).orElseThrow(()->new IllegalArgumentException("Không ìm thấy khoa cần xóa"));
        if (classRepository.existsByFaculty(faculty)){
            throw  new IllegalArgumentException("Vẫn còn tồn tại lớp trong khoa.Không thể xóa.");
        }
        facultyRepository.delete(faculty);
    }
    public Faculty update(Long id, FacultyRequest request) {
        Faculty faculty = facultyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy khoa cần cập nhật"));

        if (!faculty.getFacultyCode().equals(request.getFacultyCode())) {
            if (facultyRepository.existsByFacultyCode(request.getFacultyCode())) {
                throw new IllegalArgumentException("Mã khoa mới đã tồn tại");
            }
        }
        faculty.setFacultyCode(request.getFacultyCode());
        faculty.setFacultyName(request.getFacultyName());
        return facultyRepository.save(faculty);
    }
    public Page<Faculty> getAllFaculty(int page, int size){
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        return facultyRepository.findAll(pageable);
    }
}
