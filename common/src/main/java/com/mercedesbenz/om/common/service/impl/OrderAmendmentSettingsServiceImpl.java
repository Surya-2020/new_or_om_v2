package com.mercedesbenz.om.common.service.impl;

import static java.util.Objects.isNull;

import java.util.List;

import com.mercedesbenz.om.common.validator.OrderAmendmentSettingsValidator;
import com.mercedesbenz.om.common.validator.OrderAmendmentValidator;
import org.springframework.stereotype.Service;

import com.mercedesbenz.om.common.dto.BrandAmendmentSettingsDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.OrderAmendmentSettings;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.repository.OrderAmendmentSettingsRepository;
import com.mercedesbenz.om.common.service.BrandService;
import com.mercedesbenz.om.common.service.NotificationSettingService;
import com.mercedesbenz.om.common.service.OrderAmendmentSettingsService;
import com.mercedesbenz.om.common.util.SalesOrderUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderAmendmentSettingsServiceImpl implements OrderAmendmentSettingsService {

  private final OrderAmendmentSettingsRepository orderAmendmentSettingsRepository;
  private final BrandService brandService;
  private final NotificationSettingService notificationSettingService;

  @Override
  public OrderAmendmentSettings getOrderAmendmentSettings(Long brandId) {
    return orderAmendmentSettingsRepository.findByBrand_Id(brandId);
  }

  @Override
  public Long updateOrderAmendmentSettings(OrderAmendmentSettings newOrderAmendmentSettings, Long brandId) {
    OrderAmendmentSettingsValidator.validateOrderAmendmentSettings(newOrderAmendmentSettings);
    OrderAmendmentSettings orderAmendmentSettings = orderAmendmentSettingsRepository.findByBrand_Id(brandId);
    Brand brand = brandService.findById(brandId);
    if(isNull(orderAmendmentSettings))
    {
      log.error("Order amendment settings missing for brand {}", brand.getName());
      throw new EntityNotFoundException("Order amendment settings missing for brand "+brand.getName());
    }
    newOrderAmendmentSettings.setId(orderAmendmentSettings.getId());
    newOrderAmendmentSettings.setBrand(brand);
    orderAmendmentSettingsRepository.save(newOrderAmendmentSettings);
    log.info("Order Amendment Notification settings reset using Order amendment settings for brand {}", brandId);
    notificationSettingService.updateOrderAmendmentNotificationSetting(newOrderAmendmentSettings);
    return newOrderAmendmentSettings.getId();
  }

  @Override
  public BrandAmendmentSettingsDto getAmendmentSettings(Long brandId) {
    OrderAmendmentSettings orderAmendmentSettings = orderAmendmentSettingsRepository.findByBrand_Id(brandId);
    return BrandAmendmentSettingsDto.builder()
            .configChangeEnabled(SalesOrderUtils.getConfigChangeFlag(orderAmendmentSettings))
            .customerInfoChangeEnabled(SalesOrderUtils.getCustomerInfoFlag(orderAmendmentSettings))
            .typeChangeEnabled(SalesOrderUtils.getTypeChangeFlag(orderAmendmentSettings))
            .amendmentEnabled(SalesOrderUtils.isAmendmentEnabled(orderAmendmentSettings))
            .build();
  }
  
  @Override
  public List<OrderAmendmentSettings> getOrderAmendmentSettingsList() {
    return orderAmendmentSettingsRepository.findAll();
  }
  
  
}
