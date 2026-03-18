package com.mercedesbenz.om.common.service.impl;

import static com.mercedesbenz.om.common.util.OmConstants.MDD_BUILDABILITY_CHECK_MSG;
import static com.mercedesbenz.om.common.util.OmConstants.MDD_CURRENT_MSG;
import static com.mercedesbenz.om.common.util.OmConstants.MDD_CURRENT_BULK_ORDER_MSG;
import static com.mercedesbenz.om.common.util.OmConstants.OA_CURRENT_MSG;
import static com.mercedesbenz.om.common.util.OmConstants.SOD_CURRENT_MSG;
import static com.mercedesbenz.om.common.util.OmConstants.SOD_FAILED_ORDER_CONFIRMATION_MSG;

import java.time.ZonedDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import org.springframework.stereotype.Service;
import static java.util.Objects.nonNull;
import com.mercedesbenz.om.common.dto.NotificationDto;
import com.mercedesbenz.om.common.dto.notification.NotificationModel;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Notification;
import com.mercedesbenz.om.common.entity.NotificationType;
import com.mercedesbenz.om.common.entity.UserNotification;
import com.mercedesbenz.om.common.entity.UserNotificationView;
import com.mercedesbenz.om.common.repository.BrandRepository;
import com.mercedesbenz.om.common.repository.BulkOrderDetailsRepository;
import com.mercedesbenz.om.common.repository.BulkOrderMasterRepository;
import com.mercedesbenz.om.common.repository.NotificationRepository;
import com.mercedesbenz.om.common.repository.NotificationTypeRepository;
import com.mercedesbenz.om.common.repository.UserNotificationRepository;
import com.mercedesbenz.om.common.repository.UserNotificationViewRepository;
import com.mercedesbenz.om.common.service.NotificationSettingService;
import com.mercedesbenz.om.common.service.UserNotificationService;


