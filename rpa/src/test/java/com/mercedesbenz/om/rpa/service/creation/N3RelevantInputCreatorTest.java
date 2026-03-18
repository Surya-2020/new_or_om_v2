package com.mercedesbenz.om.rpa.service.creation;

import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.mercedesbenz.om.common.dto.ZwangsVerbindungDto;
import com.mercedesbenz.om.common.dto.rpa.ZwangVerbindungPriceDTO;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class N3RelevantInputCreatorTest {

  @Test
  void should_createN3RelevantInput_whenInputAbhScopesSizeIsZero() {
    // given
    ZwangsVerbindungDto build = ZwangsVerbindungDto.builder()
                                                   .abhPrice(2.00)
                                                   .abhCode("S01R")
                                                   .bwfpsCodeDescription("description")
                                                   .build();

    ZwangVerbindungPriceDTO firstZwangVerbindungPriceDto = ZwangVerbindungPriceDTO.createOf(build);
    ZwangVerbindungPriceDTO secondZwangVerbindungPriceDto = ZwangVerbindungPriceDTO.createOf(build);
    List<ZwangVerbindungPriceDTO> n3CodeRelatedPrice = asList(firstZwangVerbindungPriceDto,
        secondZwangVerbindungPriceDto);
    int abhScopesSize = 0;
    // when
    Map<String, Object> result = N3RelevantInputCreator
        .create(n3CodeRelatedPrice, abhScopesSize);
    // then
    assertEquals(11, result.size());
    assertEquals("N3", result.get("n3"));
    assertEquals("N", result.get("rabattfahig"));
    assertEquals("020", result.get("kontierungsschlusselAufbauten"));
    assertEquals(0, result.get("n3RelevantStart"));
    assertEquals(2, result.get("n3RelevantCount"));
    assertEquals("2,0", result.get("preisAufbautenN3_0"));
    assertEquals("S01R description", result.get("first_description_part_0"));
    assertEquals("", result.get("second_description_part_0"));
    assertEquals("2,0", result.get("preisAufbautenN3_1"));
    assertEquals("S01R description", result.get("first_description_part_1"));
    assertEquals("", result.get("second_description_part_1"));
  }

  @Test
  void should_createN3RelevantInput_whenInputAbhScopesSizeIsNonZero() {
    // given
    ZwangsVerbindungDto build = ZwangsVerbindungDto.builder()
                                                   .abhCode("S01R")
                                                   .abhPrice(2.00)
                                                   .bwfpsCodeDescription("description")
                                                   .build();

    ZwangVerbindungPriceDTO firstZwangVerbindungPriceDto = ZwangVerbindungPriceDTO.createOf(build);
    ZwangVerbindungPriceDTO secondZwangVerbindungPriceDto = ZwangVerbindungPriceDTO.createOf(build);
    List<ZwangVerbindungPriceDTO> n3CodeRelatedPrice = asList(firstZwangVerbindungPriceDto,
        secondZwangVerbindungPriceDto);
    int abhScopesSize = 2;
    // when
    Map<String, Object> result = N3RelevantInputCreator
        .create(n3CodeRelatedPrice, abhScopesSize);
    // then
    assertEquals(11, result.size());
    assertEquals("N3", result.get("n3"));
    assertEquals("N", result.get("rabattfahig"));
    assertEquals("020", result.get("kontierungsschlusselAufbauten"));
    assertEquals(2, result.get("n3RelevantStart"));
    assertEquals(2, result.get("n3RelevantCount"));
    assertEquals("2,0", result.get("preisAufbautenN3_2"));
    assertEquals("S01R description", result.get("first_description_part_2"));
    assertEquals("", result.get("second_description_part_2"));
    assertEquals("2,0", result.get("preisAufbautenN3_3"));
    assertEquals("S01R description", result.get("first_description_part_3"));
    assertEquals("", result.get("second_description_part_3"));
  }

  @Test
  void should_createN3RelevantInput_whereInputIsEmpty() {
    // given
    List<ZwangVerbindungPriceDTO> n3CodeRelatedPrice = emptyList();
    int abhScopesSize = 0;
    // when
    Map<String, Object> result = N3RelevantInputCreator
        .create(n3CodeRelatedPrice, abhScopesSize);
    // then
    assertEquals(0, result.size());

  }
}
