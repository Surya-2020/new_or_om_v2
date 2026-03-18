package com.mercedesbenz.om.common.repository;

import com.mercedesbenz.om.common.entity.UserNotification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserNotificationRepository extends JpaRepository<UserNotification, Long> {
    List<UserNotification> findAllByUserIdAndBrandIdAndModuleAndIsReadFalse(String userId, Long brandId, String module);
    List<UserNotification> findAllByUserIdAndIdInAndIsReadFalse(String userId, List<Long> ids);
    List<UserNotification> findAllByUserIdAndModuleAndIsReadFalse(String userId, String module);
    List<UserNotification> findByUserIdAndBrandIdAndModuleAndNotificationTypeIdInAndIsReadFalse(String userId, Long brandId, String module, List<Long> settings);
    Optional<UserNotification> findByUserIdAndBrandIdAndNotificationTypeIdAndModule(String userId, Long brandId, Long typeId, String module);
    Optional<UserNotification> findByUserIdAndBrandIdAndNotificationTypeIdAndModuleAndIsReadFalse(String userId, Long brandId, Long typeId, String module);
	List<UserNotification> findAllByUserIdAndBrandIdAndNotificationTypeIdAndModuleAndIsReadFalse(String userId, Long id, Long id2,
			String module);

	Optional<UserNotification> findByUserIdAndBrandIdAndNotificationTypeIdAndUniqueIdAndModuleAndIsReadFalse(String userId, Long brandId, Long notificationTypeId, Long uniqueId, String module);
	boolean existsByUserIdAndBrandIdAndNotificationTypeIdAndUniqueIdAndModule(String userId, Long brandId, Long notificationTypeId, Long uniqueId, String module);
	 	 
}
