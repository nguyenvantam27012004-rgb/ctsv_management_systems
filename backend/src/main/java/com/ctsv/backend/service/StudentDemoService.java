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
    }/*
    @Query("SELECT COUNT(r) FROM AdministrativeRequest r " +
       "WHERE r.student.id = :studentId " +
       "AND r.requestType.typeCode = :typeCode " +
       "AND r.createdAt >= :startOfYear " +
       "AND r.isDeleted = false " +
       "AND r.status != 'REJECTED'")
long countRequestsInAcademicYear(@Param("studentId") Long studentId,
                                 @Param("typeCode") String typeCode,
                                 @Param("startOfYear") LocalDateTime startOfYear);


      if ("Đơn xin xác nhận hoãn nghĩa vụ quân sự".equalsIgnoreCase(requestType.getTypeCode())) {

        // Tính mốc bắt đầu năm học hiện tại (Tính từ ngày 01/09)
        LocalDateTime now = LocalDateTime.now();
        int currentYear = now.getYear();
        LocalDateTime startOfAcademicYear;

        // Nếu hiện tại là tháng 1 -> 8 (học kỳ 2), mốc năm học bắt đầu từ 01/09 năm ngoái
        if (now.getMonthValue() < 9) {
            startOfAcademicYear = LocalDateTime.of(currentYear - 1, 9, 1, 0, 0);
        } else {
            // Nếu từ tháng 9 -> 12 (học kỳ 1), mốc năm học bắt đầu từ 01/09 năm nay
            startOfAcademicYear = LocalDateTime.of(currentYear, 9, 1, 0, 0);
        }

        long count = requestRepository.countRequestsInAcademicYear(
                student.getId(),
                requestType.getTypeCode(),
                startOfAcademicYear
        );

        if (count > 0) {
            throw new IllegalArgumentException(
                "Theo quy định, bạn chỉ được cấp 01 Giấy xác nhận hoãn Nghĩa vụ quân sự trong 01 năm học!"
            );
        }
        if (type.typeCode === 'Đơn xin xác nhận hoãn nghĩa vụ quân sự') {
        const hasExistingRequest = requestsList.value.some(r =>
            r.requestType.typeCode === 'Đơn xin xác nhận hoãn nghĩa vụ quân sự' &&
            r.status !== 'REJECTED' // Trừ các đơn đã bị từ chối
        );

        if (hasExistingRequest) {
            alert('Bạn đã gửi đơn Xin xác nhận hoãn NVQS trong năm học này rồi. Mỗi sinh viên chỉ được cấp 1 lần/năm học!');
            return; // Dừng không cho làm tiếp
        }
    }
    */


    /*
    Giải thích cơ chế hoạt động của Regex trong code:
                ^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])...$ (Mật khẩu phức tạp):

                ^ và $: Đánh dấu điểm bắt đầu và kết thúc của chuỗi.

                (?=.*[A-Za-z]): Kỹ thuật Lookahead — Ép buộc chuỗi phải có ít nhất một chữ cái (hoa hoặc thường).

                (?=.*\\d): Ép buộc phải có ít nhất một chữ số (\d).

                (?=.*[@$!%*#?&]): Ép buộc phải có ít nhất một ký tự đặc biệt.

                ^[^0-9]+$ (Không chứa số):

                Dấu ^ nằm inside [^...] nghĩa là phủ định (không được chứa các ký tự từ 0 đến 9).

                ^NV-\\d{4,}$ (Bắt đầu bằng chữ định sẵn):

                ^NV-: Ép chuỗi bắt đầu chính xác bằng từ NV-.

                \\d{4,}: Theo sau là ít nhất 4 chữ số.
    */
    /*
            String yearDigitsStr = studentCode.substring(3, 5);
        int studentCourseYear = Integer.parseInt(yearDigitsStr); // Chuyển "26" thành số 26

        // 3. RÀNG BUỘC: Nếu khóa nhỏ hơn 23 (ví dụ DH522, DH521) thì chặn lại
        if (studentCourseYear < 23) {
            throw new IllegalArgumentException("Sự kiện này chỉ dành cho sinh viên từ khóa DH523 trở đi!");
        }
    */

    /*// Đếm số đơn chưa xử lý của sinh viên
long countByStudentIdAndStatusAndIsDeletedFalse(Long studentId, AdministrativeRequest.RequestStatus status);
        long pendingCount = requestRepository.countByStudentIdAndStatusAndIsDeletedFalse(
            student.getId(),
            AdministrativeRequest.RequestStatus.PENDING
    );
    if (pendingCount >= 3) {
        throw new IllegalArgumentException("Bạn đã có 3 đơn đang chờ xử lý. Vui lòng chờ cán bộ tiếp nhận trước khi tạo đơn mới!");
    }


*/
}
