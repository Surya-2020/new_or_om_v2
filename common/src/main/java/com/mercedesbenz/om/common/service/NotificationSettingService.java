package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.dto.SettingToggleDto;
import com.mercedesbenz.om.common.entity.OrderAmendmentSettings;

import java.util.List;

public interface NotificationSettingService {
  List<Long> getCurrentSettings(Long brandId, String user, String module);
  String toggleSettings(List<SettingToggleDto> settings, Long brandId, String user, String module);
  void updateOrderAmendmentNotificationSetting(OrderAmendmentSettings newOrderAmendmentSettings);
}
