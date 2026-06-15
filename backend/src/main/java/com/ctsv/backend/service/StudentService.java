package com.ctsv.backend.service;

import com.ctsv.backend.dto.response.ProfileResponse;
import com.ctsv.backend.entity.Student;
import com.ctsv.backend.entity.User;
import com.ctsv.backend.repository.StudentRepository;
import com.ctsv.backend.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;



@Service
public class StudentService {
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private UserRepository userRepository;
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
