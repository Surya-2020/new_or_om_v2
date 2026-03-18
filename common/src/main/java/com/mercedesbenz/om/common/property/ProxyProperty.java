package com.mercedesbenz.om.common.property;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "proxy")
public record ProxyProperty(String url,
                            int port,
                            String username,
                            String password) {
}
