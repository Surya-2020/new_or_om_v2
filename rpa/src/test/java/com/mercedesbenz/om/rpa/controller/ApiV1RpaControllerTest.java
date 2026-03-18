package com.mercedesbenz.om.rpa.controller;

import static org.mockito.Mockito.verify;

import com.mercedesbenz.om.rpa.service.RpaService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ApiV1RpaControllerTest {

  @Mock
  private RpaService rpaService;
  @InjectMocks
  private ApiV1RpaController apiV1RpaController;

  @Test
  void should_amendOrder() {
    // given
    Long orderId = 1L;
    // when
    apiV1RpaController.amendOrder(orderId);
    // then
    verify(rpaService).amendOrder(orderId);
  }

  @Test
  void should_replicateOrder() {
    // given
    Long orderId = 1L;
    // when
    apiV1RpaController.replicateOrder(orderId);
    // then
    verify(rpaService).replicateOrder(orderId);
  }

  @Test
  void should_replicate() {
    // given
    String cAn = "cAn";
    // when
    apiV1RpaController.replicate(cAn);
    // then
    verify(rpaService).replicateOrderApi(cAn);
  }
}
