package com.mercedesbenz.om.rpa.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class PageErrorTest {

  @Test
  void should_checkPageErrorException() {
    // given when
    PageError result = assertThrows(PageError.class, () -> {
      throw new PageError("value");
    });
    // then
    assertEquals("Error on the page: `value`", result.getMessage());
  }
}
