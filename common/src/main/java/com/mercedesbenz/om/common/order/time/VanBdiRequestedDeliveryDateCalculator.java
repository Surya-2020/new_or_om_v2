package com.mercedesbenz.om.common.order.time;

import com.mercedesbenz.om.common.entity.Order;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.threeten.extra.Temporals;

@Slf4j
public class VanBdiRequestedDeliveryDateCalculator {

  private static final List<DayOfWeek> WEEKEND = List.of(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY);
  private final boolean monthlySwitchAllowed;
  private final Integer deliveryDateAdjust;


  private VanBdiRequestedDeliveryDateCalculator(boolean monthlySwitchAllowed,
      Integer deliveryDateAdjust) {
    this.monthlySwitchAllowed = monthlySwitchAllowed;
    this.deliveryDateAdjust = deliveryDateAdjust;
  }

  public static VanBdiRequestedDeliveryDateCalculator create(boolean monthlySwitchAllowed,
      Integer deliveryDateAdjust) {
    return new VanBdiRequestedDeliveryDateCalculator(monthlySwitchAllowed, deliveryDateAdjust);
  }

  public LocalDate mapRequestedDeliveryDate(Order order) {
    LocalDate requestedDeliveryDateFrom = order.getRequestedDeliveryDateFrom();
    LocalDate firstCalculationResult = requestedDeliveryDateFrom.plusDays(deliveryDateAdjust);
    if (isWeekend(firstCalculationResult)) {
      firstCalculationResult = firstCalculationResult.with(Temporals.previousWorkingDay());
    }
    LocalDate result = recalculateAccordingToMonthlySwitchAllowance(requestedDeliveryDateFrom,
        firstCalculationResult);
    log.info("Source requested delivery date: {}, adjust value: {}, result: {}",
        requestedDeliveryDateFrom, deliveryDateAdjust, result);
    return result;
  }

  private LocalDate recalculateAccordingToMonthlySwitchAllowance(
      LocalDate requestedDeliveryDateFrom, LocalDate calculated) {
    int calculatedMonthValue = calculated.getMonth()
                                         .getValue();
    int inputMonthValue = requestedDeliveryDateFrom.getMonth()
                                                   .getValue();
    if (calculatedMonthValue < inputMonthValue && isMonthlySwitchForbidden()) {
      calculated = mapToFirstWorkingDayOfMonth(requestedDeliveryDateFrom);
    }
    if (calculatedMonthValue > inputMonthValue && isMonthlySwitchForbidden()) {
      calculated = mapToLastWorkingDayOfMonth(requestedDeliveryDateFrom);
    }
    return calculated;
  }

  private static LocalDate mapToLastWorkingDayOfMonth(LocalDate requestedDeliveryDateFrom) {
    return requestedDeliveryDateFrom.with(TemporalAdjusters.lastDayOfMonth())
                                    .with(Temporals.previousWorkingDayOrSame());
  }

  private static LocalDate mapToFirstWorkingDayOfMonth(LocalDate requestedDeliveryDateFrom) {
    return requestedDeliveryDateFrom.with(TemporalAdjusters.firstDayOfMonth())
                                    .with(Temporals.nextWorkingDayOrSame());
  }


  private boolean isMonthlySwitchForbidden() {
    return !monthlySwitchAllowed;
  }

  private static boolean isWeekend(LocalDate requestedDeliveryDateFrom) {
    return WEEKEND.contains(requestedDeliveryDateFrom.getDayOfWeek());
  }
}
