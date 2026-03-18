package com.mercedesbenz.om.common.client;

import static com.mercedesbenz.om.common.util.OmConstants.GRANT_TYPE;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.UnknownHttpStatusCodeException;
import org.springframework.web.util.UriComponentsBuilder;

import com.mercedesbenz.om.common.property.CusmesProperty;
import com.mercedesbenz.om.common.property.DelasProperty;

import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public record AccessTokenClient(RestTemplate accessTokenRestTemplate) {

	@SneakyThrows
	public <R, T> ResponseEntity<R> getAccessToken(Class<R> clazz, T property) {
		String url = buildTokenUrl(property);
		logSendRequestAccessUrl(url);
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
		MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
		setAuthHeaders(headers, property, body);

		body.add("grant_type", GRANT_TYPE);
		var entity = new HttpEntity<>(body, headers);

		try {
			return accessTokenRestTemplate.exchange(url, HttpMethod.POST, entity, clazz);
		} catch (HttpClientErrorException | HttpServerErrorException | UnknownHttpStatusCodeException e) {
			log.error("Exception occured while calling access token url : {}", e.getMessage());

		} catch (RuntimeException e) {
			log.error("Exception occured while calling access token url : {}", e.getMessage());

		}
		return null;
	}

	private <T> void setAuthHeaders(HttpHeaders headers, T property, MultiValueMap<String, String> body) {
		if (property instanceof DelasProperty delasProperty) {
			headers.setBasicAuth(delasProperty.delasToken().clientId(), delasProperty.delasToken().clientSecret());
		} else if (property instanceof CusmesProperty cusmesProperty) {
			headers.setBasicAuth(cusmesProperty.cusmesToken().clientId(), cusmesProperty.cusmesToken().clientSecret());
			body.add("scope", cusmesProperty.cusmesToken().scope());
		}

	}

	private void logSendRequestAccessUrl(String url) {
		log.info("Sending request for access token. Url: {}", url);
	}

	private <T> String buildTokenUrl(T property) {
		if (property instanceof DelasProperty delasProperty) {
			return UriComponentsBuilder.newInstance().scheme(delasProperty.scheme())
					.host(delasProperty.delasToken().baseUrl()).build().toUriString();
		} else if (property instanceof CusmesProperty cusmesProperty) {
			return UriComponentsBuilder.newInstance().scheme(cusmesProperty.scheme())
					.host(cusmesProperty.cusmesToken().baseUrl()).build().toUriString();
		}
		return null;
	}

}
