package com.mercedesbenz.om.common.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.client.AccessTokenClient;
import com.mercedesbenz.om.common.client.CusmesClient;
import com.mercedesbenz.om.common.dto.cusmes.MessageRequestEnvelope;
import com.mercedesbenz.om.common.dto.cusmes.MessageResponseEnvelope;
import com.mercedesbenz.om.common.dto.var.TokenResponse;
import com.mercedesbenz.om.common.exception.AccessTokenGenerationException;
import com.mercedesbenz.om.common.property.CusmesProperty;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class CusmesServiceImplTest {

  private static final String ACCESS_TOKEN = "test-access-token";
  private static final String BASE_AUTH_TOKEN = "base-auth-token";
  private static final String SCHEME = "https";
  private static final String BASE_URL = "cusmes.example.com";
  private static final String URL_PATH = "/api/message";

  @Mock
  private AccessTokenClient accessTokenClient;

  @Mock
  private CusmesClient cusmesClient;

  @Mock
  private CusmesProperty cusmesProperty;

  @Mock
  private CusmesProperty.CusmesToken cusmesToken;

  private CusmesServiceImpl cusmesService;

  @BeforeEach
  void setUp() {
    when(cusmesProperty.scheme()).thenReturn(SCHEME);
    when(cusmesProperty.baseUrl()).thenReturn(BASE_URL);
    when(cusmesProperty.url()).thenReturn(URL_PATH);
    when(cusmesProperty.cusmesToken()).thenReturn(cusmesToken);
    when(cusmesToken.baseAuthToken()).thenReturn(BASE_AUTH_TOKEN);

    cusmesService = new CusmesServiceImpl(accessTokenClient, cusmesClient, cusmesProperty);
  }

  @Test
  void should_getCusmesResponse_successfully() {
    // given
    MessageRequestEnvelope request = MessageRequestEnvelope.builder().build();
    TokenResponse tokenResponse = TokenResponse.builder()
        .accessToken(ACCESS_TOKEN)
        .build();
    MessageResponseEnvelope expectedResponse = MessageResponseEnvelope.builder().build();

    ResponseEntity<TokenResponse> tokenResponseEntity = ResponseEntity.ok(tokenResponse);
    ResponseEntity<MessageResponseEnvelope> cusmesResponseEntity = ResponseEntity.ok(expectedResponse);

    when(accessTokenClient.getAccessToken(TokenResponse.class, cusmesProperty))
        .thenReturn(tokenResponseEntity);
    when(cusmesClient.postRequest(anyString(), eq(ACCESS_TOKEN), eq(BASE_AUTH_TOKEN), 
        eq(request), eq(MessageResponseEnvelope.class)))
        .thenReturn(cusmesResponseEntity);

    // when
    MessageResponseEnvelope result = cusmesService.getCusmesResponse(request);

    // then
    assertNotNull(result);
    verify(accessTokenClient, times(1)).getAccessToken(TokenResponse.class, cusmesProperty);
    verify(cusmesClient, times(1)).postRequest(anyString(), eq(ACCESS_TOKEN), eq(BASE_AUTH_TOKEN), 
        eq(request), eq(MessageResponseEnvelope.class));
  }

  @Test
  void should_returnNull_whenCusmesClientResponseIsNull() {
    // given
    MessageRequestEnvelope request = MessageRequestEnvelope.builder().build();
    TokenResponse tokenResponse = TokenResponse.builder()
        .accessToken(ACCESS_TOKEN)
        .build();

    ResponseEntity<TokenResponse> tokenResponseEntity = ResponseEntity.ok(tokenResponse);

    when(accessTokenClient.getAccessToken(TokenResponse.class, cusmesProperty))
        .thenReturn(tokenResponseEntity);
    when(cusmesClient.postRequest(anyString(), eq(ACCESS_TOKEN), eq(BASE_AUTH_TOKEN), 
        eq(request), eq(MessageResponseEnvelope.class)))
        .thenReturn(null);

    // when
    MessageResponseEnvelope result = cusmesService.getCusmesResponse(request);

    // then
    assertNull(result);
    verify(accessTokenClient, times(1)).getAccessToken(TokenResponse.class, cusmesProperty);
    verify(cusmesClient, times(1)).postRequest(anyString(), eq(ACCESS_TOKEN), eq(BASE_AUTH_TOKEN), 
        eq(request), eq(MessageResponseEnvelope.class));
  }

  @Test
  void should_getCusmesResponse_withDifferentRequest() {
    // given
    MessageRequestEnvelope request = MessageRequestEnvelope.builder()
        .build();
    TokenResponse tokenResponse = TokenResponse.builder()
        .accessToken("different-token")
        .build();
    MessageResponseEnvelope expectedResponse = MessageResponseEnvelope.builder().build();

    ResponseEntity<TokenResponse> tokenResponseEntity = ResponseEntity.ok(tokenResponse);
    ResponseEntity<MessageResponseEnvelope> cusmesResponseEntity = ResponseEntity.ok(expectedResponse);

    when(accessTokenClient.getAccessToken(TokenResponse.class, cusmesProperty))
        .thenReturn(tokenResponseEntity);
    when(cusmesClient.postRequest(anyString(), eq("different-token"), eq(BASE_AUTH_TOKEN), 
        eq(request), eq(MessageResponseEnvelope.class)))
        .thenReturn(cusmesResponseEntity);

    // when
    MessageResponseEnvelope result = cusmesService.getCusmesResponse(request);

    // then
    assertNotNull(result);
    verify(accessTokenClient, times(1)).getAccessToken(TokenResponse.class, cusmesProperty);
  }

  @Test
  void should_buildCorrectUrl_whenCallingCusmesClient() {
    // given
    MessageRequestEnvelope request = MessageRequestEnvelope.builder().build();
    TokenResponse tokenResponse = TokenResponse.builder()
        .accessToken(ACCESS_TOKEN)
        .build();
    MessageResponseEnvelope expectedResponse = MessageResponseEnvelope.builder().build();

    ResponseEntity<TokenResponse> tokenResponseEntity = ResponseEntity.ok(tokenResponse);
    ResponseEntity<MessageResponseEnvelope> cusmesResponseEntity = ResponseEntity.ok(expectedResponse);

    when(accessTokenClient.getAccessToken(TokenResponse.class, cusmesProperty))
        .thenReturn(tokenResponseEntity);
    when(cusmesClient.postRequest(SCHEME + "://" + BASE_URL + URL_PATH, 
        ACCESS_TOKEN, BASE_AUTH_TOKEN, request, MessageResponseEnvelope.class))
        .thenReturn(cusmesResponseEntity);

    // when
    MessageResponseEnvelope result = cusmesService.getCusmesResponse(request);

    // then
    assertNotNull(result);
    verify(cusmesClient, times(1)).postRequest(SCHEME + "://" + BASE_URL + URL_PATH, 
        ACCESS_TOKEN, BASE_AUTH_TOKEN, request, MessageResponseEnvelope.class);
  }
}
