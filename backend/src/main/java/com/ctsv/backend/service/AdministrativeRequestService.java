package com.ctsv.backend.service;

import com.ctsv.backend.dto.request.AdminProcessRequest;
import com.ctsv.backend.dto.request.AdministrativeSubmitRequest;
import com.ctsv.backend.dto.request.BatchProcessRequest;
import com.ctsv.backend.dto.response.AdministrativeRequestResponse;
import com.ctsv.backend.dto.response.RequestTypeResponse;
import com.ctsv.backend.entity.AdministrativeRequest;
import com.ctsv.backend.entity.RequestType;
import com.ctsv.backend.entity.Student;
import com.ctsv.backend.entity.User;
import com.ctsv.backend.repository.AdministrativeRequestRepository;
import com.ctsv.backend.repository.RequestTypeRepository;
import com.ctsv.backend.repository.StudentRepository;
import com.ctsv.backend.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdministrativeRequestService {
    private final AdministrativeRequestRepository requestRepository;
    private final RequestTypeRepository typeRepository;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final AdministrativeRequestRepository administrativeRequestRepository;
    public AdministrativeRequestResponse convertToResponse(AdministrativeRequest request) {
        AdministrativeRequestResponse res = new AdministrativeRequestResponse();
        res.setId(request.getId());
        res.setStudentCode(request.getStudent().getStudentCode());
        res.setStudentName(request.getStudent().getUser().getFullName());
        if (request.getStudent().getClassId() != null) {
            res.setClassCode(request.getStudent().getClassId().getClassCode());
        }
        res.setTypeCode(request.getRequestType().getTypeCode());
        res.setTitle(request.getTitle());
        res.setReason(request.getReason());
        res.setFileUrl(request.getFileUrl());
        res.setStatus(request.getStatus().name());
        res.setAdminNote(request.getAdminNote());
        if (request.getProcessedBy() != null) {
            res.setProcessedByName(request.getProcessedBy().getFullName());
        }
        res.setProcessedAt(request.getProcessedAt());
        res.setDueDate(request.getDueDate());
        res.setSignedBy(request.getSignedBy());
        res.setCreatedAt(request.getCreatedAt());
        res.setUpdatedAt(request.getUpdatedAt());
        return res;
    }
    public List<RequestTypeResponse> getAllRequestTypes() {
        return typeRepository.findAll().stream()
                .map(type -> new RequestTypeResponse(type.getId(), type.getTypeCode()))
                .collect(Collectors.toList());
    }
    @Transactional
    public AdministrativeRequestResponse createRequest (String username, AdministrativeSubmitRequest requestDTO){
        Student student = studentRepository.findByUserUsername(username)
                .orElseThrow(()->new RuntimeException("Không tìm thấy thông tin sinh viên "));
        RequestType requestType= typeRepository.findById(requestDTO.getRequestTypeId())
                .orElseThrow(()-> new RuntimeException("Loại thủ tục đó không tồn tại"));
        LocalDateTime now = LocalDateTime.now();
        int month=now.getMonthValue();
        int year =now.getYear();
        LocalDateTime startOfSemester;
        if(month>=9 && month<=12){
            startOfSemester=LocalDateTime.of(year,9,1,0,0);
        }else  if(month>=1 && month<=6){
            startOfSemester=LocalDateTime.of(year,1,1,0,0);
        }
        else{
         startOfSemester=LocalDateTime.of(year,6,1,0,0);
        }
        long count= administrativeRequestRepository.countRequestsInCurrentSemester(student.getId(), requestDTO.getRequestTypeId(),startOfSemester);
        if(count >0){
            throw new IllegalArgumentException("Mỗi 1 học kì bạn chỉ có thể gửi 1 đơn thôi!!!");
        }
        AdministrativeRequest request = new AdministrativeRequest();
        request.setStudent(student);
        request.setRequestType(requestType);
        request.setTitle(requestDTO.getTitle().trim());
        request.setReason(requestDTO.getReason().trim());
        request.setFileUrl(requestDTO.getFileUrl());
        request.setStatus(AdministrativeRequest.RequestStatus.PENDING);
        request.setIsDeleted(false);
        AdministrativeRequest saved = requestRepository.save(request);
        return convertToResponse(saved);
    }
    @Transactional
    public AdministrativeRequestResponse updateRequest(String username, Long requestId, AdministrativeSubmitRequest requestDTO) {
        AdministrativeRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn yêu cầu"));
        if (!request.getStudent().getUser().getUsername().equals(username)) {
            throw new IllegalArgumentException("Bạn không có quyền chỉnh sửa đơn này!");
        }
        if (request.getStatus() != AdministrativeRequest.RequestStatus.PENDING && request.getStatus() != AdministrativeRequest.RequestStatus.REJECTED) {
            throw new IllegalArgumentException("Chỉ được phép cập nhật đơn khi ở trạng thái chờ tiếp nhận (PENDING) hoặc ở trạng thái bị từ chối (REJECTED)");
        }
        RequestType requestType = typeRepository.findById(requestDTO.getRequestTypeId())
                .orElseThrow(() -> new IllegalArgumentException("Loại thủ tục không tồn tại"));
        request.setRequestType(requestType);
        request.setTitle(requestDTO.getTitle().trim());
        request.setReason(requestDTO.getReason().trim());
        request.setFileUrl(requestDTO.getFileUrl());
        AdministrativeRequest updated = requestRepository.save(request);
        return convertToResponse(updated);
    }
    @Transactional
    public Page<AdministrativeRequestResponse> getStudentRequests(String username, int page, int size) {
        Student student = studentRepository.findByUserUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy thông tin sinh viên"));
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        return requestRepository.findByStudentIdActive(student.getId(), pageable)
                .map(this::convertToResponse);
    }
    @Transactional
    public void studentDeleteRequest(String username, Long requestId) {
        AdministrativeRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn yêu cầu"));

        if (!request.getStudent().getUser().getUsername().equals(username)) {
            throw new IllegalArgumentException("Bạn không có quyền xóa đơn này!");
        }
        if (request.getStatus() != AdministrativeRequest.RequestStatus.PENDING) {
            throw new IllegalArgumentException("Sinh viên chỉ được xóa đơn khi ở trạng thái PENDING");
        }
        requestRepository.delete(request);
    }
    @Transactional
    public Page<AdministrativeRequestResponse> getAllRequestsForAdmin(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        return requestRepository.findAllActive(pageable).map(this::convertToResponse);
    }
    @Transactional
    public Page<AdministrativeRequestResponse> getRequestsByStatusForAdmin(String statusStr, int page, int size) {
        AdministrativeRequest.RequestStatus status = AdministrativeRequest.RequestStatus.valueOf(statusStr.toUpperCase());
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        return requestRepository.findByStatusActive(status, pageable).map(this::convertToResponse);
    }
    @Transactional
    public AdministrativeRequestResponse processRequestByAdmin(String adminUsername, Long requestId, AdminProcessRequest processDTO) {
        AdministrativeRequest request = requestRepository.findByIdActive(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Đơn không tồn tại hoặc đã bị ẩn"));
        User admin = userRepository.findByUsername(adminUsername)
                .orElseThrow(() -> new IllegalArgumentException("Cán bộ xử lý không hợp lệ"));
        AdministrativeRequest.RequestStatus targetStatus = AdministrativeRequest.RequestStatus.valueOf(processDTO.getStatus().toUpperCase());
        if (targetStatus == AdministrativeRequest.RequestStatus.PROCESSING && processDTO.getDueDate() == null) {
            throw new IllegalArgumentException("Bắt buộc phải thiết lập ngày hẹn trả kết quả chính thức cho sinh viên!");
        }
        request.setStatus(targetStatus);
        request.setAdminNote(processDTO.getAdminNote());
        if (targetStatus == AdministrativeRequest.RequestStatus.REJECTED) {
            request.setDueDate(null);
        } else if (processDTO.getDueDate() != null) {
            request.setDueDate(processDTO.getDueDate());
        }
        request.setProcessedBy(admin);
        request.setProcessedAt(LocalDateTime.now());
        if (targetStatus == AdministrativeRequest.RequestStatus.APPROVED) {
            request.setSignedBy(processDTO.getSignedBy());
        }
        AdministrativeRequest updated = requestRepository.save(request);
        return convertToResponse(updated);
    }
    @Transactional
    public AdministrativeRequestResponse updateProcessByAdmin(String adminUsername, Long requestId, AdminProcessRequest processDTO) {
        AdministrativeRequest request = requestRepository.findByIdActive(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Đơn không tồn tại hoặc đã bị ẩn"));
        if (request.getStatus() == AdministrativeRequest.RequestStatus.PENDING) {
            throw new IllegalArgumentException("Đơn này đang ở trạng thái PENDING, vui lòng sử dụng chức năng tiếp nhận xử lý lần đầu");
        }
        User admin = userRepository.findByUsername(adminUsername)
                .orElseThrow(() -> new IllegalArgumentException("Cán bộ xử lý không hợp lệ"));
        AdministrativeRequest.RequestStatus targetStatus = AdministrativeRequest.RequestStatus.valueOf(processDTO.getStatus().toUpperCase());
        if (targetStatus != AdministrativeRequest.RequestStatus.REJECTED && processDTO.getDueDate() == null) {
            throw new IllegalArgumentException("Bắt buộc phải thiết lập ngày hẹn trả kết quả chính thức cho sinh viên!");
        }
        request.setStatus(targetStatus);
        request.setAdminNote(processDTO.getAdminNote());
        if (targetStatus == AdministrativeRequest.RequestStatus.REJECTED) {
            request.setDueDate(null);
        } else {
            request.setDueDate(processDTO.getDueDate());
        }
        request.setProcessedBy(admin);
        request.setProcessedAt(LocalDateTime.now());
        if (targetStatus == AdministrativeRequest.RequestStatus.APPROVED) {
            request.setSignedBy(processDTO.getSignedBy());
        } else {
            request.setSignedBy(null);
        }
        AdministrativeRequest updated = requestRepository.save(request);
        return convertToResponse(updated);
    }
    @Transactional
    public void adminDeleteRequest(Long requestId) {
        AdministrativeRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn cần xóa"));
        if (request.getProcessedBy() == null && request.getAdminNote() == null) {
            requestRepository.delete(request);
        } else {
            request.setIsDeleted(true);
            requestRepository.save(request);
        }
    }
    @Transactional
    public void processBatchRequests(String username, BatchProcessRequest batchProcessRequest){
        User admin = userRepository.findByUsername(username).orElseThrow(()->new IllegalArgumentException("Cán bộ xử lí không hợp lệ!!"));
        AdministrativeRequest.RequestStatus targetStatus= AdministrativeRequest.RequestStatus.valueOf(batchProcessRequest.getStatus().toUpperCase());
        if (targetStatus == AdministrativeRequest.RequestStatus.PROCESSING) {
            if (batchProcessRequest.getDueDate() == null || batchProcessRequest.getDueDate().isBefore(LocalDateTime.now())) {
                throw new IllegalArgumentException("Ngày hẹn trả kết quả không được trống và phải nằm ở tương lai!");
            }
        }
        List<AdministrativeRequest> requests = requestRepository.findAllById(batchProcessRequest.getRequestIds());

        for (AdministrativeRequest request : requests) {
            if (request.getStatus() == AdministrativeRequest.RequestStatus.PENDING ||
                    request.getStatus() == AdministrativeRequest.RequestStatus.PROCESSING) {

                request.setStatus(targetStatus);
                request.setAdminNote(batchProcessRequest.getAdminNote());
                if (targetStatus == AdministrativeRequest.RequestStatus.REJECTED) {
                    request.setDueDate(null);
                } else if (batchProcessRequest.getDueDate() != null) {
                    request.setDueDate(batchProcessRequest.getDueDate());
                }
                request.setProcessedBy(admin);
                request.setProcessedAt(LocalDateTime.now());
                if (targetStatus == AdministrativeRequest.RequestStatus.APPROVED) {
                    request.setSignedBy(batchProcessRequest.getSignedBy());
                }
            }
        }
        requestRepository.saveAll(requests);
    }
    public long getPendingCount() {
        return requestRepository.countPendingRequests();
    }
}
