package com.mercedesbenz.om.rpa.exception;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class InvalidDataTest {

  @Test
  void should_checkInvalidDataException() {
    // given when
    InvalidData result = assertThrows(InvalidData.class, () -> {
      throw new InvalidData("element", "description");
    });
    // then
    assertEquals("Invalid field(s): `element`. Description: `description`", result.getMessage());
  }
}
