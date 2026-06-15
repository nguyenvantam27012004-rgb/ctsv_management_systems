package com.ctsv.backend.service;

import com.ctsv.backend.dto.request.StudentCreateRequest;
import com.ctsv.backend.dto.response.ProfileResponse;
import com.ctsv.backend.entity.Role;
import com.ctsv.backend.entity.Student;
import com.ctsv.backend.entity.User;
import com.ctsv.backend.repository.RoleRepository;
import com.ctsv.backend.repository.StudentRepository;
import com.ctsv.backend.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StudentService {
    @Autowired
    private StudentRepository studentRepository;
    private  final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    //create sv
    @Transactional
    public void createStudent(StudentCreateRequest request){
        if(userRepository.existsByEmail(request.getEmail())){
            throw new IllegalArgumentException("Email bi trung");
        }
        if (userRepository.existsByUsername(request.getStudentCode())){
            throw new IllegalArgumentException("Ma sinh vien bi trung");
        }
        Role studentRole =roleRepository.findByRoleName("ROLE_STUDENT").orElseThrow(()->new RuntimeException("Loi he thong:Khong tim thay Role"));
        //them vao bang user
        User newUser= new User();
        newUser.setUsername(request.getStudentCode());
        newUser.setPassword(passwordEncoder.encode("123456"));
        newUser.setEmail(request.getEmail());
        newUser.setFullName(request.getFullName());
        newUser.setPhone(request.getPhone());
        newUser.setBirthDate(request.getBirthDate());

        if (request.getGender() != null) {
            try {
                newUser.setGender(User.Gender.valueOf(request.getGender().toUpperCase()));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Giới tính không hợp lệ (Phải là MALE, FEMALE, hoặc OTHER)");
            }
        }

        newUser.setRole(studentRole);
        newUser.setStatus(User.UserStatus.ACTIVE);

        User saveUser=userRepository.save(newUser);

        //add table student
        Student newStudent=new Student();
        newStudent.setUser(saveUser);
        newStudent.setStudentCode(request.getStudentCode());
        newStudent.setClassCode(request.getClassCode());
        newStudent.setClassId(request.getClassId());
        newStudent.setAcademicStatus(Student.AcademicStatus.STUDYING);

        studentRepository.save(newStudent);


    }
    private Authentication checkAuthentication() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Yêu cầu đăng nhập tài khoản hệ thống.");
        }
        return authentication;
    }
    private String extractUsername(Authentication authentication){
        Object principal=authentication.getPrincipal();
        if(principal instanceof UserDetails){
            return (((UserDetails) principal).getUsername());
        }
        return principal.toString();
    }
    private Student fetchStudentProfile(String username){
        return studentRepository.findByUserUsername(username).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Không tìm thấy thông tin sinh viên này"));
    }
    public ProfileResponse convertToProfileResponse(Student student){
        User user=student.getUser();
        return new ProfileResponse(
                student.getStudentCode(),
                student.getClassCode(),
                student.getAcademicStatus(),
                user.getEmail(),
                user.getFullName(),
                user.getPhone(),
                user.getGender() !=null ? user.getGender().name() :null,
                user.getBirthDate()
        );
    }
    @Transactional
    public ProfileResponse getStudentProfile(){
        Authentication authentication =checkAuthentication();
        String username=extractUsername(authentication);
        Student student=fetchStudentProfile(username);
        return convertToProfileResponse(student);
    }
}
