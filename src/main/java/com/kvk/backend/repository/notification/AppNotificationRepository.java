package com.kvk.backend.repository.notification;

import com.kvk.backend.model.notification.AppNotification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AppNotificationRepository extends JpaRepository<AppNotification, Long> {
    List<AppNotification> findByUser_IdOrderByCreatedAtDesc(UUID userId);
}
