package com.mercedesbenz.om.rpa.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class LoginErrorTest {

  @Test
  void should_checkLoginErrorException() {
    // given when
    LoginError result = assertThrows(LoginError.class, () -> {
      throw new LoginError();
    });
    // then
    assertEquals("Did not manage to login to Afab.", result.getMessage());
  }
}
