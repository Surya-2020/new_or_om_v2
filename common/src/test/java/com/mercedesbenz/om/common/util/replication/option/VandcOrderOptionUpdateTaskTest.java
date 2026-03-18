package com.mercedesbenz.om.common.util.replication.option;

import static java.util.Collections.emptyList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.service.SteeringCodeService;
import java.util.List;
import java.util.stream.Stream;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class VandcOrderOptionUpdateTaskTest {

  private static Stream<Arguments> provideAssignmentCountry() {
    return Stream.of(
        Arguments.of(List.of("111"), StringUtils.EMPTY, true),
        Arguments.of(emptyList(), "0808", true),
        Arguments.of(emptyList(), StringUtils.EMPTY, true),
        Arguments.of(List.of("111"), "123", false)
    );
  }

  @Test
  void should_getOptionUpdater() {
    // given
    VandcOrderOptionUpdateTask task = new VandcOrderOptionUpdateTask(
        mock(Order.class), emptyList(), "1234");
    // when
    OrderVehicleConfigurationUpdater result = task
        .getOptionUpdater(mock(SteeringCodeService.class), mock(VehicleConfigProvider.class));
    // then
    assertNotNull(result);
  }

  @ParameterizedTest
  @MethodSource("provideAssignmentCountry")
  void should_checkIfListOfReceivedCodesEmpty(List<String> codes, String color, boolean expected) {
    // given
    Order order = Order.builder()
                       .build();
    VandcOrderOptionUpdateTask task = new VandcOrderOptionUpdateTask(order, codes, color);
    // when
    boolean result = task.isListOfReceivedCodesEmpty();
    // then
    assertEquals(expected, result);
  }
}
