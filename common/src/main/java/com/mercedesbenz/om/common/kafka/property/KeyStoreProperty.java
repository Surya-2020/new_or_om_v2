package com.mercedesbenz.om.common.kafka.property;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "key")
public record KeyStoreProperty(Store store) {

  public record Store(String location, String password) {

  }
}
