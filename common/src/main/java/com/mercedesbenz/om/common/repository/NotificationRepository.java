package com.mercedesbenz.om.common.repository;

import com.mercedesbenz.om.common.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    Optional<Notification> findByBrandIdAndNotificationTypeId(Long brandId, Long typeId);
}
