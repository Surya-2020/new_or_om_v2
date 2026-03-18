package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.dto.NotificationDto;
import com.mercedesbenz.om.common.dto.notification.NotificationModel;
import java.util.HashMap;
import java.util.List;

public interface UserNotificationService {
  List<NotificationDto> getLatestNotifications(Long brandId, String user, String module);
  void trigger(String userId);
  HashMap<Long, NotificationModel> sessionUpdate(String userId, String module);

  void saveNotification(Long notificationType, Long brandId,
                          String source, String referenceNumber, Integer counterType);

  String markAsRead(String userId, List<Long> ids);

  String markAllAsRead(String userId, Long brandId, String module);
  void populateNotificationForBuildabilityCheckSuccess(Long brandId, int entries);
  void populateNotificationForOrderConfirmationFailure(Long brandId,int entries);
}
