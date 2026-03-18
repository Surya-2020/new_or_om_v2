package com.mercedesbenz.om.common.util.replication.option;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import com.mercedesbenz.om.common.dto.cesar.OrderReplication;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.service.MasterDataService;
import com.mercedesbenz.om.common.service.SteeringCodeService;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

class CesarOptionUpdaterTaskTest {

  @Test
  void should_getOptionUpdater() {
    // given
    CesarOptionUpdaterTask task = new CesarOptionUpdaterTask(
        mock(Order.class),
        Collections.emptyList(),
        mock(OrderReplication.class),
        mock(MasterDataService.class)
    );
    // when
    OrderVehicleConfigurationUpdater result = task
        .getOptionUpdater(mock(SteeringCodeService.class), mock(VehicleConfigProvider.class));
    // then
    assertNotNull(result);
  }

  @Test
  void should_checkIfListOfReceivedCodesEmpty() {
    // given
    CesarOptionUpdaterTask task = new CesarOptionUpdaterTask(
        mock(Order.class),
        List.of(),
        mock(OrderReplication.class),
        mock(MasterDataService.class)
    );
    // when
    boolean result = task.isListOfReceivedCodesEmpty();
    // then
    assertTrue(result);
  }

  @Test
  void should_checkIfListOfReceivedCodesNotEmpty() {
    // given
    CesarOptionUpdaterTask task = new CesarOptionUpdaterTask(
        mock(Order.class),
        List.of("123"),
        mock(OrderReplication.class),
        mock(MasterDataService.class)
    );
    // when
    boolean result = task.isListOfReceivedCodesEmpty();
    // then
    assertFalse(result);
  }
}
