package com.mercedesbenz.om.rpa.property;

import java.util.List;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "driver")
public class DriverProperty {

  private static final String PROXY_SERVER_PROPERTY_NAME = "--proxy-server=";
  private String url;
  private String chromedriver;
  private List<String> options;
  private String proxy;

  public String getProxyOption() {
    return PROXY_SERVER_PROPERTY_NAME + proxy;
  }

  public boolean isProxyAvailable() {
    return !StringUtils.isBlank(proxy);
  }
}
