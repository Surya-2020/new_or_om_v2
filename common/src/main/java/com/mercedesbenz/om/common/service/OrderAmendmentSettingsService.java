package com.mercedesbenz.om.common.service;
import java.util.List;

import com.mercedesbenz.om.common.dto.BrandAmendmentSettingsDto;
import com.mercedesbenz.om.common.entity.OrderAmendmentSettings;

public interface OrderAmendmentSettingsService {

  OrderAmendmentSettings getOrderAmendmentSettings(Long brandId);

  Long updateOrderAmendmentSettings(OrderAmendmentSettings orderAmendmentSettings, Long brandId);

  BrandAmendmentSettingsDto getAmendmentSettings(Long brandId);

  List<OrderAmendmentSettings> getOrderAmendmentSettingsList();
} 
