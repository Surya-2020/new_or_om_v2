package com.mercedesbenz.om.rpa.loader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.mercedesbenz.om.rpa.util.ConfigPages;
import org.junit.jupiter.api.Test;

class ConfigLoaderTest {

  @Test
  void should_loadConfig() {
    // given
    ConfigLoader configLoader = new ConfigLoader();
    // when
    ConfigPages result = configLoader.load("test-config.yml");
    // then
    assertNotNull(result);
    PageDefinition loginPage = result.get("login_page");
    assertNotNull(loginPage);
    assertEquals(11,loginPage.getElements().size());
  }
}