import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public record UserNotificationServiceImpl(
        NotificationRepository notificationRepository,
        UserNotificationRepository userNotificationRepository,
        NotificationSettingService notificationSettingService,
        NotificationTypeRepository notificationTypeRepository,
        UserNotificationViewRepository userNotificationViewRepository,
        BrandRepository brandRepository,BulkOrderDetailsRepository bulkOrderDetailsRepository, BulkOrderMasterRepository bulkOrderMasterRepository
) implements UserNotificationService {

    @Override
    public List<NotificationDto> getLatestNotifications(Long brandId, String userId, String module) {
        var userNotificationList = getUserNotifications(userId, brandId, module);
        return userNotificationList.stream()
                .filter(userNotification ->
                        userNotification.getNotificationType()
                                .getNotificationCategory() == 1
                        ||  userNotification.getCount() != 0)
                .map(userNotification -> NotificationDto.builder()
                        .id(userNotification.getId())
                        .content(getNotificationMessage(userNotification))
                        .isRead(userNotification.getIsRead())
                        .createdDate(userNotification.getLastModifiedDate()
                                .toLocalDateTime().toString())
                        .metaData(getMetaInfo(userNotification))
                        .build()
                )
                .sorted(Comparator.comparing(NotificationDto::getCreatedDate).reversed())
                .toList();
    }

    private String getMetaInfo(UserNotification userNotification) {
		if(userNotification.getNotificationType()
                                .getNotificationCategory() ==4) {
			return userNotification.getCount().toString();
		}
		return null;
	}

	private List<UserNotification> getUserNotifications(String userId,
                                                        Long brandId,
                                                        String module) {
        var settings = notificationSettingService.getCurrentSettings(brandId, userId, module);
        return userNotificationRepository.findByUserIdAndBrandIdAndModuleAndNotificationTypeIdInAndIsReadFalse(
                userId, brandId, module, settings
        );
    }

    private String getNotificationMessage(UserNotification userNotification) {
        var type = Math.toIntExact(userNotification.getNotificationType().getId());
        var count = userNotification.getCount();
        return switch (type) {
            case 1 -> MDD_CURRENT_MSG + count + " Portfolio Models in Test Status red (Test not successful)";
            case 2 -> MDD_CURRENT_MSG + count + " Portfolio Models in Test Status grey (Test not executed)";
            case 3 -> "MDD - Factory Data Updates via Retrieve Options available";
            case 4 -> MDD_CURRENT_MSG + count + " Portfolio Models that become invalid in less than 30 days";
            case 5 -> MDD_CURRENT_MSG + count + " New Portfolio Models available";
            case 6 -> SOD_CURRENT_MSG + count + " orders in status grey: New order request received";
            case 7 -> SOD_CURRENT_MSG + count + " orders in status red: Invalid order";
            case 8 -> SOD_CURRENT_MSG + count + " orders in status red: Vehicle not buildable";
            case 9 -> SOD_CURRENT_MSG + count + " orders in status red: Order transmission failed";
            case 10 -> SOD_CURRENT_MSG + count + " orders in status orange: Config changed";
            case 11 -> SOD_CURRENT_MSG + count + " orders in status: Delivery Date changed";
            case 12 -> "DPD - Delivery Plan approved by customer";
            case 13 -> "DPD - New Delivery Plan change request sent by customer";
            case 14 -> "DPD - New or updated Delivery Plan available";
            case 15 -> SOD_CURRENT_MSG + count + " orders in status orange: New deal required";
            case 16 -> SOD_CURRENT_MSG + count + " orders in status yellow: (New order request received, GC # pending)";
            case 17 -> SOD_CURRENT_MSG + count + " orders in status red: Order validation failed";
            case 18 -> SOD_CURRENT_MSG + count + " orders in status red: Workbox";
            case 19 -> SOD_CURRENT_MSG + count + " orders in status red: Factory order not confirmed";
            case 20 -> OA_CURRENT_MSG + count +" orders in status Amendment Declined";
            case 21 -> OA_CURRENT_MSG + count +" orders approaching the freeze point for Type Change";
            case 22 -> OA_CURRENT_MSG + count +" orders approaching the freeze point for Configuration Change";
            case 23 -> MDD_CURRENT_BULK_ORDER_MSG ;
            case 24 -> MDD_BUILDABILITY_CHECK_MSG + getCount(count) +" bulk order is in green status";
	  	    case 25 -> SOD_FAILED_ORDER_CONFIRMATION_MSG + count + " order(s) failed due to an issue.";
            default -> "";
        };
    }

    private int getCount(Integer count) {
    	var masterId=Long.valueOf(count);
    	if(bulkOrderMasterRepository.existsByIdAndIsActiveTrue(masterId)) {
    		return (int) bulkOrderDetailsRepository.getBulkOrderDetailsCountAndActive(masterId);
    	}
		return  (int) bulkOrderDetailsRepository.getBulkOrderDetailsCount(masterId);
	}

	@Override
    public void trigger(String userId) {
        var userNotificationViews = userNotificationViewRepository.findAllByUserId(userId);
        userNotificationViews.forEach(
                userNotificationView -> {
                    var optionalBrand = brandRepository.findById(
                            userNotificationView.getBrandId()
                    );
                    var optionalNotificationType = notificationTypeRepository.findById(
                            userNotificationView.getNotificationTypeId()
                    );
                    if(optionalBrand.isPresent() &&
                        optionalNotificationType.isPresent()) {
                        var brand = optionalBrand.get();
                        var notificationType = optionalNotificationType.get();
                        saveUserNotification(
                                userId, brand, notificationType, userNotificationView
                        );
                    }
                }
        );
    }

    @Override
    public HashMap<Long, NotificationModel> sessionUpdate(String userId, String module) {
        var userNotifications = userNotificationRepository.findAllByUserIdAndModuleAndIsReadFalse(userId, module);
        HashMap<Long, NotificationModel> map = new HashMap<>();
        HashMap<Long, List<Long>> settingsMap = new HashMap<>();
        userNotifications.forEach(
                userNotification -> {
                    if(userNotification.getNotificationType()
                            .getNotificationCategory() == 1
                    || userNotification.getCount() != 0) {
                        var brand = userNotification.getBrand();
                        var brandId = brand.getId();
                        var notificationTypeId = userNotification.getNotificationType().getId();
                        List<Long> settings;
                        if (settingsMap.containsKey(brandId)) {
                            settings = settingsMap.get(brandId);
                        } else {
                            settings = notificationSettingService.getCurrentSettings(brandId, userId, module);
                            settingsMap.put(brandId, settings);
                        }
                        if (settings.contains(notificationTypeId)) {
                            var notificationModel = map.getOrDefault(brandId, NotificationModel.builder()
                                    .brandId(brandId)
                                    .brandName(brand.getName())
                                    .count(0)
                                    .build());
                            notificationModel.setCount(notificationModel.getCount() + 1);
                            map.put(brandId, notificationModel);
                        }
                    }
                }
        );
        return map;
    }

    public void saveUserNotification(String userId, Brand brand,
                                     NotificationType notificationType,
                                     UserNotificationView userNotificationView) {
        var notificationCategory = notificationType.getNotificationCategory();
        var isRead = userNotificationView.getIsRead();
        var count = userNotificationView.getCount();
        var module = userNotificationView.getModule();
        if(notificationCategory == 3) {
            var optionalUserNotification = userNotificationRepository.findByUserIdAndBrandIdAndNotificationTypeIdAndModuleAndIsReadFalse(
                    userId, brand.getId(), notificationType.getId(), module
            );
            
            if(optionalUserNotification.isPresent()) {
                var userNotification = optionalUserNotification.get();
                var existingCount = userNotification.getCount();
                userNotification.setCount(existingCount + count);
                userNotificationRepository.save(userNotification);
            } else {
            	  saveUserNotification(userId, brand, notificationType, isRead, count, module);
            }
		} else if (notificationCategory == 4) {
			var optionalUserNotification= userNotificationRepository.findByUserIdAndBrandIdAndNotificationTypeIdAndUniqueIdAndModuleAndIsReadFalse(userId,
							brand.getId(), notificationType.getId(), Long.valueOf(count), module);
			if (optionalUserNotification.isEmpty()) {
				var isExist = userNotificationRepository.existsByUserIdAndBrandIdAndNotificationTypeIdAndUniqueIdAndModule(userId,
								brand.getId(), notificationType.getId(), Long.valueOf(count), module);
				if (!isExist) {
					saveUserNotificationWithUniqueId(userId, brand, notificationType, isRead, count, module);
				}
			}
		}       
        else {
            var optionalUserNotification = userNotificationRepository.findByUserIdAndBrandIdAndNotificationTypeIdAndModule(
                    userId, brand.getId(), notificationType.getId(), module
            );
            if(optionalUserNotification.isPresent()) {
                var userNotification = optionalUserNotification.get();
                userNotification.setCount(count);
                userNotification.setIsRead(false);
                userNotificationRepository.save(userNotification);
            } else {
                saveUserNotification(userId, brand, notificationType, isRead, count, module);
            }

        }
    }


	private void saveUserNotificationWithUniqueId(String userId, Brand brand, NotificationType notificationType,
			Boolean isRead, Integer count, String module) {
    	  userNotificationRepository.save(UserNotification.builder()
                  .userId(userId)
                  .brand(brand)
                  .notificationType(notificationType)
                  .isRead(isRead)
                  .count(count)
                  .module(module)
                  .uniqueId(Long.valueOf(count))
                  .build());
	}

	private void saveUserNotification(String userId, Brand brand,
                                  NotificationType notificationType,
                                  Boolean isRead, Integer count, String module){
        userNotificationRepository.save(UserNotification.builder()
                .userId(userId)
                .brand(brand)
                .notificationType(notificationType)
                .isRead(isRead)
                .count(count)
                .module(module)
                .build());
    }

    @Override
    public void saveNotification(Long typeId, Long brandId,
                                 String source, String referenceNumber,
                                 Integer notificationCategory) {
        var optionalNotificationType = notificationTypeRepository.findById(typeId);
        var optionalBrand = brandRepository.findById(brandId);
        if(optionalNotificationType.isPresent() && optionalBrand.isPresent()) {
            var notificationType = optionalNotificationType.get();
            var brand = optionalBrand.get();
            if(notificationCategory == 3) {
                saveNotification(notificationType, brand, source, referenceNumber, notificationCategory);
            }else if(notificationCategory == 4) {
                saveNotification(notificationType, brand, source, referenceNumber, notificationCategory);
            }     
            else {
                var optionalNotification = notificationRepository.findByBrandIdAndNotificationTypeId(
                        brandId, typeId
                );
                if(optionalNotification.isPresent()) {
                    var notification = optionalNotification.get();
                    
                    if(notificationCategory==1 || isOrderConfirmationType(notification) ||
                            !notification.getReferenceNumber().equals(referenceNumber)) {
                        notification.setReferenceNumber(referenceNumber);
                        notification.setLastModifiedDate(ZonedDateTime.now());
                        notificationRepository.save(notification);
                    }
                } else {
                    saveNotification(notificationType, brand, source, referenceNumber, notificationCategory);
                }

            }
        }
    }



	private boolean isOrderConfirmationType(Notification notification) {	
		return nonNull(notification.getNotificationType()) && notification.getNotificationType().getId() ==25l;
	}

	private void saveNotification(NotificationType type, Brand brand,
                             String source, String referenceNumber,
                             Integer notificationCategory){
        notificationRepository.save(Notification.builder()
                .notificationType(type)
                .referenceNumber(referenceNumber)
                .source(source)
                .brand(brand)
                .notificationCategory(notificationCategory)
                .build());
    }

    @Override
    public String markAsRead(String userId, List<Long> ids) {
        var userNotifications = userNotificationRepository.findAllByUserIdAndIdInAndIsReadFalse(userId, ids);
        userNotifications.forEach(n -> n.setIsRead(true));
        userNotificationRepository.saveAll(userNotifications);
        return "Marked as read successfully";
    }

    @Override
    public String markAllAsRead(String userId, Long brandId, String module) {
        var userNotifications = userNotificationRepository.findAllByUserIdAndBrandIdAndModuleAndIsReadFalse(
                userId, brandId, module
        );
        userNotifications.forEach(n -> n.setIsRead(true));
        userNotificationRepository.saveAll(userNotifications);
        return "Marked all as read successfully";
    }

    @Override
    public void populateNotificationForBuildabilityCheckSuccess(Long brandId, int entries) {
        log.info("Notification trigger for buildability check success for bulk orders has started");
        saveNotification(24L, brandId, "Bulk Order Buildability Check", String.valueOf(entries), 4);
    }
    
    @Override
	public void populateNotificationForOrderConfirmationFailure(Long brandId, int entries) {
		log.info("Notification trigger for automated order confirmation failure has started");
		saveNotification(25L, brandId, "Failed Automated order confirmation", String.valueOf(entries), 2);

	}
}
