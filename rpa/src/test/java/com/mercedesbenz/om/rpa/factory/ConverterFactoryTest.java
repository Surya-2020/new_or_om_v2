package com.mercedesbenz.om.rpa.factory;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.mercedesbenz.om.common.dto.rpa.AfabOrderInput;
import com.mercedesbenz.om.common.dto.rpa.ZwangsVerbindungCreationDto;
import java.util.Map;
import java.util.function.Function;
import org.junit.jupiter.api.Test;

class ConverterFactoryTest {

  @Test
  void should_getConverter() {
    // given when
    Function<AfabOrderInput, Map<String, Object>> result = ConverterFactory.getConverter();
    // then
    assertNotNull(result);
  }

  @Test
  void should_getZwangsVerbindungCreationConverter() {
    // given when
    Function<ZwangsVerbindungCreationDto, Map<String, Object>> result = ConverterFactory
        .getZwangsVerbindungCreationConverter(1);
    // then
    assertNotNull(result);
  }

  @Test
  void should_checkZwangsVerbindungCreationConverter() {
    // given
    Function<ZwangsVerbindungCreationDto, Map<String, Object>> result = ConverterFactory
        .getZwangsVerbindungCreationConverter(1);
    ZwangsVerbindungCreationDto zwangsVerbindungCreationDto = ZwangsVerbindungCreationDto.builder()
                                                                                         .build();
    // when
    result.apply(zwangsVerbindungCreationDto);
    // then
    assertNotNull(result);
  }
}
