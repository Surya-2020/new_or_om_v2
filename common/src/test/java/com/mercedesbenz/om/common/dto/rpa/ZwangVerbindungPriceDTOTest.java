package com.mercedesbenz.om.common.dto.rpa;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.mercedesbenz.om.common.dto.ZwangsVerbindungDto;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;

class ZwangVerbindungPriceDTOTest {

  @Test
  void should_create_whenAfabDescriptionIsShorterThanFiftyOneCharacters() {
    // given
    ZwangsVerbindungDto zwangsVerbindungDto = ZwangsVerbindungDto.builder()
                                                                 .abhCode("acode")
                                                                 .bwfpsCodeDescription(getDescription(4))
                                                                 .abhPrice(11D)
                                                                 .build();

    // when
    ZwangVerbindungPriceDTO result = ZwangVerbindungPriceDTO.createOf(zwangsVerbindungDto);

    // then
    assertEquals("acode", result.code());
    assertEquals(getDescription(4), result.codeDescription());
    assertEquals("11,0", result.getPriceInAfabFormat());
    assertEquals("acode" + StringUtils.SPACE + getDescription(4),
        result.getFistPartOfAfabDescription());
    assertEquals(StringUtils.EMPTY, result.getSecondPartOfAfabDescription());
  }

  @Test
  void should_create_whenAfabDescriptionIsLongerThanFiftyCharacters() {
    // given
    ZwangsVerbindungDto zwangsVerbindungDto = ZwangsVerbindungDto.builder()
                                                                 .abhCode("acode")
                                                                 .bwfpsCodeDescription(getDescription(5))
                                                                 .abhPrice(11D)
                                                                 .build();

    // when
    ZwangVerbindungPriceDTO result = ZwangVerbindungPriceDTO.createOf(zwangsVerbindungDto);

    // then
    assertEquals("acode", result.code());
    assertEquals(getDescription(5), result.codeDescription());
    assertEquals("11,0", result.getPriceInAfabFormat());
    assertEquals("acode" + StringUtils.SPACE + getDescription(4),
        result.getFistPartOfAfabDescription());
    assertEquals("description", result.getSecondPartOfAfabDescription());
  }

  private static String getDescription(int repeat) {
    return StringUtils.repeat(
        "description", repeat);
  }
}
