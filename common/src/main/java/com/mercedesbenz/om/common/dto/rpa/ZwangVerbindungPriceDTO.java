package com.mercedesbenz.om.common.dto.rpa;

import com.mercedesbenz.om.common.dto.ZwangsVerbindungDto;
import java.util.Arrays;
import java.util.List;
import org.apache.commons.lang3.StringUtils;

public record ZwangVerbindungPriceDTO(String code,
                                      String codeDescription,
                                      Double price) {

  private static final Integer AFAB_DESCRIPTION_LIMIT = 50;
  private static final String SPLIT_REGEX = "(?<=\\G.{" + AFAB_DESCRIPTION_LIMIT + "})";
  public static final int INDEX_OF_FIRST_AFAB_DESCRIPTIONS_PART = 0;
  public static final int INDEX_OF_SECOND_AFAB_DESCRIPTIONS_PART = 1;

  public static ZwangVerbindungPriceDTO createOf(ZwangsVerbindungDto input) {

    return new ZwangVerbindungPriceDTO(
        StringUtils.defaultIfEmpty(input.getAbhCode(), StringUtils.EMPTY),
        StringUtils.defaultIfEmpty(input.getBwfpsCodeDescription(), StringUtils.EMPTY),
        input.getAbhPrice());
  }

  public String getPriceInAfabFormat() {
    return AfabPriceFormatter.toAfabPriceFormat(price);
  }

  public String getFistPartOfAfabDescription() {
    return getAfabDescription().get(INDEX_OF_FIRST_AFAB_DESCRIPTIONS_PART);
  }

  public String getSecondPartOfAfabDescription() {
    return havAfabDescriptionTwoParts()
        ? getAfabDescription().get(INDEX_OF_SECOND_AFAB_DESCRIPTIONS_PART)
        : StringUtils.EMPTY;
  }

  private boolean havAfabDescriptionTwoParts() {
    return getAfabDescription().size() == 2;
  }

  private List<String> getAfabDescription() {
    return Arrays.asList((code + StringUtils.SPACE + codeDescription).split(SPLIT_REGEX));
  }
}
