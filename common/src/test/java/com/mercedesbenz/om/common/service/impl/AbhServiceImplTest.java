package com.mercedesbenz.om.common.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;

import com.mercedesbenz.om.common.client.AbhClient;
import com.mercedesbenz.om.common.dto.abh.AbhInquiry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbhServiceImplTest {

  private static final String ABH_NUMBER = "ABH123456";
  private static final String PROCESS_ID = "PROC001";
  private static final String HEALTH_STATUS_OK = "\"OK\"";
  private static final String HEALTH_STATUS_NOT_FOUND = "NOT_FOUND";

  @Mock
  private AbhClient abhClient;

  private AbhServiceImpl abhService;

  @Test
  void should_fetchAbhInquiry() {
    // given
    abhService = new AbhServiceImpl(abhClient);
    AbhInquiry expectedInquiry = AbhInquiry.builder()
        .abhNumber(ABH_NUMBER)
        .processId(PROCESS_ID)
        .build();
    when(abhClient.sendRequest(anyString())).thenReturn(expectedInquiry);

    // when
    AbhInquiry result = abhService.fetch(ABH_NUMBER);

    // then
    assertNotNull(result);
    assertEquals(ABH_NUMBER, result.getAbhNumber());
    verify(abhClient, times(1)).sendRequest(ABH_NUMBER);
  }

  @Test
  void should_fetchAbhInquiry_withDifferentAbhNumber() {
    // given
    abhService = new AbhServiceImpl(abhClient);
    String differentAbhNumber = "ABH789012";
    AbhInquiry expectedInquiry = AbhInquiry.builder()
        .abhNumber(differentAbhNumber)
        .processId(PROCESS_ID)
        .build();
    when(abhClient.sendRequest(differentAbhNumber)).thenReturn(expectedInquiry);

    // when
    AbhInquiry result = abhService.fetch(differentAbhNumber);

    // then
    assertNotNull(result);
    assertEquals(differentAbhNumber, result.getAbhNumber());
    verify(abhClient, times(1)).sendRequest(differentAbhNumber);
  }

  @Test
  void should_getHealthStatus_ok() {
    // given
    abhService = new AbhServiceImpl(abhClient);
    when(abhClient.getHealth()).thenReturn(HEALTH_STATUS_OK);

    // when
    String health = abhService.getHealth();

    // then
    assertEquals(HEALTH_STATUS_OK, health);
    verify(abhClient, times(1)).getHealth();
  }

  @Test
  void should_getHealthStatus_notFound() {
    // given
    abhService = new AbhServiceImpl(abhClient);
    when(abhClient.getHealth()).thenReturn(HEALTH_STATUS_NOT_FOUND);

    // when
    String health = abhService.getHealth();

    // then
    assertEquals(HEALTH_STATUS_NOT_FOUND, health);
    verify(abhClient, times(1)).getHealth();
  }

  @Test
  void should_fetchAbhInquiry_returnNull() {
    // given
    abhService = new AbhServiceImpl(abhClient);
    when(abhClient.sendRequest(anyString())).thenReturn(null);

    // when
    AbhInquiry result = abhService.fetch(ABH_NUMBER);

    // then
    assertEquals(null, result);
    verify(abhClient, times(1)).sendRequest(ABH_NUMBER);
  }
}
