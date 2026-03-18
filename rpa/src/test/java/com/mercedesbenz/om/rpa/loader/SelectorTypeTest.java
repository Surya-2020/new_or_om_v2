package com.mercedesbenz.om.rpa.loader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

class SelectorTypeTest {

  @Test
  void should_getIdLocator() {
    // given
    SelectorType selectorType = SelectorType.ID;
    // when
    By result = selectorType.getLocator("some");
    // then
    assertNotNull(result);
    assertEquals("By.id: some", result.toString());
  }

  @Test
  void should_getXpathLocator() {
    // given
    SelectorType selectorType = SelectorType.XPATH;
    // when
    By result = selectorType.getLocator("some");
    // then
    assertNotNull(result);
    assertEquals("By.xpath: some", result.toString());
  }
}
