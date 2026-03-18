package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.entity.OrderAmendmentSettings;
import com.mercedesbenz.om.common.repository.OrderAmendmentSettingsRepository;
import com.mercedesbenz.om.common.view.provider.impl.OrderAmendmentView;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@Slf4j
@ExtendWith(MockitoExtension.class)
class OrderAmendmentViewTest {

  @Mock
  private OrderAmendmentSettingsRepository amendmentSettingsRepository;
  @InjectMocks
  private OrderAmendmentView amendmentView;

  @Test
  void verifyAmendmentProvider() {
    when(amendmentSettingsRepository.findByBrand_Id(anyLong()))
            .thenReturn(getOrderAmendmentMock());
    var result = amendmentView.provide(9L);
    assertEquals(4, result.size());
  }

  @Test
  void verifyAmendmentProvider_whenAmendmentDisabled() {
    when(amendmentSettingsRepository.findByBrand_Id(anyLong()))
            .thenReturn(getOrderAmendmentMock_Disabled());
    var result = amendmentView.provide(9L);
    assertEquals(0, result.size());
  }

  private OrderAmendmentSettings getOrderAmendmentMock(){
    return OrderAmendmentSettings.builder()
            .nstChange(true)
            .externalOrderIdChange(true)
            .optionsCodeChange(true)
            .build();
  }

  private OrderAmendmentSettings getOrderAmendmentMock_Disabled(){
    return OrderAmendmentSettings.builder()
            .nstChange(false)
            .externalOrderIdChange(false)
            .optionsCodeChange(false)
            .build();
  }
}
