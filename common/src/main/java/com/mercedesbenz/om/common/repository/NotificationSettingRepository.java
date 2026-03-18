package com.mercedesbenz.om.common.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mercedesbenz.om.common.entity.NotificationSetting;

import jakarta.transaction.Transactional;

public interface NotificationSettingRepository extends JpaRepository<NotificationSetting, Long> {
    Optional<NotificationSetting> findByNotificationType_IdAndBrand_IdAndUserIdAndModule(Long notificationTypeId, Long brandId, String user, String module);
    List<NotificationSetting> findByBrand_IdAndUserIdAndModule(Long brandId, String user, String module);
	
	@Modifying
	@Transactional
	@Query(value = "DELETE FROM order_management.notification_setting ns " 
			+ "WHERE ns.notification_type_id IN :typeId "
			+ "AND ns.brand_id = :brandId", nativeQuery = true)
	void deleteNotificationByTypeAndBrandId(@Param("typeId") List<Long> typeId, @Param("brandId") Long brandId);
}
