package com.mercedesbenz.om.common.repository;

import com.mercedesbenz.om.common.entity.UserNotificationView;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserNotificationViewRepository extends JpaRepository<UserNotificationView, Long> {
    List<UserNotificationView> findAllByUserId(String userId);
}
