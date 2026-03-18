package com.mercedesbenz.om.common.util;

import com.mercedesbenz.om.common.entity.json.MonthlyPlannedVolume;
import com.mercedesbenz.om.common.repository.projection.CountPerMonthProjection;

import java.time.LocalDate;
import java.time.Month;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.stream.IntStream;

public class YearUtils {
    public static LocalDate firstDayOfYear(int year) {
        return LocalDate.ofYearDay(year, 1);
    }

    public static LocalDate lastDayOfYear(int year) {
        return LocalDate.ofYearDay(year, 1)
                .with(TemporalAdjusters.lastDayOfYear());
    }

    public static List<MonthlyPlannedVolume> year(int year, List<CountPerMonthProjection> countPerMonthProjection) {
        var now = LocalDate.now();
        var currentYear = now.getYear();
        var currentMonth = now.getMonth();
        return IntStream.rangeClosed(1, 12)
                .mapToObj(number -> MonthlyPlannedVolume.builder()
                        .month(Month.of(number))
                        .volume(0)
                        .pdi(countPerMonthProjection.stream()
                                .filter(cpm -> number == cpm.month())
                                .mapToLong(CountPerMonthProjection::count)
                                .findFirst()
                                .orElse(0L))
                        .approved(year < currentYear || (year == currentYear && number < currentMonth.getValue() + 1))
                        .build())
                .toList();
    }
}
