package com.mercedesbenz.om.common.client;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.UnknownHttpStatusCodeException;
import static com.mercedesbenz.om.common.util.OmConstants.BUSINESS_PROCESS_ID_KEY;
import static com.mercedesbenz.om.common.util.OmConstants.BUSINESS_PROCESS_ID_VALUE;
import static com.mercedesbenz.om.common.util.OmConstants.CALLING_PROCESS_ID_KEY;
import static com.mercedesbenz.om.common.util.OmConstants.AUTH_TOKEN_KEY;
import static com.mercedesbenz.om.common.util.OmConstants.OR_SYSTEM_ID;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mercedesbenz.om.common.exception.GenericException;
import com.mercedesbenz.om.common.exception.ResponseBadRequestException;
import com.mercedesbenz.om.common.exception.ResponseForbiddenException;
import com.mercedesbenz.om.common.exception.ResponseNotFoundException;
import com.mercedesbenz.om.common.exception.ResponseServerErrorException;

import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public record CusmesClient(RestTemplate cusmesRestTemplate) {

	@SneakyThrows
	public <T, V> ResponseEntity<T> postRequest(String url, String accessToken, String baseAuthToken, V body, Class<T> clazz) {
		logSendRequestInfo(url);
		var headers = new HttpHeaders();
		headers.setBearerAuth(accessToken);
		headers.setContentType(MediaType.APPLICATION_JSON);
		headers.setBasicAuth(baseAuthToken);
		headers.set(AUTH_TOKEN_KEY, accessToken);
		headers.set(BUSINESS_PROCESS_ID_KEY, BUSINESS_PROCESS_ID_VALUE);
		headers.set(CALLING_PROCESS_ID_KEY, OR_SYSTEM_ID);
		headers.setContentType(MediaType.APPLICATION_JSON);
		String json = new ObjectMapper().writeValueAsString(body);
		var entity = new HttpEntity<>(json, headers);
		try {
			var response= cusmesRestTemplate.exchange(url, HttpMethod.POST, entity, clazz);
			return response;
		} catch (HttpClientErrorException | HttpServerErrorException | UnknownHttpStatusCodeException e) {
			log.error("Exception occured while calling CusMes interface : {}", e.getMessage());
			HttpStatus status = (HttpStatus) e.getStatusCode();
			if (status == HttpStatus.NOT_FOUND) {
				log.error(e.getMessage());
				throw new ResponseNotFoundException(e.getResponseBodyAsString());
			} else if (status == HttpStatus.BAD_REQUEST) {
				log.error(e.getMessage());
				throw new ResponseBadRequestException(e.getResponseBodyAsString());
			} else if (status == HttpStatus.FORBIDDEN) {
				log.error(e.getMessage());
				throw new ResponseForbiddenException(e.getResponseBodyAsString());
			} else if (status == HttpStatus.INTERNAL_SERVER_ERROR) {
				log.error(e.getMessage());
				throw new ResponseServerErrorException(e.getResponseBodyAsString());
			} else {
				log.error(e.getMessage());
				throw new GenericException(e.getResponseBodyAsString());
			}

		} catch (Exception e) {
			log.error("Exception occured while calling CusMes interface : {}", e.getMessage());
			throw new GenericException(e.getMessage());
		}

	}

	private void logSendRequestInfo(String url) {
		log.info("Sending request to CusMes interface. Url: {}", url);
	}

}
