package com.mercedesbenz.om.pub.security.jwt.introspect.service;

import com.mercedesbenz.om.pub.security.jwt.introspect.client.IntrospectClient;
import com.mercedesbenz.om.pub.security.jwt.introspect.property.IntrospectProperty;
import com.mercedesbenz.om.pub.security.jwt.model.Jwt;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

@Slf4j
@Service
public record IntrospectService(IntrospectClient client, IntrospectProperty property) {

    public Jwt introspect(String token) {
        var url = UriComponentsBuilder.newInstance()
                .scheme(property().scheme())
                .host(property.baseUrl())
                .build()
                .toUriString();
        return client.sendRequest(url, token, Jwt.class).getBody();
    }
}
