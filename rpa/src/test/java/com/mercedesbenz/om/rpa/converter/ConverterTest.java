package com.mercedesbenz.om.rpa.converter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.junit.jupiter.api.Test;

class ConverterTest {

  @Test
  void should_convert() {
    // given
    String fieldOne = "in";
    double fieldTwo = 3.0;
    List<String> fieldThree = List.of("1", "2");
    ConverterTestHelper toConvert = new ConverterTestHelper(fieldOne, fieldTwo, fieldThree);
    // when
    Map<String, Object> result = Converter.convert(toConvert);
    // then
    assertEquals(3, result.size());
    assertThat(result)
        .containsEntry("fieldOne", fieldOne)
        .containsEntry("fieldTwo", fieldTwo)
        .containsEntry("fieldThree", fieldThree);
  }

  @Test
  void should_unconvert() {
    // given
    String fieldOne = "in";
    double fieldTwo = 3.0;
    List<String> fieldThree = List.of("1", "2");
    Map<String, Object> input = Map.of("fieldOne", fieldOne, "fieldTwo", fieldTwo, "fieldThree",
        fieldThree);
    // when
    ConverterTestHelper result = Converter.unconvert(ConverterTestHelper.class, input);
    // then
    assertEquals(fieldOne, result.getFieldOne());
    assertEquals(fieldTwo, result.getFieldTwo());
    assertEquals(fieldThree, result.getFieldThree());
  }

  @Data
  @AllArgsConstructor
  @NoArgsConstructor
  private static class ConverterTestHelper {

    private String fieldOne;
    private Double fieldTwo;
    private List<String> fieldThree;
  }
}
