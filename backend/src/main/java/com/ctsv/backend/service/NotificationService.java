package com.ctsv.backend.service;

import com.ctsv.backend.dto.request.NotificationRequest;
import com.ctsv.backend.dto.response.NotificationResponse;
import com.ctsv.backend.entity.Notification;
import com.ctsv.backend.entity.User;
import com.ctsv.backend.repository.NotificationRepository;
import com.ctsv.backend.repository.UserRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    private NotificationResponse convertToResponse(Notification notification) {
        NotificationResponse res = new NotificationResponse();
        res.setId(notification.getId());
        res.setTitle(notification.getTitle());
        res.setSummary(notification.getSummary());
        res.setContent(notification.getContent());
        res.setThumbnailUrl(notification.getThumbnailUrl());
        res.setStatus(notification.getStatus());
        res.setCreatedAt(notification.getCreatedAt());
        if (notification.getCreatedBy() != null) {
            userRepository.findById(Long.valueOf(notification.getCreatedBy()))
                    .ifPresent(user -> res.setCreatedByFullname(user.getFullName()));
        }

        if (res.getCreatedByFullname() == null) {
            res.setCreatedByFullname("Không xác định");
        }
        return res;
    }

    public Page<NotificationResponse> getAllNotification(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<Notification> activeNotificationsPage = notificationRepository.findActiveNotifications(pageable);
        return activeNotificationsPage.map(notification -> {
            NotificationResponse res = convertToResponse(notification);
            if (notification.getCreatedBy() != null) {
                userRepository.findById(Long.valueOf(notification.getCreatedBy()))
                        .ifPresent(user -> res.setCreatedByFullname(user.getFullName()));
            }
            return res;
        });
    }
    public Page<NotificationResponse> findNotificationsForStudent(int page, int size){
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<Notification> publishedPage = notificationRepository.findNotificationsForStudent(pageable);
        return publishedPage.map(notification -> {
            NotificationResponse res = convertToResponse(notification);
            if (notification.getCreatedBy() != null) {
                userRepository.findById(Long.valueOf(notification.getCreatedBy()))
                        .ifPresent(user -> res.setCreatedByFullname(user.getFullName()));
            }
            return res;
        });
    }
    public Page<NotificationResponse> findNotificationsForStaff(int page, int size){
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<Notification> publishedPage = notificationRepository.findNotificationsForStudent(pageable);
        return publishedPage.map(notification -> {
            NotificationResponse res = convertToResponse(notification);
            if (notification.getCreatedBy() != null) {
                userRepository.findById(Long.valueOf(notification.getCreatedBy()))
                        .ifPresent(user -> res.setCreatedByFullname(user.getFullName()));
            }
            return res;
        });
    }

    @Transactional
    public NotificationResponse createNotification(@Valid NotificationRequest request){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalArgumentException("Lỗi: Bạn chưa đăng nhập hoặc phiên làm việc đã hết hạn!");
        }
        String currentUsername = authentication.getName();
        User user = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new IllegalArgumentException("Lỗi: Không tìm thấy thông tin tài khoản hợp lệ!"));
        Long currentUserId = user.getId();
        String fullname = user.getFullName();
        String summary=request.getSummary();
        if(summary==null||summary.trim().isEmpty()){
            String cleanContent = request.getContent().trim();
            summary = cleanContent.length() > 150 ? cleanContent.substring(0, 147) + "..." : cleanContent;
        }
        Notification notification = new Notification();
        notification.setTitle(request.getTitle().trim());
        notification.setSummary(summary.trim());
        notification.setContent(request.getContent().trim());
        notification.setThumbnailUrl(request.getThumbnailUrl());
        notification.setCreatedBy(Math.toIntExact(currentUserId));
        notification.setStatus(Notification.Status.PUBLISHED);
        Notification saved = notificationRepository.save(notification);
        NotificationResponse response = convertToResponse(saved);
        response.setCreatedByFullname(fullname);
        return response;
    }
    @Transactional
    public void deleteNotification(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Lỗi: Không tìm thấy thông báo hoặc bài viết này đã bị gỡ trước đó!"));
        if (notification.getStatus() == Notification.Status.DELETED) {
            throw new IllegalStateException("Thông báo này đã được xóa từ trước!");
        }
        notification.setStatus(Notification.Status.DELETED);
        notificationRepository.save(notification);
    }
}
