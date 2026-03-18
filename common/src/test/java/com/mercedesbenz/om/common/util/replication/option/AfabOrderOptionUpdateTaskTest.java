package com.mercedesbenz.om.common.util.replication.option;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.service.SteeringCodeService;
import java.util.Collections;
import org.junit.jupiter.api.Test;

class AfabOrderOptionUpdateTaskTest {

  @Test
  void should_getOptionUpdater() {
    // given
    AfabOrderOptionUpdateTask task = new AfabOrderOptionUpdateTask(
        mock(Order.class), Collections.emptyList());
    // when
    OrderVehicleConfigurationUpdater result = task
        .getOptionUpdater(mock(SteeringCodeService.class), mock(VehicleConfigProvider.class));
    // then
    assertNotNull(result);
  }
}
