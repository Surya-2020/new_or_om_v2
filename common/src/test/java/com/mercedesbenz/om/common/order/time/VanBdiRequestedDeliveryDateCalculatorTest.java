package com.mercedesbenz.om.common.order.time;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Order;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class VanBdiRequestedDeliveryDateCalculatorTest {

  @Test
  void should_mapRequestedDeliveryDate_whenLeadTimeWillSwitchToNextMonthAndMonthlySwitchIsForbidden() {
    VanBdiRequestedDeliveryDateCalculator calculatorWithMonthlySwitchForbidden =
            VanBdiRequestedDeliveryDateCalculator.create(false, 23);
    // given
    Order order = Order.builder()
                       .requestedDeliveryDateFrom(LocalDate.of(2024, 11, 15))
                       .build();
    // when
    LocalDate result = calculatorWithMonthlySwitchForbidden.mapRequestedDeliveryDate(order);
    // then
    assertEquals(LocalDate.of(2024, 11, 29), result);
  }

  @Test
  void should_mapRequestedDeliveryDate_whenLeadTimeWillSwitchToPreviousMonthAndMonthlySwitchIsForbidden() {
    // given
    VanBdiRequestedDeliveryDateCalculator calculatorWithMonthlySwitchForbidden =
            VanBdiRequestedDeliveryDateCalculator.create(false, -23);
    Order order = Order.builder()
                       .requestedDeliveryDateFrom(LocalDate.of(2024, 11, 15))
                       .build();
    // when
    LocalDate result = calculatorWithMonthlySwitchForbidden.mapRequestedDeliveryDate(order);
    // then
    assertEquals(LocalDate.of(2024, 11, 1), result);
  }

  @Test
  void should_mapRequestedDeliveryDate_whenLeadTimeWillSwitchToNextMonthAndMonthlySwitchIsAllowed() {
    // given
    VanBdiRequestedDeliveryDateCalculator calculatorWithMonthlySwitchAllowed =
            VanBdiRequestedDeliveryDateCalculator.create(true, 23);
    Order order = Order.builder()
                       .requestedDeliveryDateFrom(LocalDate.of(2024, 11, 15))
                       .build();
    // when
    LocalDate result = calculatorWithMonthlySwitchAllowed.mapRequestedDeliveryDate(order);
    // then
    assertEquals(LocalDate.of(2024, 12, 6), result);
  }

  @Test
  void should_mapRequestedDeliveryDate_whenLeadTimeWillSwitchToPreviousMonthAndMonthlySwitchIsAllowed() {
    // given
    VanBdiRequestedDeliveryDateCalculator calculatorWithMonthlySwitchAllowed =
            VanBdiRequestedDeliveryDateCalculator.create(true, -23);
    Order order = Order.builder()
                       .requestedDeliveryDateFrom(LocalDate.of(2024, 11, 15))
                       .build();
    // when
    LocalDate result = calculatorWithMonthlySwitchAllowed.mapRequestedDeliveryDate(order);
    // then
    assertEquals(LocalDate.of(2024, 10, 23), result);
  }

  @Test
  void should_mapRequestedDeliveryDate_whenLeadTimeIsZeroAndDateWithItIsWeekend() {
    // given
    VanBdiRequestedDeliveryDateCalculator calculatorWithMonthlySwitchAllowed =
            VanBdiRequestedDeliveryDateCalculator.create(true, 0);
    Order order = Order.builder()
                       .requestedDeliveryDateFrom(LocalDate.of(2024, 11, 17))
                       .build();
    // when
    LocalDate result = calculatorWithMonthlySwitchAllowed.mapRequestedDeliveryDate(order);
    // then
    assertEquals(LocalDate.of(2024, 11, 15), result);
  }

  @Test
  void should_mapRequestedDeliveryDate_whenLeadTimeIsNonZeroAndDateWithItIsWeekend() {
    // given
    VanBdiRequestedDeliveryDateCalculator calculatorWithMonthlySwitchAllowed =
            VanBdiRequestedDeliveryDateCalculator.create(true, 1);
    Order order = Order.builder()
                       .requestedDeliveryDateFrom(LocalDate.of(2024, 11, 15))
                       .build();
    // when
    LocalDate result = calculatorWithMonthlySwitchAllowed.mapRequestedDeliveryDate(order);
    // then
    assertEquals(LocalDate.of(2024, 11, 15), result);
  }

  @Test
  void should_mapRequestedDeliveryDate_whenLeadTimeIsZeroAndDateWithItIsNonWeekend() {
    // given
    VanBdiRequestedDeliveryDateCalculator calculatorWithMonthlySwitchAllowed =
            VanBdiRequestedDeliveryDateCalculator.create(true, 0);
    Order order = Order.builder()
                       .requestedDeliveryDateFrom(LocalDate.of(2024, 11, 18))
                       .build();
    // when
    LocalDate result = calculatorWithMonthlySwitchAllowed.mapRequestedDeliveryDate(order);
    // then
    assertEquals(LocalDate.of(2024, 11, 18), result);
  }

  @Test
  void should_mapRequestedDeliveryDate_whenLeadTimeIsNonZeroAndDateWithItIsNonWeekend() {
    // given
    VanBdiRequestedDeliveryDateCalculator calculatorWithMonthlySwitchAllowed =
            VanBdiRequestedDeliveryDateCalculator.create(true, 4);
    Order order = Order.builder()
                       .requestedDeliveryDateFrom(LocalDate.of(2024, 11, 18))
                       .build();
    // when
    LocalDate result = calculatorWithMonthlySwitchAllowed.mapRequestedDeliveryDate(order);
    // then
    assertEquals(LocalDate.of(2024, 11, 22), result);
  }
}
