package com.ctsv.backend.service;

import com.ctsv.backend.dto.request.ActivityRequest;
import com.ctsv.backend.dto.response.ActivityResponse;
import com.ctsv.backend.dto.response.MyActivityResponse;
import com.ctsv.backend.dto.response.MySupportActivityResponse;
import com.ctsv.backend.dto.response.RegistrationDetailResponse;
import com.ctsv.backend.entity.*;
import com.ctsv.backend.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ActivityService {
    private final ActivityRepository activityRepository;
    private final ActivityRegistrationRepository activityRegistrationRepository;
    private final CtxhHistoryRepository ctxhHistoryRepository;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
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
        if (activity.getAssignedAssistants() != null) {
            response.setAssignedAssistantIds(activity.getAssignedAssistants().stream()
                    .map(Student::getId)
                    .collect(Collectors.toList()));
            response.setAssignedAssistantNames(activity.getAssignedAssistants().stream()
                    .map(s -> s.getUser() != null ? s.getUser().getFullName() : "Không tên")
                    .collect(Collectors.toList()));
        }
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
        activity.setMaxParticipants(request.getMaxParticipants());
        activity.setSemester(request.getSemester());
        activity.setIsUnlimited(request.getIsUnlimited() != null ? request.getIsUnlimited() : false);
        if (request.getAssignedAssistantIds() != null && !request.getAssignedAssistantIds().isEmpty()) {
            List<Student> assistants = studentRepository.findAllById(request.getAssignedAssistantIds());
            activity.setAssignedAssistants(assistants);
        } else {
            activity.setAssignedAssistants(new ArrayList<>());
        }
    }

    private void validateActivityTime(LocalDateTime start, LocalDateTime end, LocalDateTime deadline, Boolean isUnlimited) {
        if (Boolean.TRUE.equals(isUnlimited)) {
            if (end.isBefore(start)) {
                throw new IllegalArgumentException("Thời gian kết thúc sự kiện phải diễn ra sau thời gian bắt đầu.");
            }
        } else {
            if (deadline == null) {
                throw new IllegalArgumentException("Hạn chót nhận đăng ký không được để trống đối với sự kiện giới hạn.");
            }
            if (deadline.isAfter(start)) {
                throw new IllegalArgumentException("Hạn chót nhận đăng ký phải diễn ra trước thời gian bắt đầu sự kiện.");
            }
            if (end.isBefore(start)) {
                throw new IllegalArgumentException("Thời gian kết thúc sự kiện phải diễn ra sau thời gian bắt đầu.");
            }
        }
    }
    @Transactional
    public Page<ActivityResponse> getAllActivities(String keyword,int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        String searchKey = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null;
        return activityRepository.searchActivities(Activity.ActivityStatus.CANCELLED, searchKey, pageable)
                .map(this::mapToActivityResponse);
    }
    @Transactional
    public Page<ActivityResponse> getActivitiesForStudent(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        return activityRepository.findByStatusNot(Activity.ActivityStatus.CANCELLED, pageable)
                .map(this::mapToActivityResponse);
    }
    @Transactional
    public ActivityResponse createActivity (ActivityRequest request, Long adminId){
        LocalDateTime deadline = request.getRegistrationDeadline();
        if (Boolean.TRUE.equals(request.getIsUnlimited())) {
            deadline = request.getStartTime();
        }
        validateActivityTime(request.getStartTime(), request.getEndTime(), deadline, request.getIsUnlimited());
        Activity activity = new Activity();
        if(Boolean.TRUE.equals(request.getIsUnlimited())){
            activity.setIsUnlimited(true);
            activity.setMaxParticipants(999999);
            activity.setRegistrationDeadline(request.getStartTime());
        }else {
            if (request.getMaxParticipants() == null || request.getMaxParticipants() <= 0)
                throw new IllegalArgumentException("Số lượng tối đa sinh viên đăng kí không thể trống hoặc nhỏ hơn hoặc bằng 0!!!");
            activity.setMaxParticipants(request.getMaxParticipants());
            activity.setIsUnlimited(false);
            activity.setRegistrationDeadline(request.getRegistrationDeadline());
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
        if (request.getAssignedAssistantIds() != null && !request.getAssignedAssistantIds().isEmpty()) {
            List<Student> assistants = studentRepository.findAllById(request.getAssignedAssistantIds());
            activity.setAssignedAssistants(assistants);
        } else {
            activity.setAssignedAssistants(new ArrayList<>());
        }
        Activity savedActivity = activityRepository.save(activity);
        return mapToActivityResponse(savedActivity);
    }
    @Transactional
    public ActivityResponse updateActivity(@PathVariable Long id, ActivityRequest request) {
        Activity activity = activityRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy thông tin sự kiện cần sửa"));

        validateActivityTime(request.getStartTime(), request.getEndTime(), request.getRegistrationDeadline(), request.getIsUnlimited());
        long currentRegistered = activityRegistrationRepository.countStudentsByActivityId(id);
        if (!Boolean.TRUE.equals(request.getIsUnlimited()) && request.getMaxParticipants() < currentRegistered) {
            throw new IllegalArgumentException("Không thể giảm sức chứa tối đa xuống " + request.getMaxParticipants() + " vì đã có " + currentRegistered + " sinh viên ghi danh");
        }
        mapRequestToEntity(request, activity);
        if (Boolean.TRUE.equals(request.getIsUnlimited())) {
            activity.setRegistrationDeadline(request.getStartTime());
        }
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
        if (Boolean.TRUE.equals(activity.getIsUnlimited())) {
            throw new IllegalArgumentException("Sự kiện này mở cửa tự do! Bạn không cần đăng ký trước, chỉ cần đến quét mã QR tham dự để nhận điểm.");
        }
        LocalDateTime now = LocalDateTime.now();
        if (now.isAfter(activity.getStartTime())) {
            throw new IllegalArgumentException("Sự kiện đã diễn ra hoặc đã kết thúc, không thể đăng ký.");
        }
        if (LocalDateTime.now().isAfter(activity.getRegistrationDeadline())) {
            throw new IllegalArgumentException("Đã quá hạn đăng ký");
        }
        if (!"STUDENT".equals(role)) {
            throw new IllegalArgumentException("Thao tác không hợp lệ. Chỉ có Sinh viên mới được đăng ký tham gia tuyến đường này!");
        }
        if (activityRegistrationRepository.countStudentsByActivityId(activityId) >= activity.getMaxParticipants()) {
            throw new IllegalArgumentException("Sự kiện đã đủ số lượng sinh viên tham gia!");
        }
        if (activityRegistrationRepository.existsByActivityIdAndStudentId(activityId, userId)) {
            throw new IllegalArgumentException("Bạn đã đăng ký tham gia sự kiện này rồi!");
        }
        ActivityRegistration registration = new ActivityRegistration();
        registration.setActivity(activity);
        registration.setAttendanceStatus(ActivityRegistration.AttendanceStatus.REGISTERED);
        Student student = new Student();
        student.setId(userId);
        registration.setStudent(student);
        return activityRegistrationRepository.save(registration);
    }
    public Page<RegistrationDetailResponse> getRegistrationsByActivityId(Long activityId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("registrationTime").descending());
        return activityRegistrationRepository.findDetailsByActivityId(activityId, pageable);
    }
    @Transactional
    public List<MyActivityResponse> getMyActivitiesForStudent(Long studentId) {
        return activityRegistrationRepository.findMyActivitiesAsStudent(studentId);
    }
    @Transactional
    public String checkinStudentByQR(Long activityId, String scannedQrToken) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User executor = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Không xác định được người điểm danh"));
        Activity activity = activityRepository.findById(activityId)
            .orElseThrow(() -> new IllegalArgumentException("Sự kiện không tồn tại"));
        boolean isAdmin = executor.getRole().getRoleName().equals("ROLE_ADMIN");
        if (!isAdmin) {
            Student assistant = studentRepository.findByUserUsername(username)
                    .orElseThrow(() -> new IllegalArgumentException("Bạn không có quyền điểm danh!"));
            if (!activity.getAssignedAssistants().contains(assistant)) {
                throw new IllegalArgumentException("Bạn không được phân công hỗ trợ sự kiện này!");
            }
        }
        /*LocalDateTime now = LocalDateTime.now();
        LocalDateTime startTime = activity.getStartTime();
        LocalDateTime allowStart = startTime.plusMinutes(30);
        if(now.isAfter(allowStart)){
            throw new IllegalArgumentException("Cổng điểm danh chỉ mở từ khoảng bắt đầu đến 30 phút sau");
           minus là trừ đi
        }*/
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
                throw new IllegalArgumentException("Trạng thái đăng ký không hợp lệ");
            }
            registration.setCheckinTime(LocalDateTime.now());
            registration.setCheckedInByUser(executor);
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
    public void checkinStudentByInputCode(Long activityId, String studentCode) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User executor = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng"));
        boolean isAdmin = executor.getRole().getRoleName().equals("ROLE_ADMIN");
        Activity activity=activityRepository.findById(activityId).orElseThrow(()->new IllegalArgumentException("Sự kiện không tồn tại!!"));
        if (!isAdmin) {
            Student currentStudent = studentRepository.findByUserUsername(username)
                    .orElseThrow(() -> new IllegalArgumentException("Bạn không có quyền!"));
            if (!activity.getAssignedAssistants().contains(currentStudent)) {
                throw new IllegalArgumentException("Bạn không được phân công hỗ trợ sự kiện này!");
            }
        }
        ActivityRegistration registration = activityRegistrationRepository
                .findByActivityIdAndStudentStudentCode(activityId, studentCode)
                .orElse(null);
        if(registration==null){
            if (Boolean.TRUE.equals(activity.getIsUnlimited())) {
                Student student = studentRepository.findByStudentCode(studentCode)
                        .orElseThrow(() -> new IllegalArgumentException("Mã số sinh viên không hợp lệ!"));
                registration = new ActivityRegistration();
                registration.setActivity(activity);
                registration.setStudent(student);
                registration.setCheckinTime(LocalDateTime.now());
                registration.setCheckedInByUser(executor);
                registration.setAttendanceStatus(ActivityRegistration.AttendanceStatus.ATTENDED);
                activityRegistrationRepository.save(registration);
            } else {
                throw new IllegalArgumentException("Sinh viên này chưa đăng ký tham gia sự kiện!");
            }
        }else{
            if (registration.getAttendanceStatus() == ActivityRegistration.AttendanceStatus.ATTENDED) {
                throw new IllegalArgumentException("Sinh viên này đã được điểm danh từ trước!");
            }
            if (registration.getAttendanceStatus() != ActivityRegistration.AttendanceStatus.REGISTERED) {
                throw new IllegalArgumentException("Trạng thái đăng ký không hợp lệ (Sinh viên có thể đã hủy tham gia).");
            }
            registration.setCheckinTime(LocalDateTime.now());
            registration.setAttendanceStatus(ActivityRegistration.AttendanceStatus.ATTENDED);
            registration.setCheckedInByUser(executor);
            activityRegistrationRepository.save(registration);
        }
        boolean historyExists = ctxhHistoryRepository.existsByStudentIdAndActivityId(
                registration.getStudent().getId(),
                activity.getId()
        );
        if(!historyExists) {
            CtxhHistory history = new CtxhHistory();
            history.setStudent(registration.getStudent());
            history.setActivity(registration.getActivity());
            history.setPointsEarned(registration.getActivity().getPointReward());
            history.setReason("Sự kiện: " + registration.getActivity().getTitle());
            history.setSemester(registration.getActivity().getSemester());
            ctxhHistoryRepository.save(history);
        }
    }
    @Transactional
    public void assignAssistantsToActivity(Long activityId, List<Long> studentIds) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new IllegalArgumentException("Sự kiện không tồn tại"));
        if (studentIds != null && !studentIds.isEmpty()) {
            List<Student> students = studentRepository.findAllById(studentIds);
            activity.setAssignedAssistants(students);
        } else {
            activity.setAssignedAssistants(new ArrayList<>());
        }
        activityRepository.save(activity);
    }
    @Transactional
    public Page<MySupportActivityResponse> getMySupportActivities(String username, Pageable pageable) {
        Student student = studentRepository.findByUserUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sinh viên"));
        Page<Activity> activities = activityRepository.findByAssignedAssistants_Id(student.getId(), pageable);
        return activities.map(a -> new MySupportActivityResponse(
                a.getId(),
                a.getTitle(),
                a.getLocation()
        ));
    }
    @Scheduled(cron = "0 */5 * * * *")// 5p là load lại 1 lần
    @Transactional
    public void autoUpdateExpiredActivitiesAndAttendance() {
        LocalDateTime now = LocalDateTime.now();
        List<Activity> expiredActivities = activityRepository.findAllByEndTimeBeforeAndStatusNotIn(now,
                List.of(Activity.ActivityStatus.CANCELLED, Activity.ActivityStatus.COMPLETED)
        );
        if (expiredActivities.isEmpty()) {
            return;
        }
        for (Activity activity : expiredActivities) {
            activity.setStatus(Activity.ActivityStatus.COMPLETED);
            activityRepository.save(activity);
            int updatedCount = activityRegistrationRepository.updateStatusToAbsentForActivity(activity.getId());
        }
    }
}
