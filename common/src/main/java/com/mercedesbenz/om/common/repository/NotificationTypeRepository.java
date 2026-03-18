package com.mercedesbenz.om.common.repository;

import com.mercedesbenz.om.common.entity.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationTypeRepository extends JpaRepository<NotificationType, Long> {
}
