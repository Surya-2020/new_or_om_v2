package com.mercedesbenz.om.dc.property;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "trust")
public record TrustStoreProperty(Store store) {

  public record Store(String location, String password) {

  }
}
