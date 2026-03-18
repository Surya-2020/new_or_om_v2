package com.mercedesbenz.om.common.client;

import com.mercedesbenz.om.common.dto.abh.AbhInquiry;
import com.mercedesbenz.om.common.dto.abh.AbhWrapper;
import com.mercedesbenz.om.common.exception.ConfigurationNotFoundException;
import com.mercedesbenz.om.common.property.AbhProperty;
import com.mercedesbenz.om.common.util.OmConstants;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Optional;

@Slf4j
@Component
public record AbhClient(AbhProperty abhProperty,
                        RestTemplate abhRestTemplate) {

    @SneakyThrows
    public AbhInquiry sendRequest(String gcApprovalNumber) {
        var headers = new HttpHeaders();
        headers.set(OmConstants.X_API_KEY, abhProperty.apiKey());
        var entity = new HttpEntity<>(headers);

        var url = UriComponentsBuilder.newInstance()
                .scheme(abhProperty.scheme())
                .host(abhProperty.baseUrl())
                .path(abhProperty.releases().url())
                .buildAndExpand(gcApprovalNumber)
                .toUriString();

        log.info("Sending request to ABH " + url);
        var response = abhRestTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                AbhWrapper.class);
        return Optional.ofNullable(response.getBody())
                .map(AbhWrapper::getInquiry)
                .orElseThrow(ConfigurationNotFoundException::new);
    }

    @SneakyThrows
    public String getHealth() {
        var headers = new HttpHeaders();
        headers.set(OmConstants.X_API_KEY, abhProperty.apiKey());
        var entity = new HttpEntity<>(headers);

        var url = UriComponentsBuilder.newInstance()
                                      .scheme(abhProperty.scheme())
                                      .host(abhProperty.baseUrl())
                                      .path(abhProperty.health().url())
                                      .buildAndExpand()
                                      .toUriString();

        log.info("Sending request to ABH " + url);
        var response = abhRestTemplate.exchange(
            url,
            HttpMethod.GET,
            entity,
            String.class);
        return Optional.ofNullable(response.getBody()).orElse("NOT_FOUND");
    }
}
