package com.mercedesbenz.om.common.util.replication.option;

import static java.util.Collections.emptyList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.entity.Order;
import java.util.List;
import org.junit.jupiter.api.Test;

class ListOfAfabCodesVerifierTest {

  private static final String COMMISSION_NUMBER = "123";

  @Test
  void should_execute_whenAfabOptionListIsEmpty() {
    // given
    TestLoggingHelper testLoggingHelper = TestLoggingHelper
        .create(ListOfCodesVerifier.class);
    Order order = getOrder();
    OptionUpdateTask task = new AfabOrderOptionUpdateTask(order, emptyList());

    // when
    Order result = new ListOfCodesVerifier().execute(task);

    // then
    assertEquals(order, result);
    assertTrue(testLoggingHelper.contains(
        COMMISSION_NUMBER + " No options were retrieved, skipping options update in db"));
  }

  @Test
  void should_execute_whenAfabOptionListIsNotEmpty() {
    // given
    TestLoggingHelper testLoggingHelper = TestLoggingHelper
        .create(ListOfCodesVerifier.class);
    Order order = getOrder();
    OptionUpdateTask task = new AfabOrderOptionUpdateTask(order, List.of("1"));

    // when
    Order result = new ListOfCodesVerifier().execute(task);

    // then
    assertEquals(order, result);
    assertFalse(testLoggingHelper.contains(
        COMMISSION_NUMBER + " No AFAB options were retrieved, skipping options update in db"));
  }

  @Test
  void should_execute_whenAfabOptionListIsNotEmptyAndNextStepIsAvailable() {
    // given
    OrderVehicleConfigurationUpdater updater = mock(OrderVehicleConfigurationUpdater.class);
    Order order = getOrder();
    OptionUpdateTask task = new AfabOrderOptionUpdateTask(order, List.of("1"));
    when(updater.execute(any())).thenReturn(order);

    // when
    Order result = OrderVehicleConfigurationUpdater.get(new ListOfCodesVerifier(), updater)
                                                   .execute(task);

    // then
    assertEquals(order, result);
    verify(updater).execute(task);
  }

  @Test
  void should_execute_whenAfabOptionListIsEmptyAndNextStepIsAvailable() {
    // given
    OrderVehicleConfigurationUpdater updater = mock(OrderVehicleConfigurationUpdater.class);
    Order order = getOrder();
    OptionUpdateTask task = new AfabOrderOptionUpdateTask(order, emptyList());
    when(updater.execute(any())).thenReturn(order);

    // when
    Order result = OrderVehicleConfigurationUpdater.get(new ListOfCodesVerifier(), updater)
                                                   .execute(task);

    // then
    assertEquals(order, result);
    verify(updater, never()).execute(task);
  }

  private static Order getOrder() {
    return Order.builder()
                .number(COMMISSION_NUMBER)
                .build();
  }
}
