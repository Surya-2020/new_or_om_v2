package com.mercedesbenz.om.common.dto.rpa;

import static java.util.Objects.isNull;
import static org.apache.commons.lang3.ObjectUtils.isEmpty;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import lombok.Builder;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

@Data
@Builder
public class OfferDto {

  private static final String FORWARD_SLASH_CHARACTER = "/";
  private static final DateTimeFormatter INPUT_FORMATTER = DateTimeFormatter
      .ofPattern("yyyy-MM-dd");
  private static final DateTimeFormatter OUTPUT_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yy");
  private static final String PATTERN_PREFIX = "A" + StringUtils.SPACE;
  private String offerNumber;
  private List<String> packageNumbers;
  private String offerDate;

  public void addPackageNumbers(List<String> input) {
    if (isNull(packageNumbers)) {
      packageNumbers = new ArrayList<>();
    }
    packageNumbers.addAll(input);
  }

  public String getPattern() {
    return PATTERN_PREFIX
        + offerNumber
        + getPackageNumbersPatternPart()
        + StringUtils.SPACE
        + geFormattedOfferDate();
  }

  private String getPackageNumbersPatternPart() {
    return isEmpty(packageNumbers)
        ? StringUtils.EMPTY
        : FORWARD_SLASH_CHARACTER + String.join(FORWARD_SLASH_CHARACTER, packageNumbers);
  }

  private String geFormattedOfferDate() {
    LocalDate date = LocalDate.parse(offerDate, INPUT_FORMATTER);
    return date.format(OUTPUT_FORMATTER);
  }
}
