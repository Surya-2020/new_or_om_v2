package com.mercedesbenz.om.common.service.impl;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.dto.response.CcsHealthResponse;
import com.mercedesbenz.om.common.service.AbhService;
import com.mercedesbenz.om.common.service.CcsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class HealthCheckServiceImplTest {

  private static final String STATUS_OK = "OK";
  private static final String ABH_OK_RESPONSE = "\"OK\"";
  private static final String ABH_NOT_FOUND = "NOT_FOUND";

  @Mock
  private CcsService ccsService;

  @Mock
  private AbhService abhService;

  @InjectMocks
  private HealthCheckServiceImpl healthCheckService;

  @Test
  void should_checkHealth_whenBothServicesAreHealthy() {
    // given
    CcsHealthResponse ccsResponse = CcsHealthResponse.builder()
        .status(STATUS_OK)
        .build();
    when(ccsService.getHealth()).thenReturn(ccsResponse);
    when(abhService.getHealth()).thenReturn(ABH_OK_RESPONSE);

    // when
    healthCheckService.checkHealth();

    // then
    verify(ccsService, times(1)).getHealth();
    verify(abhService, times(1)).getHealth();
  }

  @Test
  void should_checkHealth_whenAbhNotFound() {
    // given
    CcsHealthResponse ccsResponse = CcsHealthResponse.builder()
        .status(STATUS_OK)
        .build();
    when(ccsService.getHealth()).thenReturn(ccsResponse);
    when(abhService.getHealth()).thenReturn(ABH_NOT_FOUND);

    // when
    healthCheckService.checkHealth();

    // then
    verify(ccsService, times(1)).getHealth();
    verify(abhService, times(1)).getHealth();
  }

  @Test
  void should_checkHealth_whenCcsReturnsNull() {
    // given
    when(ccsService.getHealth()).thenReturn(null);
    when(abhService.getHealth()).thenReturn(ABH_OK_RESPONSE);

    // when
    healthCheckService.checkHealth();

    // then
    verify(ccsService, times(1)).getHealth();
    verify(abhService, times(1)).getHealth();
  }

  @Test
  void should_checkHealth_whenCcsStatusIsNotOk() {
    // given
    CcsHealthResponse ccsResponse = CcsHealthResponse.builder()
        .status("ERROR")
        .build();
    when(ccsService.getHealth()).thenReturn(ccsResponse);
    when(abhService.getHealth()).thenReturn(ABH_OK_RESPONSE);

    // when
    healthCheckService.checkHealth();

    // then
    verify(ccsService, times(1)).getHealth();
    verify(abhService, times(1)).getHealth();
  }

  @Test
  void should_checkHealth_whenAbhReturnsUnexpectedResponse() {
    // given
    CcsHealthResponse ccsResponse = CcsHealthResponse.builder()
        .status(STATUS_OK)
        .build();
    when(ccsService.getHealth()).thenReturn(ccsResponse);
    when(abhService.getHealth()).thenReturn("UNKNOWN");

    // when
    healthCheckService.checkHealth();

    // then
    verify(ccsService, times(1)).getHealth();
    verify(abhService, times(1)).getHealth();
  }

  @Test
  void should_checkHealth_whenBothServicesReturnNull() {
    // given
    when(ccsService.getHealth()).thenReturn(null);
    when(abhService.getHealth()).thenReturn(null);

    // when
    assertThatThrownBy(() -> healthCheckService.checkHealth())
            .isInstanceOf(NullPointerException.class);
  }

  @Test
  void should_checkHealth_multipleInvocations() {
    // given
    CcsHealthResponse ccsResponse = CcsHealthResponse.builder()
        .status(STATUS_OK)
        .build();
    when(ccsService.getHealth()).thenReturn(ccsResponse);
    when(abhService.getHealth()).thenReturn(ABH_OK_RESPONSE);

    // when
    healthCheckService.checkHealth();
    healthCheckService.checkHealth();
    healthCheckService.checkHealth();

    // then
    verify(ccsService, times(3)).getHealth();
    verify(abhService, times(3)).getHealth();
  }

  @Test
  void should_checkHealth_withCcsNullStatusField() {
    // given
    CcsHealthResponse ccsResponse = CcsHealthResponse.builder()
        .status(null)
        .build();
    when(ccsService.getHealth()).thenReturn(ccsResponse);

    // when
    assertThatThrownBy(() -> healthCheckService.checkHealth())
        .isInstanceOf(NullPointerException.class);
  }
}
