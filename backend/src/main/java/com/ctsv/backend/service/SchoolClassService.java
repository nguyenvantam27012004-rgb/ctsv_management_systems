package com.ctsv.backend.service;

import com.ctsv.backend.dto.request.ClassCreateRequest;
import com.ctsv.backend.entity.Faculty;
import com.ctsv.backend.entity.SchoolClass;
import com.ctsv.backend.repository.FacultyRepository;
import com.ctsv.backend.repository.SchoolClassRepository;
import com.ctsv.backend.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SchoolClassService {
    private final SchoolClassRepository classRepository;
    private final FacultyRepository facultyRepository;
    private final StudentRepository studentRepository;
    public SchoolClass createClass(ClassCreateRequest request){
        Faculty faculty=facultyRepository.findById(request.getFacultyId()).orElseThrow(()->new IllegalArgumentException("Không tìm thấy Khoa"));

        int startYear = 2000+request.getCohort();
        int endYear=startYear+4;
        String academicYear= String.format("%d-%d",startYear,endYear);

        String classCode=String.format("%s%d_%s%02d",
                request.getEducationLevel(),
                request.getCohort(),
               faculty.getFacultyCode(),
                request.getClassNumber()
        );

        if (classRepository.existsByClassCode(classCode)){
            throw  new IllegalArgumentException("Lớp có mã: "+classCode+" đã tồn tại");
        }
        String className = String.format("%s %02d - Khóa %d",
                faculty.getFacultyName(), request.getClassNumber(), request.getCohort());

        SchoolClass newClass=new SchoolClass();
        newClass.setClassCode(classCode);
        newClass.setClassName(className);
         newClass.setFaculty(faculty);
         newClass.setEducationLevel(request.getEducationLevel());
         newClass.setCohort(request.getCohort());
         newClass.setClassNumber(request.getClassNumber());
         newClass.setAcademicYear(academicYear);

         return classRepository.save(newClass);
    }
    public Page<SchoolClass> getAllClasses(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        return classRepository.findAll(pageable);
    }
    public void deleteClasses(Long Id){
        if (!classRepository.existsById(Id)) {
            throw new IllegalArgumentException("Không tìm thấy lớp học cần xóa");
        }
        if (studentRepository.existsByClassId(Id)) {
            throw new IllegalArgumentException("Vẫn còn sinh viên trong lớp không thể xóa");
        }
        classRepository.deleteById(Id);
    }
}
