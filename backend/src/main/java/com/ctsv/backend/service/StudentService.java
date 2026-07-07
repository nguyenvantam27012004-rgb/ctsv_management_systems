package com.ctsv.backend.service;

import com.ctsv.backend.dto.request.AcademicYearCreateRequest;
import com.ctsv.backend.dto.request.StudentUpdateProfileRequest;
import com.ctsv.backend.dto.request.StudentUpdateRequest;
import com.ctsv.backend.dto.request.StudentCreateRequest;
import com.ctsv.backend.dto.response.CtxhResponse;
import com.ctsv.backend.dto.response.ProfileResponse;
import com.ctsv.backend.entity.*;
import com.ctsv.backend.repository.*;
import com.fasterxml.jackson.core.format.DataFormatMatcher;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;

import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentService {
    private final StudentRepository studentRepository;
    private final SchoolClassRepository classRepository;
    private  final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final CtxhHistoryRepository ctxhHistoryRepository;
    private final SchoolAcademicYearRepository academicYearRepository;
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

        SchoolClass schoolClass = classRepository.findById(request.getClassId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Lớp học!"));

        if (request.getAcademicYearId() == null) {
            throw new IllegalArgumentException("Vui lòng chọn niên khóa cho sinh viên!");
        }
        AcademicYear academicYear = academicYearRepository.findById(request.getAcademicYearId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Niên khóa hợp lệ!"));

        Student newStudent=new Student();
        newStudent.setUser(saveUser);
        newStudent.setStudentCode(request.getStudentCode());
        newStudent.setClassId(schoolClass);
        newStudent.setAcademicYear(academicYear);
        newStudent.setAcademicStatus(Student.AcademicStatus.STUDYING);
        newStudent.setQrToken(UUID.randomUUID().toString());
        studentRepository.save(newStudent);
    }
    @Transactional
    public void createAcademicYear(AcademicYearCreateRequest request) {
        if (request.getStartYear() == null) {
            throw new IllegalArgumentException("Năm bắt đầu không được để trống!");
        }

        int calculatedEndYear = request.getStartYear() + 4;

        String generatedName = request.getStartYear() + " - " + calculatedEndYear;

        if (academicYearRepository.findByName(generatedName).isPresent()) {
            throw new IllegalArgumentException("Niên khóa " + generatedName + " này đã tồn tại!");
        }

        AcademicYear ay = new AcademicYear();
        ay.setName(generatedName);
        ay.setStartYear(request.getStartYear());
        ay.setEndYear(calculatedEndYear);

        if (request.getStatus() != null && !request.getStatus().trim().isEmpty()) {
            try {
                ay.setStatus(AcademicYear.AcademicYearStatus.valueOf(request.getStatus().toUpperCase().trim()));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Trạng thái không hợp lệ! Vui lòng chọn UPCOMING, ACTIVE hoặc CONCLUDED.");
            }
        } else {
            ay.setStatus(AcademicYear.AcademicYearStatus.UPCOMING);
        }

        academicYearRepository.save(ay);
    }
    @Transactional
    public void importStudentFromExcel(MultipartFile file){
        DataFormatter formatter=new DataFormatter();
        try( InputStream is=file.getInputStream() ){
            Workbook workbook=new XSSFWorkbook(is);
            Sheet sheet=workbook.getSheetAt(0);
            Iterator<Row> rows= sheet.iterator(); //duyetej qua tung dogn
            boolean isFirstRow=true;
            while (rows.hasNext()){
                Row currentRow= rows.next();
                if (isFirstRow){
                    isFirstRow=false;
                    continue;
                }
                if (currentRow.getCell(0) == null || formatter.formatCellValue(currentRow.getCell(0)).trim().isEmpty()) {
                    continue;
                }

                // Đọc từng ô
                String studentCode = formatter.formatCellValue(currentRow.getCell(1)).trim();
                String fullName = formatter.formatCellValue(currentRow.getCell(2)).trim();
                String email = formatter.formatCellValue(currentRow.getCell(3)).trim();
                String phone = formatter.formatCellValue(currentRow.getCell(4)).trim();
                String gender = formatter.formatCellValue(currentRow.getCell(5)).trim();
                String birthDateStr = formatter.formatCellValue(currentRow.getCell(6)).trim();
                String classCode= formatter.formatCellValue(currentRow.getCell(7)).trim();

                StudentCreateRequest request=new StudentCreateRequest();
                DateTimeFormatter strictFormatter = DateTimeFormatter.ofPattern("[dd/MM/yyyy][d/M/yyyy]");
                try {
                    request.setBirthDate(LocalDate.parse(birthDateStr, strictFormatter));
                } catch (DateTimeParseException e) {
                    throw new RuntimeException("Dòng lỗi (MSSV: " + studentCode + "): Ngày sinh '" + birthDateStr + "' không hợp lệ. Vui lòng nhập đúng định dạng ngày/tháng/năm.");
                }
                request.setStudentCode(studentCode);
                request.setFullName(fullName);
                request.setEmail(email);
                request.setPhone(phone);
                request.setGender(gender);// MALE, FEMALE, OTHER
//                request.setClassCode(classCode);
//
//                SchoolClass classId=classRepository.findByClassCode(request.getClassCode())
//                        .orElseThrow(()->new IllegalArgumentException("Không tìm thấy lớp học có id trùng với mã lớp "));
//                request.setClassId(classId.getId());
                createStudent(request);
            }
        }catch (IOException e){
            throw new IllegalArgumentException("Lỗi đọc file "+e.getMessage());
        }
    }
    private Authentication checkAuthentication() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Yêu cầu đăng nhập tài khoản hệ thống.");
        }
        return authentication;
    }
    @Transactional
    public void updateStudent(Long StudentId, StudentUpdateRequest request){
        Student student=studentRepository.findById(StudentId).orElseThrow(()->new IllegalArgumentException("Khong tim thay  ID"));
        User user=student.getUser();
        if (!user.getEmail().equals(request.getEmail()) && (userRepository.existsByEmail(request.getEmail()))){
            throw new IllegalArgumentException("Email nay da duoc su dung boi tai khoan khac");
        }
        user.setEmail(request.getEmail());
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
        if (request.getClassId() != null) {
            SchoolClass schoolClass = classRepository.findById(request.getClassId())
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Lớp học!"));
            student.setClassId(schoolClass);
        }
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

    private ProfileResponse convertToProfileResponse(Student student){
        User user=student.getUser();
        String classCode = (student.getClassId() != null) ? student.getClassId().getClassCode() : null;
        return new ProfileResponse(
                student.getId(),
                student.getStudentCode(),
                classCode,
                student.getQrToken(),
                student.getAcademicStatus(),
                user.getEmail(),
                user.getFullName(),
                user.getPhone(),
                user.getGender() !=null ? user.getGender().name() :null,
                user.getBirthDate(),
                user.getId(),
                user.getStatus().name()
        );
    }
    @Transactional
    public ProfileResponse getStudentDetailById(Long id){
        Student student=studentRepository.findById(id).orElseThrow(()->new IllegalArgumentException("Không tìm thấy sinh viên"));
        return convertToProfileResponse(student);
    }
   @Transactional
    public List<ProfileResponse> searchStudents(String keyword){
        List<Student> students=studentRepository.searchStudents(keyword);
        if(students.isEmpty()){
            throw new IllegalArgumentException("Khong tim thay du lieu");
        }
        return students.stream().map(this::convertToProfileResponse).toList();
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
    @Transactional
    public ProfileResponse getStudentProfile(){
        Authentication authentication =checkAuthentication();
        String username=extractUsername(authentication);
        Student student=fetchStudentProfile(username);
        return convertToProfileResponse(student);
    }
    @Transactional
    public void updateOwnProfile(StudentUpdateProfileRequest request) {
        Authentication authentication = checkAuthentication();
        String username = extractUsername(authentication);
        Student student = fetchStudentProfile(username);
        User user = student.getUser();

        if (request.getFullName() != null) {
            user.setFullName(request.getFullName());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        if (request.getBirthDate() != null) {
            user.setBirthDate(request.getBirthDate());
        }
        if (request.getGender() != null) {
            try {
                user.setGender(User.Gender.valueOf(request.getGender().toUpperCase()));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Giới tính không hợp lệ");
            }
        }

        userRepository.save(user);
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
    public void softDeleteMultipleStudents(List<String> studentCodes) {
        for (String code : studentCodes) {
            softDeleteStudent(code);
        }
    }
    @Transactional
    public String checkUserStatus(Long id){
        User user=userRepository.findById(id).orElse(null);
        if(user==null){
            return "notfound";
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
    @Transactional
    public String unlockUser (Long id){
        User user = userRepository.findById(id).orElse(null);
        if(user==null)
            return "notfound";
        if(User.UserStatus.ACTIVE.equals(user.getStatus()))
            return "alreadyActive";
        try{
            boolean updateSuccess=updateStatus(id,User.UserStatus.ACTIVE);
            if(updateSuccess) return "successResult";
            else return "failResult";

        } catch (Exception ex ) {
            return "failResult";
        }
    }
    @Transactional
    public CtxhResponse getStudentCtxhSummary(Long studentId) {
        List<CtxhHistory> histories = ctxhHistoryRepository.findAllByStudentIdOrderByCreatedAtDesc(studentId);
        CtxhResponse response = new CtxhResponse();
        double total = histories.stream().mapToDouble(CtxhHistory::getPointsEarned).sum();
        response.setTotalPoints(total);

        Map<String, Double> groupedBySemester = histories.stream()
                .filter(h -> h.getSemester() != null)
                .collect(Collectors.groupingBy(
                        CtxhHistory::getSemester,
                        Collectors.summingDouble(CtxhHistory::getPointsEarned)//tinh tong tung nhom
                ));
        response.setPointsBySemester(groupedBySemester);

        List<CtxhResponse.HistoryDetail> details = histories.stream().map(h -> {
            CtxhResponse.HistoryDetail detail = new CtxhResponse.HistoryDetail();
            detail.setActivityTitle(h.getActivity() != null ? h.getActivity().getTitle() : "Hoạt động tự do");
            detail.setPointsEarned(h.getPointsEarned());
            detail.setSemester(h.getSemester());
            detail.setReason(h.getReason());
            detail.setCheckinTime(h.getCreatedAt());
            return detail;
        }).collect(Collectors.toList());

        response.setHistoryDetails(details);

        return response;
    }
    @Transactional
    public CtxhResponse getMyCtxhSummary() {
        Authentication authentication = checkAuthentication();
        String username = extractUsername(authentication);
        Student student = fetchStudentProfile(username);
        return getStudentCtxhSummary(student.getId());
    }
}
