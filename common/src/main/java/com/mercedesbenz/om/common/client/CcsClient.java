package com.mercedesbenz.om.common.client;

import static com.mercedesbenz.om.common.util.OmConstants.BAD_REQUEST;

import java.util.concurrent.TimeUnit;

import com.mercedesbenz.om.common.exception.*;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.UnknownHttpStatusCodeException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mercedesbenz.om.common.property.CcsProperty;
import com.mercedesbenz.om.common.util.OmConstants;

import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public record CcsClient(RestTemplate ccsRestTemplate, CcsProperty ccsProperty) {
	
	public static final String BAD_REQUEST_ERROR_LOG="Bad request : {} - {}";
	public static final String UNEXPECTED_ERROR_LOG="An unexpected error occurred: {} - {}";
	public static final String UNEXPECTED_ERROR="An unexpected error occurred";

  @SneakyThrows
  public <T> ResponseEntity<T> sendRequest(String url, Class<T> clazz) {
    logSendRequestInfo(url);
    var headers = new HttpHeaders();
    headers.set(OmConstants.X_API_KEY, ccsProperty.apiKey());
    var entity = new HttpEntity<>("parameters", headers);
    try {
      return ccsRestTemplate.exchange(url,
          HttpMethod.GET,
          entity,
          clazz);
    } catch (HttpClientErrorException | HttpServerErrorException |
             UnknownHttpStatusCodeException e) {
      log.error(BAD_REQUEST_ERROR_LOG, e.getMessage(), e);
      throw new ConfigurationNotFoundException(BAD_REQUEST + e.getMessage());
    } catch (RuntimeException e) {
      log.error(UNEXPECTED_ERROR_LOG, e.getMessage(), e);
      throw new ConfigurationNotFoundException(UNEXPECTED_ERROR);
    }
  }

  @SneakyThrows
  public <T, V> ResponseEntity<T> postRequest(String url, V body, Class<T> clazz) {
    logSendRequestInfo(url);
    var headers = new HttpHeaders();
    headers.set(OmConstants.X_API_KEY, ccsProperty.apiKey());
    headers.setContentType(MediaType.APPLICATION_JSON);
    String json = new ObjectMapper().writeValueAsString(body);
    var entity = new HttpEntity<>(json, headers);
    try {
      return ccsRestTemplate.exchange(url, HttpMethod.POST, entity, clazz);
    } catch (HttpClientErrorException | HttpServerErrorException |
             UnknownHttpStatusCodeException e) {
      log.error(BAD_REQUEST_ERROR_LOG, e.getMessage(), e);
      throw new ConfigurationNotFoundException(BAD_REQUEST + e.getMessage());
    } catch (RuntimeException e) {
      log.error(UNEXPECTED_ERROR_LOG, e.getMessage(), e);
      throw new ConfigurationNotFoundException(UNEXPECTED_ERROR);
    }
  }

  @SneakyThrows
  public <T> ResponseEntity<T> sendRequest(String url,
      ParameterizedTypeReference<T> parameterizedTypeReference) {
    log.info("Sending request to CCS url: {} seconds", url);
    long startTime = System.nanoTime();
    var headers = new HttpHeaders();
    headers.set(OmConstants.X_API_KEY, ccsProperty.apiKey());
    var entity = new HttpEntity<>("parameters", headers);
    try {
      var response = ccsRestTemplate.exchange(url,
          HttpMethod.GET,
          entity,
          parameterizedTypeReference);
      long stopTime = System.nanoTime();
      log.info("CCS processing time: {}",
          TimeUnit.SECONDS.convert(stopTime - startTime, TimeUnit.NANOSECONDS));
      return response;
    }catch (HttpClientErrorException.BadRequest e) {
        log.error(BAD_REQUEST_ERROR_LOG, e.getMessage(), e);
        throw new CcsBadRequestException(BAD_REQUEST + e.getMessage());
    }
    catch (HttpClientErrorException | HttpServerErrorException |
             UnknownHttpStatusCodeException e) {
      log.error(BAD_REQUEST_ERROR_LOG, e.getMessage(), e);
      throw new ConfigurationNotFoundException(BAD_REQUEST + e.getMessage());
    }
  }
  
	@SuppressWarnings("unchecked")
	@SneakyThrows
	public <T> ResponseEntity<T> sendRequestForOnlineCode(String url, Class<T> clazz) {
		logSendRequestInfo(url);
		var headers = new HttpHeaders();
		headers.set(OmConstants.X_API_KEY, ccsProperty.apiKey());
		var entity = new HttpEntity<>("parameters", headers);
		try {
			return ccsRestTemplate.exchange(url,
			          HttpMethod.GET,
			          entity,
			          clazz);
		} catch (HttpStatusCodeException e) {
			HttpStatus status = (HttpStatus) e.getStatusCode();
			if (status == HttpStatus.BAD_REQUEST) {
				throw new InvalidCodeFormatValidationException("Online code is invalid.", null);
			} else if (status == HttpStatus.FORBIDDEN) {
				throw new AccessDeniedException();
			} else if (status == HttpStatus.NOT_FOUND) {
				throw new OnlineCodeConfigurationNotFoundException("Configuration has not been found as it does not exist.");
			} else {
				throw new RuntimeException(UNEXPECTED_ERROR);
			}
		} catch (RuntimeException e) {
			log.error(UNEXPECTED_ERROR_LOG, e.getMessage(), e);
			throw new RuntimeException(UNEXPECTED_ERROR);
		}
	}

  private static void logSendRequestInfo(String url) {
    log.info("Sending request to CCS url: {}", url);
  }
}
