package com.ctsv.backend.service;

import com.ctsv.backend.dto.request.ClassCreateRequest;
import com.ctsv.backend.entity.AcademicYear;
import com.ctsv.backend.entity.Faculty;
import com.ctsv.backend.entity.SchoolClass;
import com.ctsv.backend.repository.FacultyRepository;
import com.ctsv.backend.repository.SchoolAcademicYearRepository;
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
    private  final SchoolAcademicYearRepository academicYearRepository;
    public SchoolClass createClass(ClassCreateRequest request){
        SchoolClass newClass = new SchoolClass();

        Faculty faculty = facultyRepository.findById(request.getFacultyId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy ngành học"));

        AcademicYear academicYear = academicYearRepository.findById(request.getAcademicYearId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy niên khóa"));

        String educationLevel = request.getEducationLevel(); // "D"
        int startYear = academicYear.getStartYear();
        String yearCode = String.valueOf(startYear % 100);

        String facultyCode = faculty.getFacultyCode();   // "TH"

        String classNumStr = String.format("%02d", request.getClassNumber());

        String generatedClassCode = educationLevel + yearCode + "_" + facultyCode + classNumStr;

        String generatedClassName = faculty.getFacultyName() + " " + classNumStr + " - Khóa " + yearCode;

        newClass.setClassCode(generatedClassCode);
        newClass.setClassName(generatedClassName);
        newClass.setEducationLevel(educationLevel);
        newClass.setClassNumber(request.getClassNumber());
        newClass.setFaculty(faculty);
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
    public List<SchoolClass> getClassesByStartYears(List<Integer> startYears) {
        return classRepository.findByAcademicYear_StartYearIn(startYears);
    }
}
