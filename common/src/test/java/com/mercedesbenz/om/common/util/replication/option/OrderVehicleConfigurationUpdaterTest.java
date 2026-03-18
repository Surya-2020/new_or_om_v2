package com.mercedesbenz.om.common.util.replication.option;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.mercedesbenz.om.common.entity.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderVehicleConfigurationUpdaterTest {


  @Test
  void should_getOrderOptionsUpdater() {
    // given when
    OrderVehicleConfigurationUpdater result = OrderVehicleConfigurationUpdater
        .get(new TestOrderVehicleConfigurationUpdater());
    // then
    assertNotNull(result);
  }

  private static class TestOrderVehicleConfigurationUpdater extends
      OrderVehicleConfigurationUpdater {

    @Override
    Order execute(OptionUpdateTask task) {
      return null;
    }
  }
}
