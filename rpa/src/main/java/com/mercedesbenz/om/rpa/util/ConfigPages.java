package com.mercedesbenz.om.rpa.util;


import com.mercedesbenz.om.rpa.loader.PageDefinition;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;


@Builder
@AllArgsConstructor
public class ConfigPages {

  private static final String LOGIN_PAGE_KEY = "login_page";

  private final Map<String, PageDefinition> value;

  public PageDefinition get(String name) {
    return value.get(name);
  }

  public PageDefinition getLoginPage() {
    return value.get(LOGIN_PAGE_KEY);
  }
}
