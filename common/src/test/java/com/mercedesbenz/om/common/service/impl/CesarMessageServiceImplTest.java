package com.mercedesbenz.om.common.service.impl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.dto.OrderInfo;
import org.mockito.ArgumentCaptor;
import com.mercedesbenz.om.common.entity.CesarData;
import com.mercedesbenz.om.common.entity.CesarReplyData;
import com.mercedesbenz.om.common.repository.CesarReplicationDataRepository;
import com.mercedesbenz.om.common.repository.CesarResponseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CesarMessageServiceImplTest {

  private static final Long ID = 1L;
  private static final String SYSTEM_ID = "SYS123";
  private static final String COUNTRY_PLANT = "DE001";
  private static final String CUSTOMER_ORDER_NUMBER = "CO12345";
  private static final String COMMISSION_NUMBER = "COM67890";

  @Mock
  private CesarReplicationDataRepository cesarReplicationRepository;

  @Mock
  private CesarResponseRepository cesarResponseRepository;

  @InjectMocks
  private CesarMessageServiceImpl cesarMessageService;

  @Test
  void should_saveCesarReplyData() {
    // given
    CesarReplyData replyData = createCesarReplyData();
    when(cesarResponseRepository.save(any(CesarReplyData.class))).thenReturn(replyData);

    // when
    cesarMessageService.save(replyData);

    // then
    verify(cesarResponseRepository, times(1)).save(replyData);
  }

  @Test
  void should_saveCesarReplyData_withNullOrderInfo() {
    // given
    CesarReplyData replyData = CesarReplyData.builder()
        .id(ID)
        .systemID(SYSTEM_ID)
        .countryPlant(COUNTRY_PLANT)
        .customerOrderNumber(CUSTOMER_ORDER_NUMBER)
        .commissionNumber(COMMISSION_NUMBER)
        .orderInfo(null)
        .build();
    when(cesarResponseRepository.save(any(CesarReplyData.class))).thenReturn(replyData);

    // when
    cesarMessageService.save(replyData);

    // then
    verify(cesarResponseRepository, times(1)).save(replyData);
  }

  @Test
  void should_saveCesarReplyData_withMinimalData() {
    // given
    CesarReplyData replyData = CesarReplyData.builder().build();
    when(cesarResponseRepository.save(any(CesarReplyData.class))).thenReturn(replyData);

    // when
    cesarMessageService.save(replyData);

    // then
    verify(cesarResponseRepository, times(1)).save(replyData);
  }

  @Test
  void should_saveCesarData() {
    // given
    CesarData cesarData = createCesarData();
    when(cesarReplicationRepository.save(any(CesarData.class))).thenReturn(cesarData);

    // when
    cesarMessageService.save(cesarData);

    // then
    verify(cesarReplicationRepository, times(1)).save(cesarData);
  }

  @Test
  void should_saveCesarData_withNullOrderInfo() {
    // given
    CesarData cesarData = CesarData.builder()
        .id(ID)
        .systemID(SYSTEM_ID)
        .countryPlant(COUNTRY_PLANT)
        .customerOrderNumber(CUSTOMER_ORDER_NUMBER)
        .commissionNumber(COMMISSION_NUMBER)
        .orderInfo(null)
        .build();
    when(cesarReplicationRepository.save(any(CesarData.class))).thenReturn(cesarData);

    // when
    cesarMessageService.save(cesarData);

    // then
    verify(cesarReplicationRepository, times(1)).save(cesarData);
  }

  @Test
  void should_saveCesarData_withMinimalData() {
    // given
    CesarData cesarData = CesarData.builder().build();
    when(cesarReplicationRepository.save(any(CesarData.class))).thenReturn(cesarData);

    // when
    cesarMessageService.save(cesarData);

    // then
    verify(cesarReplicationRepository, times(1)).save(cesarData);
  }

  @Test
  void should_saveCesarReplyData_multipleInvocations() {
    // given
    CesarReplyData replyData1 = createCesarReplyData();
    CesarReplyData replyData2 = CesarReplyData.builder()
        .id(2L)
        .systemID("SYS456")
        .countryPlant("FR002")
        .customerOrderNumber("CO98765")
        .commissionNumber("COM11111")
        .build();

    when(cesarResponseRepository.save(any(CesarReplyData.class))).thenReturn(replyData1, replyData2);

    // when
    cesarMessageService.save(replyData1);
    cesarMessageService.save(replyData2);

    // then
    verify(cesarResponseRepository, times(2)).save(any(CesarReplyData.class));
  }

  @Test
  void should_saveCesarData_multipleInvocations() {
    // given
    CesarData cesarData1 = createCesarData();
    CesarData cesarData2 = CesarData.builder()
        .id(2L)
        .systemID("SYS456")
        .countryPlant("FR002")
        .customerOrderNumber("CO98765")
        .commissionNumber("COM11111")
        .build();

    when(cesarReplicationRepository.save(any(CesarData.class))).thenReturn(cesarData1, cesarData2);

    // when
    cesarMessageService.save(cesarData1);
    cesarMessageService.save(cesarData2);

    // then
    verify(cesarReplicationRepository, times(2)).save(any(CesarData.class));
  }

  @Test
  void should_saveCesarReplyData_doesNotInteractWithReplicationRepository() {
    // given
    CesarReplyData replyData = createCesarReplyData();
    when(cesarResponseRepository.save(any(CesarReplyData.class))).thenReturn(replyData);

    // when
    cesarMessageService.save(replyData);

    // then
    verifyNoInteractions(cesarReplicationRepository);
  }

  @Test
  void should_saveCesarData_doesNotInteractWithResponseRepository() {
    // given
    CesarData cesarData = createCesarData();
    when(cesarReplicationRepository.save(any(CesarData.class))).thenReturn(cesarData);

    // when
    cesarMessageService.save(cesarData);

    // then
    verifyNoInteractions(cesarResponseRepository);
  }

  @Test
  void should_saveCesarReplyData_withExactArgument() {
    // given
    CesarReplyData replyData = createCesarReplyData();
    when(cesarResponseRepository.save(any(CesarReplyData.class))).thenReturn(replyData);
    ArgumentCaptor<CesarReplyData> captor = ArgumentCaptor.forClass(CesarReplyData.class);

    // when
    cesarMessageService.save(replyData);

    // then
    verify(cesarResponseRepository).save(captor.capture());
    CesarReplyData captured = captor.getValue();
    assert captured.getId().equals(ID);
    assert captured.getSystemID().equals(SYSTEM_ID);
    assert captured.getCountryPlant().equals(COUNTRY_PLANT);
    assert captured.getCustomerOrderNumber().equals(CUSTOMER_ORDER_NUMBER);
    assert captured.getCommissionNumber().equals(COMMISSION_NUMBER);
  }

  @Test
  void should_saveCesarData_withExactArgument() {
    // given
    CesarData cesarData = createCesarData();
    when(cesarReplicationRepository.save(any(CesarData.class))).thenReturn(cesarData);
    ArgumentCaptor<CesarData> captor = ArgumentCaptor.forClass(CesarData.class);

    // when
    cesarMessageService.save(cesarData);

    // then
    verify(cesarReplicationRepository).save(captor.capture());
    CesarData captured = captor.getValue();
    assert captured.getId().equals(ID);
    assert captured.getSystemID().equals(SYSTEM_ID);
    assert captured.getCountryPlant().equals(COUNTRY_PLANT);
    assert captured.getCustomerOrderNumber().equals(CUSTOMER_ORDER_NUMBER);
    assert captured.getCommissionNumber().equals(COMMISSION_NUMBER);
  }

  @Test
  void should_saveBothTypes_routedToCorrectRepositories() {
    // given
    CesarReplyData replyData = createCesarReplyData();
    CesarData cesarData = createCesarData();
    when(cesarResponseRepository.save(any(CesarReplyData.class))).thenReturn(replyData);
    when(cesarReplicationRepository.save(any(CesarData.class))).thenReturn(cesarData);

    // when
    cesarMessageService.save(replyData);
    cesarMessageService.save(cesarData);

    // then
    verify(cesarResponseRepository, times(1)).save(replyData);
    verify(cesarReplicationRepository, times(1)).save(cesarData);
  }

  private CesarReplyData createCesarReplyData() {
    OrderInfo orderInfo = OrderInfo.builder()
        .build();

    return CesarReplyData.builder()
        .id(ID)
        .systemID(SYSTEM_ID)
        .countryPlant(COUNTRY_PLANT)
        .customerOrderNumber(CUSTOMER_ORDER_NUMBER)
        .commissionNumber(COMMISSION_NUMBER)
        .orderInfo(orderInfo)
        .build();
  }

  private CesarData createCesarData() {
    com.mercedesbenz.om.common.dto.cesar.OrderInfo orderInfo = 
        com.mercedesbenz.om.common.dto.cesar.OrderInfo.builder()
        .build();

    return CesarData.builder()
        .id(ID)
        .systemID(SYSTEM_ID)
        .countryPlant(COUNTRY_PLANT)
        .customerOrderNumber(CUSTOMER_ORDER_NUMBER)
        .commissionNumber(COMMISSION_NUMBER)
        .orderInfo(orderInfo)
        .build();
  }
}
