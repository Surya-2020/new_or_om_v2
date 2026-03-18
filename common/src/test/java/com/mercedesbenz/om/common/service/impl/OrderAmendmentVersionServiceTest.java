package com.mercedesbenz.om.common.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.dto.vandc.Afab;
import com.mercedesbenz.om.common.dto.vandc.VanDCDataDto;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.service.VanDCDataService;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderAmendmentVersionServiceTest {

  @Mock
  private VanDCDataService vanDCDataService;
  @InjectMocks
  private OrderAmendmentVersionService versionService;

  @Test
  void should_getVersionNumber_whenVanDcDataExists() {
    // given
    VanDCDataDto vanDCDataDto = getAfabFor(getAfabFor("00001"));
    when(vanDCDataService.getFor(any())).thenReturn(Optional.of(vanDCDataDto));
    Order order = Order.builder()
                       .build();
    // when
    String result = versionService.getVersionNumber(order);
    // then
    assertEquals("1", result);
  }

  @Test
  void should_getVersionNumber_whenVanDcDataDoesNotExists() {
    // given
    when(vanDCDataService.getFor(any())).thenReturn(Optional.empty());
    Order order = Order.builder()
                       .build();
    // when
    String result = versionService.getVersionNumber(order);
    // then
    assertEquals("1", result);
  }

  private static VanDCDataDto getAfabFor(Afab afabFor) {
    return VanDCDataDto.builder()
                       .afab(afabFor)
                       .build();
  }

  private static Afab getAfabFor(String versionNumber) {
    return Afab.builder()
               .versionNumber(versionNumber)
               .build();
  }
}
