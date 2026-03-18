package com.mercedesbenz.om.rpa.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class OrderNotEditableTest {

  @Test
  void should_checkOrderNotEditableException() {
    // given when
    OrderNotEditable result = assertThrows(OrderNotEditable.class, () -> {
      throw new OrderNotEditable("value");
    });
    // then
    assertEquals("Order in afab is not editable - could not insert value", result.getMessage());
  }
}
