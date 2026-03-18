package com.mercedesbenz.om.common.service.impl;


import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.entity.*;
import com.mercedesbenz.om.common.repository.OrderAmendmentSessionRepository;
import com.mercedesbenz.om.common.repository.OrderConfirmationStatusRepository;
import com.mercedesbenz.om.common.service.*;
import com.mercedesbenz.om.common.util.ApplicationContextUtil;
import com.mercedesbenz.om.common.validator.OrderAmendmentValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderAmendmentServiceTest {

  @Mock
  private CountryService countryService;
  @Mock
  private CcsService ccsService;
  @Mock
  private OrderService orderService;
  @Mock
  private MasterDataService masterDataService;
  @Mock
  private OrderAmendmentSessionRepository orderAmendmentRepo;
  @Mock
  private PriceProtectionService priceProtectionService;
  @Mock
  private ApplicationContextUtil applicationContextUtil;
  @Mock
  private CcsSessionService ccsSessionService;
  @Mock
  private OrderAmendmentSettingsService orderAmendmentSettingsService;
  @Mock
  private OrderConfirmationStatusRepository orderConfirmationStatusRepository;
  @Mock
  private OrderAmendmentValidator orderAmendmentValidator;
  @InjectMocks
  private OrderAmendmentSessionServiceImpl orderAmendmentSessionService;

  @BeforeEach
  void setup() {
    orderAmendmentSessionService = new OrderAmendmentSessionServiceImpl(countryService,
            ccsService, orderService, masterDataService, orderAmendmentRepo, null, priceProtectionService,
            applicationContextUtil, ccsSessionService, orderAmendmentSettingsService, null, orderAmendmentValidator,null,orderConfirmationStatusRepository);
  }

  @Test
  void getConfigOverviewTest() {
    when(orderAmendmentRepo.getReferenceById(12L)).thenReturn(getOrderAmendmentSessionMock());
    when(masterDataService.findPortfolioByPortfolioId(123L)).thenReturn(getPortfolioMock());
    var sessionView = orderAmendmentSessionService.getConfigOverview(12L);
    assertEquals(124L, sessionView.getConfigChange().getPortfolio().getPortfolioId());
    assertEquals("A", sessionView.getConfigChange().getAddedComponents().getStandard().get(0).getCode());
    assertEquals("B", sessionView.getConfigChange().getRemovedComponents().getStandard().get(0).getCode());
    assertEquals("C", sessionView.getConfigChange().getAddedComponents().getOptions().get(0).getCode());
    assertEquals("D", sessionView.getConfigChange().getRemovedComponents().getOptions().get(0).getCode());
    assertEquals(1, sessionView.getConfigChange().getAddedComponents().getStandard().size());
    assertEquals(1, sessionView.getConfigChange().getRemovedComponents().getStandard().size());
    assertEquals(1, sessionView.getConfigChange().getAddedComponents().getOptions().size());
    assertEquals(1, sessionView.getConfigChange().getRemovedComponents().getOptions().size());
    assertEquals(123L, sessionView.getFullConfig().getOldPortfolio().getPortfolioId());
    assertEquals(124L, sessionView.getFullConfig().getNewPortfolio().getPortfolioId());
    assertEquals(2, sessionView.getFullConfig().getOldConfigOptions().getStandard().size());
    assertEquals(1, sessionView.getFullConfig().getOldConfigOptions().getOptions().size());
    assertEquals(2, sessionView.getFullConfig().getNewConfigOptions().getStandard().size());
    assertEquals(1, sessionView.getFullConfig().getNewConfigOptions().getOptions().size());
    assertEquals("B", sessionView.getFullConfig().getOldConfigOptions().getStandard().get(0).getCode());
    assertEquals("X", sessionView.getFullConfig().getOldConfigOptions().getStandard().get(1).getCode());
    assertEquals("D", sessionView.getFullConfig().getOldConfigOptions().getOptions().get(0).getCode());
    assertEquals("A", sessionView.getFullConfig().getNewConfigOptions().getStandard().get(0).getCode());
    assertEquals("C", sessionView.getFullConfig().getNewConfigOptions().getOptions().get(0).getCode());
  }


  private MasterData getPortfolioMock() {
    return MasterData.builder()
            .configuration(Configuration.builder()
                    .options(
                            List.of(SelectableOptionCodeDto.builder()
                                    .code("A").selected(true).hidden(false).standard(true).build())).build())
            .build();
  }

  private OrderAmendmentSession getOrderAmendmentSessionMock() {
    return OrderAmendmentSession.builder()
            .options(List.of(
                    SelectableOptionCodeDto.builder().code("A").selected(true).hidden(false).standard(true).build(),
                    SelectableOptionCodeDto.builder().code("X").selected(true).hidden(false).standard(true).build(),
                    SelectableOptionCodeDto.builder().code("C").selected(true).hidden(false).standard(false).build(),
                    SelectableOptionCodeDto.builder().code("Y").selected(true).hidden(true).standard(true).build(),
                    SelectableOptionCodeDto.builder().code("Z").selected(true).hidden(true).standard(false).build(),
                    SelectableOptionCodeDto.builder().code("M").selected(false).hidden(false).standard(true).build(),
                    SelectableOptionCodeDto.builder().code("N").selected(false).hidden(false).standard(false).build()
            ))
            .order(Order.builder().portfolioId(123L).vehicleConfiguration(VehicleConfiguration.builder()
                    .vehicleConfigurationEquipments(
                            List.of(
                                    VehicleConfigurationEquipmentDto.builder().code("B").selected(true).hidden(false).standard(true).build(),
                                    VehicleConfigurationEquipmentDto.builder().code("X").selected(true).hidden(false).standard(true).build(),
                                    VehicleConfigurationEquipmentDto.builder().code("D").selected(true).hidden(false).standard(false).build()
                            ))
                    .build()).build())
            .masterData(MasterData.builder()
                    .portfolioId(124L)
                    .build()).build();
  }
}
