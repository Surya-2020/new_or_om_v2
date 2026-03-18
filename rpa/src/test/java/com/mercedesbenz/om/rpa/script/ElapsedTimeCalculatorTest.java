package com.mercedesbenz.om.rpa.script;

import java.time.Instant;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class ElapsedTimeCalculatorTest {

  @Test
  void should_calculateDurationInSeconds() {
    // given
    int expectedResult = 111;
    Instant start = Instant.now();
    Instant end = start.plusSeconds(expectedResult);
    // when
    long result = ElapsedTimeCalculator.calculateDurationInSeconds(start, end);
    // then
    Assertions.assertEquals(expectedResult, result);
  }
}
