package com.ctsv.backend.service;

import com.ctsv.backend.dto.request.StudentUpdateRequest;
import com.ctsv.backend.dto.request.StudentCreateRequest;
import com.ctsv.backend.dto.response.ProfileResponse;
import com.ctsv.backend.dto.response.StudentDetailResponse;
import com.ctsv.backend.entity.Role;
import com.ctsv.backend.entity.Student;
import com.ctsv.backend.entity.User;
import com.ctsv.backend.repository.RoleRepository;
import com.ctsv.backend.repository.StudentRepository;
import com.ctsv.backend.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StudentService {
    private final StudentRepository studentRepository;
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
    @Transactional
    public void updateStudent(Long StudentId, StudentUpdateRequest request){
        Student student=studentRepository.findById(StudentId).orElseThrow(()->new IllegalArgumentException("Khong tim thay  ID"));
        User user=student.getUser();
        if (!user.getEmail().equals(request.getEmail()) && (userRepository.existsByEmail(request.getEmail()))){
            throw new IllegalArgumentException("Email nay da duoc su dung boi tai khoan khac");
        }
        user.setFullName(request.getFullName());
        user.setPhone(request.getPhone());
        user.setBirthDate(request.getBirthDate());
        if (request.getGender()!=null){
            try{
                user.setGender(User.Gender.valueOf(request.getGender().toUpperCase()));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Gioi tinh khong hop le");
            }
        }
        if (user.getStatus()!=null){
            try{
                user.setStatus(User.UserStatus.valueOf(request.getUserStatus().toUpperCase()));
            } catch (Exception e) {
                throw new IllegalArgumentException("Trạng thái tài khoản không hợp lệ");
            }
        }
        student.setClassCode(request.getClassCode());
        if (request.getAcademicStatus()!=null){
            try{
                student.setAcademicStatus(Student.AcademicStatus.valueOf(request.getAcademicStatus().toUpperCase()));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Trạng thái học tập không hợp lệ");
            }
        }
        userRepository.save(user);
        studentRepository.save(student);
    }
    public StudentDetailResponse getStudentDetailById(Long id){
        Student student=studentRepository.findById(id).orElseThrow(()->new IllegalArgumentException("Không tìm thấy sinh viên"));
        User user=student.getUser();
        StudentDetailResponse reponse=new StudentDetailResponse();
        reponse.setFullName(user.getFullName());
        reponse.setEmail(user.getEmail());
        reponse.setPhone(user.getPhone());
        reponse.setBirthDate(user.getBirthDate());
        reponse.setUserStatus(user.getStatus()!=null ? user.getStatus().name() : null);
        reponse.setClassCode(student.getClassCode());
        reponse.setAcademicStatus(student.getAcademicStatus()!=null ? student.getAcademicStatus().name() : null);
        return  reponse;

    }
//    public List<ProfileResponse> searchStudents(String keyword){
//        List<Student> students=studentRepository.searchStudents(keyword);
//        if (students.isEmpty()){
//            throw new IllegalArgumentException("Không tìm thấy sinh viên!");
//        }
//        return students.stream().map(student -> {
//            ProfileResponse response= new ProfileResponse();
//            response.set
//        })
//
//    }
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
    @Transactional
    public Page<ProfileResponse> getAllStudents(int page, int size){
        Pageable pageable = PageRequest.of(page, size);
        Page<Student> student =studentRepository.findAllActiveStudents(pageable);
        return student.map(this::convertToProfileResponse);
    }
    @Transactional
    public void softDeleteStudent(String studentCode){
        Student student =studentRepository.findByStudentCode(studentCode).orElseThrow(()-> new RuntimeException("Không tìm thấy sinh viên có mã: "+studentCode));
        User user =student.getUser();
        if(user!=null){
            user.setDeletedAt(LocalDateTime.now());
            userRepository.save(user);
        }
    }
    @Transactional
    public String checkUserStatus(Long id){
        User user=userRepository.findById(id).orElse(null);
        if(user==null){
            return "not found";
        }
        if(User.UserStatus.LOCKED.equals(user.getStatus())){
            return "alreadyLocked";
        }
        return "validUser";
    }
    private boolean updateStatus(Long id, User.UserStatus status){
        User user=userRepository.findById(id).orElse(null);
        if(user!=null){
            user.setStatus(status);
            userRepository.save(user);
            return true;
        }
        return false;
    }
    @Transactional
    public String lockUser(Long id){
        String statusCheck = checkUserStatus(id);
        if ("alreadyLocked".equals(statusCheck)) {
            return "alreadyLocked";
        }
        if ("notFound".equals(statusCheck)) {
            return "notFound";
        }
        try {
            boolean updateSuccess = updateStatus(id, User.UserStatus.LOCKED);
            if (updateSuccess) {
                return "successResult";
            }else {
                return "failResult";
            }
        }catch (Exception e) {
            return "failResult";
        }
    }
}
