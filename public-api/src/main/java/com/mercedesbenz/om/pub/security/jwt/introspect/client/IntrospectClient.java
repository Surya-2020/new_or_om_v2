package com.mercedesbenz.om.pub.security.jwt.introspect.client;

import com.mercedesbenz.om.common.exception.ConfigurationNotFoundException;
import com.mercedesbenz.om.pub.security.jwt.introspect.property.IntrospectProperty;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.UnknownHttpStatusCodeException;

@Slf4j
@Component
public record IntrospectClient(RestTemplate ccsRestTemplate, IntrospectProperty introspectProperty) {

    private static final String TOKEN = "token";
    private static final String TOKEN_TYPE_HINT = "token_type_hint";

    @SneakyThrows
    public <T> ResponseEntity<T> sendRequest(String url, String token, Class<T> clazz) {
        log.info("Sending request to introspect url: {}", url);
        var headers = new HttpHeaders();
        headers.set(HttpHeaders.CACHE_CONTROL, introspectProperty.cacheControl());
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.setBasicAuth(introspectProperty.username(), introspectProperty.password());
        var map = new LinkedMultiValueMap<>();
        map.add(TOKEN, token);
        map.add(TOKEN_TYPE_HINT, introspectProperty.tokenTypeHint());
        var entity = new HttpEntity<>(map, headers);
        try {
            return ccsRestTemplate.exchange(url,
                    HttpMethod.POST,
                    entity,
                    clazz);
        } catch (HttpClientErrorException | HttpServerErrorException | UnknownHttpStatusCodeException e) {
            log.error("Bad request : {}", e.getMessage(), e);
            throw new ConfigurationNotFoundException("Bad request. " + e.getMessage());
        }
    }
}
