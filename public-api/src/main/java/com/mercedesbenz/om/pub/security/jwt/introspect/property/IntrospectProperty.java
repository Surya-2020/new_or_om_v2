package com.mercedesbenz.om.pub.security.jwt.introspect.property;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "introspect")
public record IntrospectProperty(String scheme,
                                 String baseUrl,
                                 String tokenTypeHint,
                                 String cacheControl,
                                 String username,
                                 String password) {
}
