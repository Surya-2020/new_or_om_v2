package com.mercedesbenz.om.dc.service.impl;

import static java.util.Collections.emptyList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.dto.vandc.Afab;
import com.mercedesbenz.om.common.dto.vandc.OrderConfigurations;
import com.mercedesbenz.om.common.dto.vandc.VanDCDataDto;
import com.mercedesbenz.om.common.order.status.TransferPathProvider;
import com.mercedesbenz.om.common.service.VanDCDataService;
import com.mercedesbenz.om.dc.replication.VanDcReplicationData;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class VandcReplicationServiceTest {

  @Mock
  private OrderReplicationServiceImpl orderReplicationService;
  @Mock
  private VanDCDataService vanDCDataService;
  @Mock
  private TransferPathProvider transferPathProvider;
  @InjectMocks
  private VandcReplicationServiceImpl vandcReplicationService;

  @Test
  void should_notReplicate_whenIsNotVanDcReplication() {
    // given
    String commissionNumber = "123";
    VanDCDataDto vanDCDataDto = getVanDCFor(getAfabFor(commissionNumber));
    List<VanDCDataDto> input = List.of(vanDCDataDto);
    when(vanDCDataService.saveRelevantVanDCReplicationData(input)).thenReturn(input);
    when(transferPathProvider.isCustomerNumberInRpaTransferPath("customerNumber"))
        .thenReturn(false);

    // when
    vandcReplicationService.replicate(input);

    // then
    verify(vanDCDataService).saveRelevantVanDCReplicationData(input);
    verify(orderReplicationService, never()).replicate(any());
  }

  @Test
  void should_notReplicate_whenInputIsEmpty() {
    // given
    List<VanDCDataDto> input = emptyList();
    // when
    vandcReplicationService.replicate(input);
    // then
    verify(vanDCDataService).saveRelevantVanDCReplicationData(input);
    verify(orderReplicationService, never()).replicate(any());
  }

  @Test
  void should_notReplicate_whenInputIsUnsavable() {
    // given
    String commissionNumber = "123";
    VanDCDataDto vanDCDataDto = getVanDCFor(getAfabFor(commissionNumber));
    List<VanDCDataDto> input = List.of(vanDCDataDto);
    when(vanDCDataService.saveRelevantVanDCReplicationData(input)).thenReturn(emptyList());
    // when
    vandcReplicationService.replicate(input);
    // then
    verify(vanDCDataService).saveRelevantVanDCReplicationData(input);
    verify(orderReplicationService, never()).replicate(any());
  }

  @Test
  void should_replicate() {
    // given
    ArgumentCaptor<VanDcReplicationData> replicationDataCaptor = ArgumentCaptor
        .forClass(VanDcReplicationData.class);
    String commissionNumber = "123";
    VanDCDataDto vanDCDataDto = getVanDCFor(getAfabFor(commissionNumber));
    List<VanDCDataDto> input = List.of(vanDCDataDto);
    when(vanDCDataService.saveRelevantVanDCReplicationData(input)).thenReturn(input);
    when(transferPathProvider.isCustomerNumberInRpaTransferPath("customerNumber"))
        .thenReturn(true);

    // when
    vandcReplicationService.replicate(input);

    // then
    verify(vanDCDataService).saveRelevantVanDCReplicationData(input);
    verify(orderReplicationService).replicate(replicationDataCaptor.capture());
    assertEquals(vanDCDataDto, replicationDataCaptor.getValue()
                                                    .getVanDCDataDto());
  }

  private static Afab getAfabFor(String commissionNumber) {
    return Afab.builder()
               .commissionNumber(commissionNumber)
               .customerNumber("customerNumber")
               .build();
  }

  private static VanDCDataDto getVanDCFor(Afab afab) {
    return VanDCDataDto.builder()
                       .orderConfigurations(getConfigurations())
                       .afab(afab)
                       .confirmedProductionDate("2024-04-12")
                       .build();
  }

  private static OrderConfigurations getConfigurations() {
    return OrderConfigurations.builder()
                              .orderConfigEquipments(List.of())
                              .build();
  }
}
