package com.corazonmio.cupido.domain.notification;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.corazonmio.cupido.domain.notification.entity.CupidoNotification;

public interface CupidoNotificationRepository extends JpaRepository<CupidoNotification, UUID> {
    List<CupidoNotification> findByUser_UserIdOrderByCreatedAtDesc(UUID userId);
    Optional<CupidoNotification> findByNotificationIdAndUser_UserId(UUID notificationId, UUID userId);
}
