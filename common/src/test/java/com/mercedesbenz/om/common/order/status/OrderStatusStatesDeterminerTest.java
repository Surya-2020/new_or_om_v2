package com.mercedesbenz.om.common.order.status;

import static com.mercedesbenz.om.common.order.status.OrderStatusStatesDeterminer.STATUS_DEFINITIONS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import com.mercedesbenz.om.common.entity.enumerated.TransferPath;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;

class OrderStatusStatesDeterminerTest {

  @Test
  void should_checkSizeOfStatusDefinitionsList() {
    // given when
    int result = STATUS_DEFINITIONS.size();
    // then
    assertEquals(25, result);
  }

  @ParameterizedTest
  @EnumSource(value = TransferPath.class)
  @NullSource
  void should_determineStatus(TransferPath transferPath) {
    // given
    Brand brand = Brand.builder()
                       .build();
    Order order = Order.builder()
                       .brand(brand)
                       .build();
    TransferPathProvider transferPathProvider = mock(TransferPathProvider.class);

    // when
    List<StatusState> result = OrderStatusStatesDeterminer
        .determineAchievedStates(order, transferPathProvider);

    // then
    assertThat(result).containsExactly(StatusState.NEW_ORDER_REQUEST_RECEIVED);
  }
}
