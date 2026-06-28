package com.ctsv.backend.service;

import com.ctsv.backend.dto.request.ActivityRequest;
import com.ctsv.backend.dto.response.ActivityResponse;
import com.ctsv.backend.dto.response.RegistrationDetailResponse;
import com.ctsv.backend.entity.Activity;
import com.ctsv.backend.entity.ActivityRegistration;
import com.ctsv.backend.repository.ActivityRegistrationRepository;
import com.ctsv.backend.repository.ActivityRepository;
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
        //thực hiện tính toán trạng thái động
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
    public ActivityResponse createActivity (ActivityRequest request, Long adminId){
        validateActivityTime(request.getStartTime(), request.getEndTime(), request.getRegistrationDeadline());
        if(request.getMaxParticipants()==null||request.getMaxParticipants() <=0)
            throw new IllegalArgumentException("Số lượng tối đa sinh viên đăng kí không thể trống hoặc nhỏ hơn hoặc bằng 0!!!");
        if(request.getMaxStaffParticipants()==null||request.getMaxStaffParticipants() <=0)
            throw new IllegalArgumentException("Số lượng tối đa tình nguyện viên đăng kí không thể trống hoặc nhỏ hơn hoặc bằng 0!!!");
        Activity activity= new Activity();
        activity.setTitle(request.getTitle());
        activity.setBannerImage(request.getBannerImage());
        activity.setLocation(request.getLocation());
        activity.setActivityType(request.getActivityType());
        activity.setPointReward(request.getPointReward());
        activity.setStartTime(request.getStartTime());
        activity.setEndTime(request.getEndTime());
        activity.setRegistrationDeadline(request.getRegistrationDeadline());
        activity.setMaxStaffParticipants(request.getMaxStaffParticipants());
        activity.setMaxParticipants(request.getMaxParticipants());
        activity.setStatus(Activity.ActivityStatus.UPCOMING);
        activity.setCheckinToken(UUID.randomUUID().toString());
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
        if (request.getMaxStaffParticipants() < currentStaffRegistered) {
            throw new IllegalArgumentException("Không thể giảm số tình nguyện viên tối đa xuống " + request.getMaxStaffParticipants() + " vì đã có " + currentStaffRegistered + "tình nguyện viên đã tham gia");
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
        registration.setActivityId(activityId);
        registration.setAttendanceStatus(ActivityRegistration.AttendanceStatus.REGISTERED);
        if ("STAFF".equals(role)) {
            if (activityRegistrationRepository.countStaffsByActivityId(activityId) >= activity.getMaxStaffParticipants()) {
                throw new IllegalArgumentException("Đã đủ số lượng Staff");
            }
            registration.setMemberId(userId);
            registration.setLeaderId(null);
            if (activityRegistrationRepository.existsByActivityIdAndStaffId(activityId, userId)) {
                throw new IllegalArgumentException("Bạn đã đăng ký rồi");
            }
        } else if ("STUDENT".equals(role)){
            if (activityRegistrationRepository.countStudentsByActivityId(activityId) >= activity.getMaxParticipants()) {
                throw new IllegalArgumentException("Đã đủ số lượng sinh viên");
            }
            registration.setStudentId(userId);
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
}
