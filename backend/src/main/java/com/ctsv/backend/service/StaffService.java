package com.ctsv.backend.service;

import com.ctsv.backend.dto.request.StaffCreateRequest;
import com.ctsv.backend.dto.request.StudentCreateRequest;
import com.ctsv.backend.dto.response.ProfileResponse;
import com.ctsv.backend.dto.response.StaffActivityResponse;
import com.ctsv.backend.dto.response.StaffRegistrationResponse;
import com.ctsv.backend.entity.*;
import com.ctsv.backend.repository.RoleRepository;
import com.ctsv.backend.repository.StaffRepository;
import com.ctsv.backend.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StaffService {
    private final StaffRepository staffRepository;
    private  final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private String generateNextStaffCode() {
        int year = LocalDate.now().getYear(); // Lấy năm hiện tại (ví dụ: 2026)
        String prefix = "NV" + year; // Ví dụ: "NV2026"

        // Tìm mã lớn nhất có cùng tiền tố "NV2026%"
        String lastCode = staffRepository.findMaxStaffCodeByPrefix(prefix + "%");

        int nextNumber = 1;
        if (lastCode != null) {
            // Tách phần số cuối (ví dụ: NV2026005 -> 005)
            String suffix = lastCode.replace(prefix, "");
            nextNumber = Integer.parseInt(suffix) + 1;
        }

        // Định dạng số thứ tự thành 3 chữ số (ví dụ: 1 -> 001)
        return String.format("%s%03d", prefix, nextNumber);
    }

    @Transactional
    public void createStaff(StaffCreateRequest request){
        if (request.getStudentId() != null && !request.getStudentId().trim().isEmpty()) {
            if (staffRepository.existsByStudentId(request.getStudentId().trim())) {
                throw new IllegalArgumentException("Mã sinh viên tình nguyện '" + request.getStudentId() + "' đã tồn tại trên hệ thống!");
            }
        }
        String staffCode=generateNextStaffCode();
        if(userRepository.existsByEmail(request.getEmail())){
            throw new IllegalArgumentException("Email bi trung");
        }
        Role roleStaff=roleRepository.findByRoleName("ROLE_STAFF").orElseThrow(()->new RuntimeException("Loi he thong:Khong tim thay Role"));

        User newUser= new User();
        newUser.setUsername(staffCode);
        newUser.setPassword(passwordEncoder.encode("654321"));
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
        newUser.setRole(roleStaff);
        newUser.setStatus(User.UserStatus.ACTIVE);

        User saveUser=userRepository.save(newUser);

        Staff newStaff=new Staff();
        newStaff.setUser(saveUser);
        newStaff.setStaffCode(staffCode);
        newStaff.setStudentId(request.getStudentId());
        staffRepository.save(newStaff);
    }
    @Transactional
    public void deleteStaff(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhân viên"));

        user.setDeletedAt(LocalDateTime.now());
        user.setStatus(User.UserStatus.INACTIVE);

        userRepository.save(user);
    }

    @Transactional
    public Page<Staff> getAllStaff(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        return staffRepository.findAllActiveStaff(pageable);
    }
    @Transactional
    public List<StaffActivityResponse> getAllStaffs() {
        return staffRepository.findAllWithUser().stream()
                .map(s -> StaffActivityResponse.builder()
                        .id(s.getId())
                        .fullName(s.getUser() != null ? s.getUser().getFullName() : "Không tên")
                        .staffCode(s.getStaffCode())
                        .build())
                .collect(Collectors.toList());
    }

}
