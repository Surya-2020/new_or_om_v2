package com.mercedesbenz.om.common.service;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.OrderAmendmentSettings;
import com.mercedesbenz.om.common.repository.OrderAmendmentSettingsRepository;
import com.mercedesbenz.om.common.service.impl.OrderAmendmentSettingsServiceImpl;

@ExtendWith(MockitoExtension.class)
class OrderAmendmentSettingsServiceTest {

  @Mock
  private OrderAmendmentSettingsRepository orderAmendmentSettingsRepository;
  @Mock
  private BrandService brandService;
  @InjectMocks
  private OrderAmendmentSettingsServiceImpl orderAmendmentSettingsService;
  
  @Mock
  private NotificationSettingService notificationSettingService;

//  @BeforeEach
//  void setup() {
//       brandOrderInfoService = new BrandOrderInfoServiceImpl(brandOrderInfoRepository, steeringCodeService);
//  }

  

  @Test
  void should_getOrderAmendmentSettings() {
    var mock = mock();
    when(orderAmendmentSettingsRepository.findByBrand_Id((9L))).thenReturn(mock);
    var result = orderAmendmentSettingsService.getOrderAmendmentSettings(9L);
    assertEquals(mock.getId(), result.getId());
    assertEquals(mock.getDeltaWeightChange(), result.getDeltaWeightChange());
    assertEquals(mock.getColorCodeChange(), result.getColorCodeChange());
    assertEquals(mock.getOptionsCodeChange(), result.getOptionsCodeChange());
    assertEquals(mock.getConfigurationFreezePoint(), result.getConfigurationFreezePoint());
    assertEquals(mock.getExternalOrderIdChange(), result.getExternalOrderIdChange());
    assertEquals(mock.getCustomerInfoFreezePoint(), result.getCustomerInfoFreezePoint());
    assertEquals(mock.getNstChange(), result.getNstChange());
    assertEquals(mock.getSteeringChange(), result.getSteeringChange());
    assertEquals(mock.getWheelbaseChange(), result.getWheelbaseChange());
    assertEquals(mock.getTypeFreezePoint(), result.getTypeFreezePoint());
  }

  @Test
  void whenUpdateOne_thenReturnUpdated() {
    when(orderAmendmentSettingsRepository.findByBrand_Id(9L)).thenReturn(mock());
    var newData = mock();
    newData.setConfigurationFreezePoint(-13);
    newData.setTypeFreezePoint(-13);
    newData.setCustomerInfoFreezePoint(-13);
    when(orderAmendmentSettingsRepository.save(any())).thenReturn(newData);
    var updatePk = orderAmendmentSettingsService.updateOrderAmendmentSettings(newData, 9L);
    assertEquals(1L, updatePk);
  }

  private OrderAmendmentSettings mock() {
    return OrderAmendmentSettings.builder()
            .id(1L)
            .brand(Brand.builder().id(9L).build())
            .deltaWeightChange(false)
            .colorCodeChange(false)
            .optionsCodeChange(false)
            .configurationFreezePoint(-14)
            .externalOrderIdChange(false)
            .customerInfoFreezePoint(-14)
            .nstChange(false)
            .steeringChange(false)
            .wheelbaseChange(false)
            .typeFreezePoint(-14)
            .build();
  }


}
