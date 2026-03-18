package com.mercedesbenz.om.common.util;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.OrderAmendmentSettings;
import com.mercedesbenz.om.common.entity.OrderStatus;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class SalesOrderUtilsTest {

  private static OrderAmendmentSettings getOrderamendmentSettings() {
    return OrderAmendmentSettings.builder()
            .typeFreezePoint(-14)
            .configurationFreezePoint(-13)
            .customerInfoFreezePoint(-12)
            .build();
  }

  @Test
  void getTypeChangeFreezingDateTest() {
    var result = SalesOrderUtils.getTypeChangeFreezingDate(getOrderamendmentSettings(), LocalDate.of(2025,3,17));
    assertEquals(LocalDate.of(2025, 3, 3), result);
  }

  @Test
  void getConfigChangeFreezingDateTest() {
    var result = SalesOrderUtils.getConfigChangeFreezingDate(getOrderamendmentSettings(), LocalDate.of(2025,3,17));
    assertEquals(LocalDate.of(2025, 3, 4), result);
  }

  @Test
  void getCustomerInfoFreezingDateTest() {
    var result = SalesOrderUtils.getCustomerChangeFreezingDate(getOrderamendmentSettings(), LocalDate.of(2025,3,17));
    assertEquals(LocalDate.of(2025, 3, 5), result);
  }

  @Test
  void shouldReturnTrue_whenStatusIsFactorOrderConfirmed() {
    var result = SalesOrderUtils.isValidStatusForAmendment(Order.builder().status(OrderStatus.builder().state(StatusState.FACTORY_ORDER_CONFIRMED).build()).build());
    assertEquals(true, result);
  }

  @Test
  void shouldReturnTrue_whenStatusIsAmendmentConfirmed() {
    var result = SalesOrderUtils.isValidStatusForAmendment(Order.builder().status(OrderStatus.builder().state(StatusState.AMENDMENT_CONFIRMED).build()).build());
    assertEquals(true, result);
  }

  @Test
  void shouldReturnFalse_whenStatusIsConfigChanged() {
    var result = SalesOrderUtils.isValidStatusForAmendment(Order.builder().status(OrderStatus.builder().state(StatusState.CONFIG_CHANGED).build()).build());
    assertEquals(false, result);
  }
}
