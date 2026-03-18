package com.mercedesbenz.om.common.util;

import java.time.LocalDate;
import java.util.Objects;
import static com.mercedesbenz.om.common.util.OmConstants.YYYY_MM_DD_DTF;

import org.apache.commons.lang3.StringUtils;

public class DateUtils {
	
	  private static final String ZERO_DAY = "00";
	  private static final String FIRST_DAY_OF_MONTH = "01";
	  private static final int DATE_BEGIN_INDEX = 0;
	  private static final int DATE_CORRECT_PART_END_INDEX = 8;

  public static boolean isBetween(LocalDate targetDate, LocalDate from, LocalDate to) {
    if (Objects.isNull(targetDate) || Objects.isNull(from) || Objects.isNull(to)) {
      throw new IllegalArgumentException("TargetDate, from, and to must not be null");
    }

    return !targetDate.isBefore(from) && !targetDate.isAfter(to);
  }

  public static boolean doPeriodsOverlap(
      LocalDate start1, LocalDate end1, LocalDate start2, LocalDate end2) {
    return !start1.isAfter(end2) && !start2.isAfter(end1);
  }
  

  public static LocalDate mapToLocalDate(String input) {

    if (StringUtils.isNotBlank(input)) {
      if (input.endsWith(ZERO_DAY)) {
        input = transformDateStartingFromZeroDay(input);
      }
      return LocalDate.parse(input, YYYY_MM_DD_DTF);
    }
    return null;
  }

  private static String transformDateStartingFromZeroDay(String input) {
    return input.substring(DATE_BEGIN_INDEX, DATE_CORRECT_PART_END_INDEX) + FIRST_DAY_OF_MONTH;
  }
}
