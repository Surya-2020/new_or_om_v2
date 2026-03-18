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

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mercedesbenz.om.common.property.VarProperty;

import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public record VarClient(RestTemplate varRestTemplate, VarProperty varProperty) {

	@SneakyThrows
	public <T, V> ResponseEntity<T> postRequest(String url, String accessToken, V body, Class<T> clazz) {
		logSendRequestInfo(url);
		var headers = new HttpHeaders();
		headers.setBearerAuth(accessToken);
		headers.setContentType(MediaType.APPLICATION_JSON);
		String json = new ObjectMapper().writeValueAsString(body);
		var entity = new HttpEntity<>(json, headers);
		try {
			return varRestTemplate.exchange(url, HttpMethod.POST, entity, clazz);
		} catch (HttpClientErrorException | HttpServerErrorException | UnknownHttpStatusCodeException e) {
			log.error("Exception occured while calling Var interface : {}", e.getMessage());
		} catch (Exception e) {
			log.error("Exception occured while calling Var interface : {}", e.getMessage());
		}
		return null;
	}

	private static void logSendRequestInfo(String url) {
		log.info("Sending request to VAR interface. Url: {}", url);
	}

	@SneakyThrows
	public <T> ResponseEntity<T> getAccessToken(String url, Class<T> clazz) {
		logSendRequestAccessUrl(url);
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
		headers.setBasicAuth(varProperty.varToken().clientId(), varProperty.varToken().clientSecret());

		MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
		body.add("grant_type", GRANT_TYPE);

		var entity = new HttpEntity<>(body, headers);

		try {
			return varRestTemplate.exchange(url, HttpMethod.POST, entity, clazz);
		} catch (HttpClientErrorException | HttpServerErrorException | UnknownHttpStatusCodeException e) {
			log.error("Exception occured while calling access token url : {}", e.getMessage());

		} catch (RuntimeException e) {
			log.error("Exception occured while calling access token url : {}", e.getMessage());

		}
		return null;
	}

	private void logSendRequestAccessUrl(String url) {		
		log.info("Sending request for access token. Url: {}", url);
	}

}
