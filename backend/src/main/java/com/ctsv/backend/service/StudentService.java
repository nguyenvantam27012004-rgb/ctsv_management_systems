package com.ctsv.backend.service;

import com.ctsv.backend.dto.request.*;
import com.ctsv.backend.dto.response.CtxhResponse;
import com.ctsv.backend.dto.response.ProfileResponse;
import com.ctsv.backend.dto.response.StudentFilterResponse;
import com.ctsv.backend.dto.response.StudentScoreResponse;
import com.ctsv.backend.dto.response.StudentSearchResponse;
import com.ctsv.backend.entity.*;
import com.ctsv.backend.repository.*;
import com.ctsv.backend.repository.specification.StudentSpecification;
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
import org.springframework.data.jpa.domain.Specification;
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
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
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
    private final StudentGroupHistoryRepository studentGroupHistoryRepository;
     private final QuizResultRepository quizResultRepository;
    private final QuizRepository quizRepository;
    private final ActivityRepository activityRepository;
    private final AccommodationHistoryRepository accommodationHistoryRepository;
    private final ActivityRegistrationRepository activityRegistrationRepository;
    private final AccommodationPeriodRepository accommodationPeriodRepository;
    //create sv
    @Transactional
    public void createStudent(StudentCreateRequest request){
        if(userRepository.existsByEmail(request.getEmail())){
            throw new IllegalArgumentException("Email bi trung");
        }
        if (userRepository.existsByUsername(request.getStudentCode())){
            throw new IllegalArgumentException("Ma sinh vien bi trung");
        }
        if (request.getAcademicYearId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vui lòng nhập niên khóa!");
        }
        Role studentRole =roleRepository.findByRoleName("ROLE_STUDENT").orElseThrow(()->new RuntimeException("Loi he thong:Khong tim thay Role"));
        //them vao bang user
        User newUser= new User();
        newUser.setUsername(request.getStudentCode());
        newUser.setPassword(passwordEncoder.encode("123456"));

        String emailToSave = request.getEmail();
        if (emailToSave == null || emailToSave.trim().isEmpty()) {
            emailToSave = request.getStudentCode() + "@student.stu.edu.vn";
        }
        if (userRepository.existsByEmail(emailToSave)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email " + emailToSave + " đã tồn tại trong hệ thống!");
        }
        newUser.setEmail(emailToSave);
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
        newStudent.setQrToken(UUID.randomUUID().toString());
        Student savedStudent = studentRepository.save(newStudent);

        StudentGroupHistory groupHistory = new StudentGroupHistory();
        groupHistory.setStudent(savedStudent);
        groupHistory.setSchoolYear(request.getSchoolYear() != null ? request.getSchoolYear() : LocalDate.now().getYear());
        groupHistory.setAcademicStatus(StudentGroupHistory.AcademicStatus.STUDYING);
        groupHistory.setGroup(request.getGroup());

        studentGroupHistoryRepository.save(groupHistory);
    }
    @Transactional
    public void importStudentFromExcel(MultipartFile file) {
        DataFormatter formatter = new DataFormatter();
        try (InputStream is = file.getInputStream()) {
            Workbook workbook = new XSSFWorkbook(is);
            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rows = sheet.iterator();

            if (rows.hasNext()) rows.next();

            while (rows.hasNext()) {
                Row row = rows.next();

                String mssv = formatter.formatCellValue(row.getCell(1)).trim();
                if (mssv.isEmpty()) {
                    throw new IllegalArgumentException("Lỗi ở dòng " + (row.getRowNum() + 1) + ": Mã sinh viên không được để trống!");
                }

                String fullName = formatter.formatCellValue(row.getCell(2)).trim();
                org.apache.poi.ss.usermodel.Cell dateCell = row.getCell(3);
                LocalDate parsedBirthDate = null;
                if (dateCell != null && dateCell.getCellType() == org.apache.poi.ss.usermodel.CellType.NUMERIC && org.apache.poi.ss.usermodel.DateUtil.isCellDateFormatted(dateCell)) {
                    parsedBirthDate = dateCell.getDateCellValue().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
                } else if (dateCell != null && !formatter.formatCellValue(dateCell).trim().isEmpty()) {
                    String dateStr = formatter.formatCellValue(dateCell).trim();
                    for (String f : new String[]{"dd/MM/yyyy", "MM/dd/yyyy", "d/M/yyyy", "M/d/yyyy", "yyyy-MM-dd"}) {
                        try {
                            parsedBirthDate = LocalDate.parse(dateStr, DateTimeFormatter.ofPattern(f));
                            break;
                        } catch (Exception ignored) {
                        }
                    }
                }

                String classCode = formatter.formatCellValue(row.getCell(4)).trim();
                SchoolClass sc = null;
                if (!classCode.isEmpty()) {
                    sc = classRepository.findByClassCode(classCode)
                            .orElseThrow(() -> new IllegalArgumentException("Lỗi ở dòng " + (row.getRowNum() + 1) + ": Không tìm thấy lớp " + classCode));
                }

                String nienKhoaStr = formatter.formatCellValue(row.getCell(5)).trim();
                AcademicYear academicYear = null;
                if (!nienKhoaStr.isEmpty()) {
                    int startYear = Integer.parseInt(nienKhoaStr.split("-")[0].trim());
                    academicYear = academicYearRepository.findByStartYear(startYear)
                            .orElseThrow(() -> new IllegalArgumentException("Lỗi ở dòng " + (row.getRowNum() + 1) + ": Không tìm thấy niên khóa bắt đầu từ năm " + startYear));
                }

                String nhomStr = formatter.formatCellValue(row.getCell(6)).trim();
                Integer groupVal = nhomStr.isEmpty() ? null : Integer.parseInt(nhomStr);

                int currentSchoolYear = LocalDate.now().getYear();

                Optional<Student> existingStudent = studentRepository.findByStudentCode(mssv);

                if (existingStudent.isPresent()) {
                    Student student = existingStudent.get();
                    User user = student.getUser();

                    if (!fullName.isEmpty()) user.setFullName(fullName);
                    if (parsedBirthDate != null) user.setBirthDate(parsedBirthDate);
                    userRepository.save(user);

                    if (sc != null) student.setClassId(sc);
                    if (academicYear != null) student.setAcademicYear(academicYear);
                    studentRepository.save(student);

                    StudentGroupHistory history = studentGroupHistoryRepository
                            .findByStudentIdAndSchoolYear(student.getId(), currentSchoolYear)
                            .orElse(new StudentGroupHistory());
                    if (history.getId() == null) {
                        history.setAcademicStatus(StudentGroupHistory.AcademicStatus.STUDYING);
                    }
                    history.setStudent(student);
                    history.setSchoolYear(currentSchoolYear);
                    history.setGroup(groupVal);
                    studentGroupHistoryRepository.save(history);

                } else {
                    if (parsedBirthDate == null)
                        throw new IllegalArgumentException("Lỗi ở dòng " + (row.getRowNum() + 1) + ": Sai định dạng hoặc để trống ngày sinh!");
                    if (sc == null)
                        throw new IllegalArgumentException("Lỗi ở dòng " + (row.getRowNum() + 1) + ": Cột lớp không được để trống!");
                    if (academicYear == null)
                        throw new IllegalArgumentException("Lỗi ở dòng " + (row.getRowNum() + 1) + ": Cột niên khóa không được để trống!");

                    StudentCreateRequest req = new StudentCreateRequest();
                    req.setStudentCode(mssv);
                    req.setFullName(fullName);
                    req.setBirthDate(parsedBirthDate);
                    req.setClassId(sc.getId());
                    req.setAcademicYearId(academicYear.getId());
                    req.setSchoolYear(currentSchoolYear);
                    req.setGroup(groupVal);

                    createStudent(req);
                }
            }
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (IOException e) {
            throw new IllegalArgumentException("Lỗi đọc file Excel: " + e.getMessage());
        }
    }

//^[A-Z][a-z][0-9]$"
//            ^[a-zA-Z0-9]{6,}$"
//            "^SV\\d{5}$"// Kiểm tra "thẳng" bằng các hàm chuỗi cơ bản:
//    boolean hopLe = ms.startsWith("DH")              // Bắt đầu bằng DH
//            && ms.length() == 4                  // Độ dài đúng 4 ký tự
//            && Character.isDigit(ms.charAt(2))   // Ký tự thứ 3 là số
//            && Character.isDigit(ms.charAt(3));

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

        if (request.getAcademicYearId() != null) {
            AcademicYear academicYear = academicYearRepository.findById(request.getAcademicYearId())
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Niên khóa hợp lệ!"));
            student.setAcademicYear(academicYear);
        }

        int targetYear = request.getSchoolYear() != null ? request.getSchoolYear() : LocalDate.now().getYear();

        StudentGroupHistory history = studentGroupHistoryRepository
                .findByStudentIdAndSchoolYear(student.getId(), targetYear)
                .orElse(new StudentGroupHistory());

        history.setStudent(student);
        history.setSchoolYear(targetYear);

        if (request.getGroup() != null) {
            history.setGroup(request.getGroup());
        }
        userRepository.save(user);
        studentRepository.save(student);
        studentGroupHistoryRepository.save(history);
    }

    private ProfileResponse convertToProfileResponse(Student student){
        User user=student.getUser();
        String classCode = (student.getClassId() != null) ? student.getClassId().getClassCode() : null;
        int currentYear = LocalDate.now().getYear();
        StudentGroupHistory history = studentGroupHistoryRepository
                .findByStudentIdAndSchoolYear(student.getId(), currentYear)
                .orElse(null);

        Integer group = (history != null) ? history.getGroup() : null;
        String academicStatus = (history != null && history.getAcademicStatus() != null)
                ? history.getAcademicStatus().name()
                : null;
        return new ProfileResponse(
                student.getId(),
                student.getStudentCode(),
                classCode,
                student.getQrToken(),
                user.getEmail(),
                user.getFullName(),
                user.getPhone(),
                user.getGender() !=null ? user.getGender().name() :null,
                user.getBirthDate(),
                user.getId(),
                user.getStatus().name(),
                group,
                academicStatus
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
    public String lockUser(Long userId, String reason) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return "notfound";
        }
        String statusCheck = checkUserStatus(userId);
        if ("alreadyLocked".equals(statusCheck)) {
            return "alreadyLocked";
        }
        try {
            boolean updateSuccess = updateStatus(userId, User.UserStatus.LOCKED);

            if (updateSuccess) {
                if (user.getRole() != null && "ROLE_STUDENT".equals(user.getRole().getRoleName())) {
                    Student student = studentRepository.findByUserUsername(user.getUsername()).orElse(null);

                    if (student != null) {
                        int currentYear = LocalDate.now().getYear();
                        StudentGroupHistory history = studentGroupHistoryRepository
                                .findByStudentIdAndSchoolYear(student.getId(), currentYear)
                                .orElse(new StudentGroupHistory());

                        history.setStudent(student);
                        history.setSchoolYear(currentYear);
                        try {
                            history.setAcademicStatus(StudentGroupHistory.AcademicStatus.valueOf(reason.toUpperCase()));
                        } catch (IllegalArgumentException e) {
                            history.setAcademicStatus(StudentGroupHistory.AcademicStatus.SUSPENDED);
                        }
                        studentGroupHistoryRepository.save(history);
                    }
                }
                return "successResult";
            }
            return "failResult";
        } catch (Exception e) {
            return "failResult";
        }
    }
    @Transactional
    public String unlockUser (Long userId){
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return "notfound";
        }

        if (User.UserStatus.ACTIVE.equals(user.getStatus())) {
            return "alreadyActive";
        }

        try {
            boolean updateSuccess = updateStatus(userId, User.UserStatus.ACTIVE);

            if (updateSuccess) {
                if (user.getRole() != null && "ROLE_STUDENT".equals(user.getRole().getRoleName())) {

                    Student student = studentRepository.findByUserUsername(user.getUsername()).orElse(null);

                    if (student != null) {
                        int currentYear = LocalDate.now().getYear();
                        StudentGroupHistory history = studentGroupHistoryRepository
                                .findByStudentIdAndSchoolYear(student.getId(), currentYear)
                                .orElse(new StudentGroupHistory());

                        history.setStudent(student);
                        history.setSchoolYear(currentYear);
                        history.setAcademicStatus(StudentGroupHistory.AcademicStatus.STUDYING);

                        studentGroupHistoryRepository.save(history);
                    }
                }

                return "successResult";
            }
            return "failResult";

        } catch (Exception ex) {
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
    @Transactional
    public List<StudentSearchResponse> searchStudentsForAssignment(String query) {
        return studentRepository.findByStudentCodeContainingOrUser_FullNameContaining(query, query)
                .stream()
                .map(s -> new StudentSearchResponse(
                        s.getId(),
                        s.getUser() != null ? s.getUser().getFullName() : "Không tên",
                        s.getStudentCode(),
                        s.getClassId() != null ? s.getClassId().getClassCode() : "N/A"
                ))
                .collect(Collectors.toList());
    }
    @Transactional
    public Page<StudentFilterResponse> searchStudentsAdvanced(StudentFilterRequest filter, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        AccommodationPeriod latestPeriod = accommodationPeriodRepository.findTopByOrderByIdDesc().orElse(null);// lấy đơt khai báo gần nhất
        Specification<Student> spec = StudentSpecification.getStudentsByFilters(filter,latestPeriod);
        Page<Student> studentPage = studentRepository.findAll(spec, pageable);
        return studentPage.map(s -> {
            StudentFilterResponse res = new StudentFilterResponse();
            res.setId(s.getId());
            res.setStudentCode(s.getStudentCode());
            res.setFullName(s.getUser() != null ? s.getUser().getFullName() : "N/A");
            res.setBirthDate(s.getUser() != null ? s.getUser().getBirthDate() : null);
            res.setGender(s.getUser() != null && s.getUser().getGender() != null ? s.getUser().getGender().name() : "N/A");
            res.setClassCode(s.getClassId() != null ? s.getClassId().getClassCode() : "N/A");
            res.setAcademicYearName(s.getAcademicYear() != null ? s.getAcademicYear().getName() : "N/A");
            Integer targetYear = filter.getSchoolYear();
            if (targetYear == null) {
                targetYear = java.time.LocalDate.now().getYear();
            }
            StudentGroupHistory groupHistory = studentGroupHistoryRepository
                    .findByStudentIdAndSchoolYear(s.getId(), targetYear)
                    .orElse(null);
            if (groupHistory != null) {
                res.setGroupId(Long.valueOf(Long.valueOf(groupHistory.getGroup())));
            } else {
                res.setGroupId(null);
            }
            if (filter.getAccommodationType() != null || filter.getIsDeclared() != null) {
                AccommodationHistory acc = null;
                if (latestPeriod != null) {
                    // Kiểm tra đúng trong đợt khai báo mới nhất
                    Timestamp start = Timestamp.valueOf(latestPeriod.getStartDate());
                    Timestamp end = Timestamp.valueOf(latestPeriod.getEndDate());
                    acc = accommodationHistoryRepository
                            .findFirstByStudentIdAndCreatedAtBetween(s.getId(), start, end)
                            .orElse(null);
                }

                if (acc != null) {
                    res.setAccommodationStatus("Đã khai báo");
                    res.setAccommodationType(acc.getType() != null ? acc.getType().name() : "N/A");
                } else {
                    res.setAccommodationStatus("Chưa khai báo");
                    res.setAccommodationType("N/A");
                }
            }
            double totalPoints = 0.0;
            List<CtxhHistory> ctxhList = ctxhHistoryRepository.findAllByStudentIdOrderByCreatedAtDesc(s.getId());
            if (filter.getActivityId() != null) {
                ActivityRegistration reg = activityRegistrationRepository
                        .findByActivityIdAndStudentStudentCode(filter.getActivityId(), s.getStudentCode())
                        .orElse(null);
                if (reg != null) {
                    res.setActivityTitle(reg.getActivity().getTitle());
                    res.setCheckinTime(reg.getCheckinTime());
                }
                totalPoints = ctxhList.stream()
                        .filter(h -> h.getActivity() != null && h.getActivity().getId().equals(filter.getActivityId()))
                        .mapToDouble(CtxhHistory::getPointsEarned).sum();
            }
            double missing = 10.0 - totalPoints;
            if (missing < 0) {
                missing = 0.0;
            }
            res.setPointsEarned(totalPoints);
            res.setPointsMissing(missing);
            return res;
        });
    }

    @Transactional
    public List<StudentScoreResponse> getMyQuizScores() {
        Authentication authentication = checkAuthentication();
        String username = extractUsername(authentication);
        Student student = fetchStudentProfile(username);

        String fullName = student.getUser() != null ? student.getUser().getFullName() : "Không tên";

        List<QuizResult> results = quizResultRepository.findByStudentId(student.getId());

        return results.stream().map(res -> {
            String quizTitle = quizRepository.findById(res.getQuizId())
                    .map(Quiz::getTitle).orElse("Bài thi đã bị xóa");

            return new StudentScoreResponse(fullName, quizTitle, res.getScore());
        }).collect(Collectors.toList());
    }
}
