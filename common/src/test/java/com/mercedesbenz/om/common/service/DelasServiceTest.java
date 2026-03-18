package com.mercedesbenz.om.common.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.ResponseEntity;

import com.mercedesbenz.om.common.client.AccessTokenClient;
import com.mercedesbenz.om.common.client.DelasClient;
import com.mercedesbenz.om.common.dto.delas.OrderConfirmationRequestDTO;
import com.mercedesbenz.om.common.dto.delas.OrderConfirmationResponse;
import com.mercedesbenz.om.common.dto.var.TokenResponse;
import com.mercedesbenz.om.common.exception.AccessTokenGenerationException;
import com.mercedesbenz.om.common.exception.DataValidationException;
import com.mercedesbenz.om.common.property.DelasProperty;

import com.mercedesbenz.om.common.service.impl.DelasServiceImpl;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class DelasServiceTest {

	@Mock
	private AccessTokenClient accessTokenClient;

	@Mock
	private DelasClient delasClient;

	@Mock
	private DelasProperty delasProperty;

	@Mock
	private ResponseEntity<TokenResponse> tokenResponseEntity;

	@Mock
	private ResponseEntity<OrderConfirmationResponse> orderConfirmationResponseEntity;

	private DelasServiceImpl delasService;
	private TokenResponse tokenResponse;
	private OrderConfirmationRequestDTO orderConfirmationRequest;
	private OrderConfirmationResponse orderConfirmationResponse;

	@BeforeEach
	void setUp() {
		delasService = new DelasServiceImpl(accessTokenClient, delasClient, delasProperty);

		tokenResponse = new TokenResponse();
		tokenResponse.setAccessToken("test-access-token");

		orderConfirmationRequest = new OrderConfirmationRequestDTO();
		orderConfirmationResponse = new OrderConfirmationResponse();

		when(delasProperty.scheme()).thenReturn("https");
		when(delasProperty.baseUrl()).thenReturn("api.example.com");
		when(delasProperty.url()).thenReturn("/order/confirmation");
	}

	@Test
	void getOrderConfirmationPdfDocument_WhenTokenResponseIsNotNullAndDelasClientReturnsResponse_ShouldReturnOrderConfirmationResponse() {
		// Given
		when(accessTokenClient.getAccessToken(TokenResponse.class, delasProperty)).thenReturn(tokenResponseEntity);
		when(tokenResponseEntity.getBody()).thenReturn(tokenResponse);
		when(delasClient.postRequest(anyString(), anyString(), eq(orderConfirmationRequest),
				eq(OrderConfirmationResponse.class))).thenReturn(orderConfirmationResponseEntity);
		when(orderConfirmationResponseEntity.getBody()).thenReturn(orderConfirmationResponse);

		// When
		OrderConfirmationResponse result = delasService.getOrderConfirmationPdfDocument(orderConfirmationRequest);

		// Then
		assertNotNull(result);
		assertEquals(orderConfirmationResponse, result);
		verify(accessTokenClient).getAccessToken(TokenResponse.class, delasProperty);
		verify(delasClient).postRequest("https://api.example.com/order/confirmation", "test-access-token",
				orderConfirmationRequest, OrderConfirmationResponse.class);
		verify(orderConfirmationResponseEntity).getBody();
	}

	@Test
	void getOrderConfirmationPdfDocument_WhenTokenResponseIsNotNullButDelasClientReturnsNull_ShouldReturnNull() {
		// Given
		when(accessTokenClient.getAccessToken(TokenResponse.class, delasProperty)).thenReturn(tokenResponseEntity);
		when(tokenResponseEntity.getBody()).thenReturn(tokenResponse);
		when(delasClient.postRequest(anyString(), anyString(), eq(orderConfirmationRequest),
				eq(OrderConfirmationResponse.class))).thenReturn(null);

		// When
		OrderConfirmationResponse result = delasService.getOrderConfirmationPdfDocument(orderConfirmationRequest);

		// Then
		assertNull(result);
		verify(accessTokenClient).getAccessToken(TokenResponse.class, delasProperty);
		verify(delasClient).postRequest("https://api.example.com/order/confirmation", "test-access-token",
				orderConfirmationRequest, OrderConfirmationResponse.class);
	}
	
	@Test
	void getOrderConfirmationPdfDocument_WhenTokenResponseIsNull() {
		// Given
		when(accessTokenClient.getAccessToken(TokenResponse.class, delasProperty)).thenReturn(null);
		when(tokenResponseEntity.getBody()).thenReturn(null);
	
		// When
		  AccessTokenGenerationException exception = assertThrows(AccessTokenGenerationException.class, () -> {
			  delasService.getOrderConfirmationPdfDocument(orderConfirmationRequest);
		    });
		    assertEquals("Access token generation is unsuccessful",
		        exception.getMessage());
		
	
	}

}
