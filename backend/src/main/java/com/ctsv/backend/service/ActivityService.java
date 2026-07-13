package com.ctsv.backend.service;

import com.ctsv.backend.dto.request.ActivityRequest;
import com.ctsv.backend.dto.request.LeaderRequest;
import com.ctsv.backend.dto.response.ActivityResponse;
import com.ctsv.backend.dto.response.MyActivityResponse;
import com.ctsv.backend.dto.response.RegistrationDetailResponse;
import com.ctsv.backend.dto.response.StaffRegistrationResponse;
import com.ctsv.backend.entity.*;
import com.ctsv.backend.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ActivityService {
    private final ActivityRepository activityRepository;
    private final ActivityRegistrationRepository activityRegistrationRepository;
    private final StaffRepository staffRepository;
    private final CtxhHistoryRepository ctxhHistoryRepository;
    private final StudentRepository studentRepository;
    public ActivityResponse mapToActivityResponse(Activity activity) {
        ActivityResponse response = new ActivityResponse();
        response.setId(activity.getId());
        response.setTitle(activity.getTitle());
        response.setBannerImage(activity.getBannerImage());
        response.setLocation(activity.getLocation());
        response.setActivityType(activity.getActivityType());
        response.setPointReward(Double.valueOf(activity.getPointReward()));
        response.setStartTime(activity.getStartTime());
        response.setEndTime(activity.getEndTime());
        response.setRegistrationDeadline(activity.getRegistrationDeadline());
        response.setMaxStaffParticipants(activity.getMaxStaffParticipants());
        response.setMaxParticipants(activity.getMaxParticipants());
        response.setCheckinToken(activity.getCheckinToken());
        response.setSemester(activity.getSemester());
        response.setIsUnlimited(activity.getIsUnlimited());
        LocalDateTime now = LocalDateTime.now();
        String calculatedStatus = activity.getStatus().name();// này là t.thái gốc trong database
        if (activity.getStatus() != Activity.ActivityStatus.CANCELLED) {// chỉ tính khi chưa cancelled
            if (now.isAfter(activity.getEndTime())) {
                calculatedStatus = "COMPLETED";
            } else if (now.isAfter(activity.getStartTime())) {
                calculatedStatus = "ONGOING";
            } else if (now.isAfter(activity.getRegistrationDeadline())) {
                calculatedStatus = "REGISTRATION_CLOSED";
            } else {
                calculatedStatus = "UPCOMING";
            }
        }
        response.setStatus(calculatedStatus);
        response.setCurrentParticipants(activityRegistrationRepository.countStudentsByActivityId(activity.getId()));
        response.setStaffCount(activityRegistrationRepository.countStaffsByActivityId(activity.getId()));
        return response;
    }
    private void mapRequestToEntity(ActivityRequest request, Activity activity) {
        activity.setTitle(request.getTitle());
        activity.setBannerImage(request.getBannerImage());
        activity.setLocation(request.getLocation());
        activity.setActivityType(request.getActivityType());
        activity.setPointReward(request.getPointReward() != null ? request.getPointReward() : 0.0);
        activity.setStartTime(request.getStartTime());
        activity.setEndTime(request.getEndTime());
        activity.setRegistrationDeadline(request.getRegistrationDeadline());
        activity.setMaxStaffParticipants(request.getMaxStaffParticipants());
        activity.setMaxParticipants(request.getMaxParticipants());
        activity.setSemester(request.getSemester());
        activity.setIsUnlimited(request.getIsUnlimited() != null ? request.getIsUnlimited() : false);
    }

    private void validateActivityTime(LocalDateTime start, LocalDateTime end, LocalDateTime deadline) {
        if (deadline.isAfter(start)) {
            throw new IllegalArgumentException("Hạn chót nhận đăng ký phải diễn ra trước thời gian bắt đầu sự kiện.");
        }
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("Thời gian kết thúc sự kiện phải diễn ra sau thời gian bắt đầu.");
        }
    }
    @Transactional
    public Page<ActivityResponse> getAllActivities(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        return activityRepository.findByStatusNot(Activity.ActivityStatus.CANCELLED, pageable)
                .map(this::mapToActivityResponse);
    }
    @Transactional
    public Page<ActivityResponse> getActivitiesForStudent(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        return activityRepository.findByStatusNot(Activity.ActivityStatus.CANCELLED, pageable)
                .map(this::mapToActivityResponse);
    }
    @Transactional
    public Page<ActivityResponse> getActivitiesForStaff(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        return activityRepository.findByStatusNot(Activity.ActivityStatus.CANCELLED, pageable)
                .map(this::mapToActivityResponse);
    }

    @Transactional
    public ActivityResponse createActivity (ActivityRequest request, Long adminId){
        validateActivityTime(request.getStartTime(), request.getEndTime(), request.getRegistrationDeadline());
        Activity activity = new Activity();
        if(Boolean.TRUE.equals(request.getIsUnlimited())){
            activity.setIsUnlimited(true);
            activity.setMaxParticipants(999999);
        }else {
            if (request.getMaxParticipants() == null || request.getMaxParticipants() <= 0)
                throw new IllegalArgumentException("Số lượng tối đa sinh viên đăng kí không thể trống hoặc nhỏ hơn hoặc bằng 0!!!");
            activity.setMaxParticipants(request.getMaxParticipants());
            activity.setIsUnlimited(false);
        }
        activity.setTitle(request.getTitle());
        activity.setBannerImage(request.getBannerImage());
        activity.setLocation(request.getLocation());
        activity.setActivityType(request.getActivityType());
        activity.setPointReward(request.getPointReward());
        activity.setStartTime(request.getStartTime());
        activity.setEndTime(request.getEndTime());
        activity.setRegistrationDeadline(request.getRegistrationDeadline());
        activity.setMaxParticipants(request.getMaxParticipants());
        activity.setStatus(Activity.ActivityStatus.UPCOMING);
        activity.setCheckinToken(UUID.randomUUID().toString());
        activity.setSemester(request.getSemester());
        Activity savedCheckinToken=activityRepository.save(activity);
        return mapToActivityResponse(savedCheckinToken);
    }
    @Transactional
    public ActivityResponse updateActivity(@PathVariable Long id, ActivityRequest request) {
        Activity activity = activityRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy thông tin sự kiện cần sửa"));

        validateActivityTime(request.getStartTime(), request.getEndTime(), request.getRegistrationDeadline());

        long currentRegistered = activityRegistrationRepository.countStudentsByActivityId(id);
        long currentStaffRegistered=activityRegistrationRepository.countStaffsByActivityId(id);
        if (request.getMaxParticipants() < currentRegistered) {
            throw new IllegalArgumentException("Không thể giảm sức chứa tối đa xuống " + request.getMaxParticipants() + " vì đã có " + currentRegistered + " sinh viên ghi danh");
        }
        mapRequestToEntity(request, activity);
        return mapToActivityResponse(activityRepository.save(activity));
    }
    @Transactional
    public void deleteActivity(@PathVariable Long id) {
        Activity activity = activityRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy thông tin sự kiện cần xóa"));
        LocalDateTime now=LocalDateTime.now();
        if (now.isAfter(activity.getStartTime())&& now.isBefore(activity.getEndTime())) {
            throw new IllegalArgumentException("Không thể xóa hoặc hủy sự kiện đang trong quá trình diễn ra!");
        }
        long currentRegistered = activityRegistrationRepository.countStudentsByActivityId(id);
        if (currentRegistered > 0) {
            activity.setStatus(Activity.ActivityStatus.CANCELLED);
            activityRepository.save(activity);
        } else {
            activityRepository.delete(activity);
        }
    }
    @Transactional
    public ActivityRegistration registerActivity(Long activityId, Long userId, String role) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new IllegalArgumentException("Sự kiện không tồn tại"));
        if (activity.getStatus() == Activity.ActivityStatus.CANCELLED) {
            throw new IllegalArgumentException("Sự kiện này đã bị hủy.");
        }
        LocalDateTime now = LocalDateTime.now();
        if (now.isAfter(activity.getStartTime())) {
            throw new IllegalArgumentException("Sự kiện đã diễn ra hoặc đã kết thúc, không thể đăng ký.");
        }
        if (LocalDateTime.now().isAfter(activity.getRegistrationDeadline())) {
            throw new IllegalArgumentException("Đã quá hạn đăng ký");
        }
        ActivityRegistration registration = new ActivityRegistration();
        registration.setActivity(activity);
        registration.setAttendanceStatus(ActivityRegistration.AttendanceStatus.REGISTERED);
        if ("STAFF".equals(role)) {
            int maxStaff = activity.getMaxStaffParticipants() != null ? activity.getMaxStaffParticipants() : 0;
            if (activityRegistrationRepository.countStaffsByActivityId(activityId) >= maxStaff) {
                throw new IllegalArgumentException("Đã đủ số lượng Staff");
            }
            Staff staff=new Staff();
            staff.setId(userId);
            registration.setMember(staff);
            registration.setLeader(null);
            if (activityRegistrationRepository.existsByActivityIdAndStaffId(activityId, userId)) {
                throw new IllegalArgumentException("Bạn đã đăng ký rồi");
            }
        } else if ("STUDENT".equals(role)){
            if (activityRegistrationRepository.countStudentsByActivityId(activityId) >= activity.getMaxParticipants()) {
                throw new IllegalArgumentException("Đã đủ số lượng sinh viên");
            }
            Student student=new Student();
            student.setId(userId);
            registration.setStudent(student);
            if (activityRegistrationRepository.existsByActivityIdAndStudentId(activityId, userId)) {
                throw new IllegalArgumentException("Bạn đã đăng ký rồi");
            }
        }
        else {
            throw new IllegalArgumentException("Vai trò không hợp lệ");
        }
        return activityRegistrationRepository.save(registration);
    }
    public Page<RegistrationDetailResponse> getRegistrationsByActivityId(Long activityId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("registrationTime").descending());
        return activityRegistrationRepository.findDetailsByActivityId(activityId, pageable);
    }
    public Page<StaffRegistrationResponse> getStaffRegistrationsByActivityId(Long activityId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("registrationTime").descending());
        return activityRegistrationRepository.findStaffDetailsByActivityId(activityId, pageable);
    }
    @Transactional
    public List<MyActivityResponse> getMyActivitiesForStaff(Long staffId) {

        return activityRegistrationRepository.findMyActivitiesAsStaff(staffId);
    }
    @Transactional
    public List<MyActivityResponse> getMyActivitiesForStudent(Long studentId) {
        // Truy xuất cơ sở dữ liệu để lấy danh sách sự kiện đã đăng ký của Sinh viên
        return activityRegistrationRepository.findMyActivitiesAsStudent(studentId);
    }
    @Transactional
    public void assignLeader(Long activityId, LeaderRequest request) {
        Staff leaderStaff = staffRepository.findById(request.getTargetStaffId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Staff mục tiêu."));
        ActivityRegistration leaderRegistration = activityRegistrationRepository
                .findByActivityIdAndMemberIdAndAttendanceStatus(
                        activityId,
                        request.getTargetStaffId(),
                        ActivityRegistration.AttendanceStatus.REGISTERED
                )
                .orElseThrow(() -> new RuntimeException("Thao tác thất bại. Nhân sự này không còn trong danh sách đăng ký của sự kiện."));
        List<ActivityRegistration> memberRegistrations = activityRegistrationRepository
                .findAllByActivityIdAndMemberIdInAndAttendanceStatus(
                        activityId,
                        request.getMemberIds(),
                        ActivityRegistration.AttendanceStatus.REGISTERED
                );
        if (memberRegistrations.isEmpty()) {
            throw new RuntimeException("Không có thành viên nào hợp lệ để phân công.");
        }
        for (ActivityRegistration registration : memberRegistrations) {
            registration.setLeader(leaderStaff);
        }
        activityRegistrationRepository.saveAll(memberRegistrations);
    }
    @Transactional
    public String checkinStudentByQR(Long activityId, String scannedQrToken) {
        Activity activity = activityRepository.findById(activityId)
            .orElseThrow(() -> new IllegalArgumentException("Sự kiện không tồn tại"));
        ActivityRegistration registration = activityRegistrationRepository
                .findByActivityIdAndStudentQrToken(activityId, scannedQrToken)
                .orElse(null);
        if(registration==null){
            if (Boolean.TRUE.equals(activity.getIsUnlimited())) {
                Student student = studentRepository.findByQrToken(scannedQrToken)
                        .orElseThrow(() -> new IllegalArgumentException("Mã QR sinh viên không hợp lệ!"));
                registration = new ActivityRegistration();
                registration.setActivity(activity);
                registration.setStudent(student);
                registration.setCheckinTime(LocalDateTime.now());
                registration.setAttendanceStatus(ActivityRegistration.AttendanceStatus.ATTENDED);
                activityRegistrationRepository.save(registration);
            } else {
                throw new IllegalArgumentException("Mã QR không hợp lệ hoặc Sinh viên này chưa đăng ký tham gia sự kiện!");
            }
        }else {
            if (registration.getAttendanceStatus() == ActivityRegistration.AttendanceStatus.ATTENDED) {
                throw new IllegalArgumentException("Sinh viên này đã được điểm danh từ trước!");
            }
            if (registration.getAttendanceStatus() != ActivityRegistration.AttendanceStatus.REGISTERED) {
                throw new IllegalArgumentException("Trạng thái đăng ký không hợp lệ (Sinh viên có thể đã hủy tham gia).");
            }
            registration.setCheckinTime(LocalDateTime.now());
            registration.setAttendanceStatus(ActivityRegistration.AttendanceStatus.ATTENDED);
            activityRegistrationRepository.save(registration);
        }
        CtxhHistory history = new CtxhHistory();
        history.setStudent(registration.getStudent());
        history.setActivity(registration.getActivity());
        history.setPointsEarned(registration.getActivity().getPointReward());
        history.setReason("Sự kiện: " + registration.getActivity().getTitle());
        history.setSemester(registration.getActivity().getSemester());
        ctxhHistoryRepository.save(history);
        return registration.getStudent().getStudentCode();
    }
    @Transactional
    public void checkinStudentByInputCode(Long activityId, Long leaderStaffId, String studentCode) {
        boolean isLeader = activityRegistrationRepository
                .existsByActivityIdAndLeaderId(activityId, leaderStaffId);
        if (!isLeader) {
            throw new IllegalArgumentException("Bạn không có quyền điểm danh thủ công! Chỉ có Leader của sự kiện mới được thực hiện.");
        }
        ActivityRegistration registration = activityRegistrationRepository
                .findByActivityIdAndStudentStudentCode(activityId, studentCode)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy thông tin đăng ký cho mã sinh viên này!"));
        if (registration.getAttendanceStatus() == ActivityRegistration.AttendanceStatus.ATTENDED) {
            throw new IllegalArgumentException("Sinh viên này đã được điểm danh từ trước!");
        }
        if (registration.getAttendanceStatus() != ActivityRegistration.AttendanceStatus.REGISTERED) {
            throw new IllegalArgumentException("Trạng thái đăng ký không hợp lệ (Sinh viên có thể đã hủy tham gia).");
        }
        registration.setCheckinTime(LocalDateTime.now());
        registration.setAttendanceStatus(ActivityRegistration.AttendanceStatus.ATTENDED);
        activityRegistrationRepository.save(registration);

        CtxhHistory history = new CtxhHistory();
        history.setStudent(registration.getStudent());
        history.setActivity(registration.getActivity());
        history.setPointsEarned(registration.getActivity().getPointReward());
        history.setReason("Sự kiện: " + registration.getActivity().getTitle());
        history.setSemester(registration.getActivity().getSemester());

        ctxhHistoryRepository.save(history);
    }
    @Transactional
    public void checkinMemberByLeader(Long activityId, Long leaderId, Long targetMemberId) {
        ActivityRegistration registration = activityRegistrationRepository
                .findByActivityIdAndMemberIdAndLeaderId(activityId, targetMemberId, leaderId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy thành viên, hoặc bạn không có quyền điểm danh cho nhân sự này!"));

        if (registration.getAttendanceStatus() == ActivityRegistration.AttendanceStatus.ATTENDED) {
            throw new IllegalArgumentException("Thành viên này đã được điểm danh từ trước!");
        }
        if (registration.getAttendanceStatus() != ActivityRegistration.AttendanceStatus.REGISTERED) {
            throw new IllegalArgumentException("Trạng thái của thành viên không hợp lệ (Có thể đã hủy đăng ký).");
        }

        registration.setCheckinTime(LocalDateTime.now());
        registration.setAttendanceStatus(ActivityRegistration.AttendanceStatus.ATTENDED);

        activityRegistrationRepository.save(registration);
    }
}
