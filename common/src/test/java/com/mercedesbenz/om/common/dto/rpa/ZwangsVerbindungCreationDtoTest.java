package com.mercedesbenz.om.common.dto.rpa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

import java.util.Collections;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ZwangsVerbindungCreationDtoTest {

  @Mock
  private Consumer<ZwangsVerbindungCreationDto> validation;

  private static Stream<Arguments> provideOfferDetails() {
    return Stream.of(
        Arguments.of(StringUtils.repeat("0", 0), true),
        Arguments.of(StringUtils.repeat("1", 1), true),
        Arguments.of(StringUtils.repeat("2", 100), true),
        Arguments.of(StringUtils.repeat("3", 101), false),
        Arguments.of(StringUtils.repeat("4", 102), false));
  }

  @Test
  void should_create() {
    // given when
    ZwangsVerbindungCreationDto zwangsVerbindungCreationDto = ZwangsVerbindungCreationDto
        .builder()
        .offerDetails("offerDetails")
        .preisAufbauten("preisAufbauten")
        .regieKosten("regieKosten")
        .purchaseNumber("purchaseNumber")
        .build();

    // then
    assertEquals("offerDetails", zwangsVerbindungCreationDto.getOfferDetails());
    assertEquals("preisAufbauten", zwangsVerbindungCreationDto.getPreisAufbauten());
    assertEquals("regieKosten", zwangsVerbindungCreationDto.getRegieKosten());
    assertEquals("purchaseNumber", zwangsVerbindungCreationDto.getPurchaseNumber());
  }

  @Test
  void should_validate() {
    // given
    ZwangsVerbindungCreationDto zwangsVerbindungCreationDto = ZwangsVerbindungCreationDto.builder()
                                                                                         .build();

    // when
    zwangsVerbindungCreationDto.validate(validation);

    // then
    verify(validation).accept(zwangsVerbindungCreationDto);
  }

  @Test
  void should_convert() {
    // given
    ZwangsVerbindungCreationDto zwangsVerbindungCreationDto = ZwangsVerbindungCreationDto.builder()
                                                                                         .build();
    Map<String, Object> expectedResult = Collections.emptyMap();
    Function<ZwangsVerbindungCreationDto, Map<String, Object>> converter = i -> expectedResult;

    // when
    Map<String, Object> result = zwangsVerbindungCreationDto.convert(converter);

    // then
    assertEquals(expectedResult, result);
  }

  @ParameterizedTest
  @MethodSource("provideOfferDetails")
  void should_checkIfOfferDetailsShorterThanHundredAndOneCharacter(
      String offerDetails, boolean expected) {
    // given
    ZwangsVerbindungCreationDto zwangsVerbindungCreationDto = ZwangsVerbindungCreationDto
        .builder()
        .offerDetails(offerDetails)
        .build();
    // when
    boolean result = zwangsVerbindungCreationDto.isOfferDetailsValid();
    // then
    assertEquals(expected, result);
  }
}
