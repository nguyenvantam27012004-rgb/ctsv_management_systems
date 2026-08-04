package com.ctsv.backend.repository;

import com.ctsv.backend.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    @Query("SELECT n FROM Notification n WHERE n.status= 'PUBLISHED'")
    Page<Notification> findActiveNotifications(Pageable pageable);
    Optional<Notification> findByIdAndStatus(Integer id, Notification.Status status);
    @Query("SELECT n FROM Notification n WHERE n.status != 'DELETED' ORDER BY n.id DESC")
    Page<Notification> findNotificationsForStudent(Pageable pageable);
}
