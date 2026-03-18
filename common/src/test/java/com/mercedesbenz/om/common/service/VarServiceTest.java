package com.mercedesbenz.om.common.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.ResponseEntity;

import com.mercedesbenz.om.common.client.VarClient;
import com.mercedesbenz.om.common.dto.var.RecordType130;
import com.mercedesbenz.om.common.dto.var.TokenResponse;
import com.mercedesbenz.om.common.dto.var.ValuationRequest;
import com.mercedesbenz.om.common.dto.var.ValuationResponse;
import com.mercedesbenz.om.common.property.VarProperty;
import com.mercedesbenz.om.common.service.impl.VarServiceImpl;
import com.mercedesbenz.om.common.util.OmConstants;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class VarServiceTest {

	@Mock
	private VarClient varClient;

	@Mock
	private VarProperty varProperty;

	@Mock
	private VarProperty.VarToken varToken;

	@Mock
	private ResponseEntity<TokenResponse> tokenResponseEntity;

	@Mock
	private ResponseEntity<ValuationResponse> valuationResponseEntity;

	private VarServiceImpl varService;
	private TokenResponse tokenResponse;
	private ValuationRequest valuationRequest;
	private ValuationResponse valuationResponse;

	@BeforeEach
	void setUp() {
		varService = new VarServiceImpl(varClient, varProperty);

		tokenResponse = new TokenResponse();
		tokenResponse.setAccessToken("test-access-token");

		valuationRequest = ValuationRequest.builder()
				.functionCode("0000")
				.orderNumber("COM12345")
				.requestedRecordTypes(List.of("130"))
				.build();

		valuationResponse = new ValuationResponse();
		valuationResponse.setResponseCode("200");
		valuationResponse.setMessage("Success");

		when(varProperty.scheme()).thenReturn("https");
		when(varProperty.baseUrl()).thenReturn("api.var.example.com");
		when(varProperty.url()).thenReturn("/valuation");
		when(varProperty.varToken()).thenReturn(varToken);
		when(varToken.baseUrl()).thenReturn("auth.var.example.com");
		when(varToken.clientId()).thenReturn("test-client-id");
		when(varToken.clientSecret()).thenReturn("test-client-secret");
	}

	// ========== Tests for getAccessToken() ==========

	@Test
	void getAccessToken_WhenVarClientReturnsToken_ShouldReturnTokenResponse() {
		// Given
		when(varClient.getAccessToken(anyString(), eq(TokenResponse.class))).thenReturn(tokenResponseEntity);
		when(tokenResponseEntity.getBody()).thenReturn(tokenResponse);

		// When
		TokenResponse result = varService.getAccessToken();

		// Then
		assertNotNull(result);
		assertEquals("test-access-token", result.getAccessToken());
		verify(varClient).getAccessToken("https://auth.var.example.com", TokenResponse.class);
	}

	@Test
	void getAccessToken_WhenVarClientReturnsNull_ShouldReturnNull() {
		// Given
		when(varClient.getAccessToken(anyString(), eq(TokenResponse.class))).thenReturn(null);

		// When
		TokenResponse result = varService.getAccessToken();

		// Then
		assertNull(result);
		verify(varClient).getAccessToken("https://auth.var.example.com", TokenResponse.class);
	}

	@Test
	void getAccessToken_WhenResponseEntityBodyIsNull_ShouldReturnNull() {
		// Given
		when(varClient.getAccessToken(anyString(), eq(TokenResponse.class))).thenReturn(tokenResponseEntity);
		when(tokenResponseEntity.getBody()).thenReturn(null);

		// When
		TokenResponse result = varService.getAccessToken();

		// Then
		assertNull(result);
	}

	// ========== Tests for getRecordType() ==========

	@Test
	void getRecordType_WhenTokenIsValidAndVarClientReturnsResponse_ShouldReturnValuationResponse() {
		// Given
		when(varClient.getAccessToken(anyString(), eq(TokenResponse.class))).thenReturn(tokenResponseEntity);
		when(tokenResponseEntity.getBody()).thenReturn(tokenResponse);
		when(varClient.postRequest(anyString(), anyString(), eq(valuationRequest), eq(ValuationResponse.class)))
				.thenReturn(valuationResponseEntity);
		when(valuationResponseEntity.getBody()).thenReturn(valuationResponse);

		// When
		ValuationResponse result = varService.getRecordType(valuationRequest);

		// Then
		assertNotNull(result);
		assertEquals("200", result.getResponseCode());
		assertEquals("Success", result.getMessage());
		verify(varClient).getAccessToken("https://auth.var.example.com", TokenResponse.class);
		verify(varClient).postRequest("https://api.var.example.com/valuation", "test-access-token",
				valuationRequest, ValuationResponse.class);
	}

	@Test
	void getRecordType_WhenTokenResponseIsNull_ShouldReturnNull() {
		// Given
		when(varClient.getAccessToken(anyString(), eq(TokenResponse.class))).thenReturn(null);

		// When
		ValuationResponse result = varService.getRecordType(valuationRequest);

		// Then
		assertNull(result);
		verify(varClient).getAccessToken("https://auth.var.example.com", TokenResponse.class);
		verify(varClient, never()).postRequest(anyString(), anyString(), any(), any());
	}

	@Test
	void getRecordType_WhenTokenIsValidButVarClientReturnsNull_ShouldReturnNull() {
		// Given
		when(varClient.getAccessToken(anyString(), eq(TokenResponse.class))).thenReturn(tokenResponseEntity);
		when(tokenResponseEntity.getBody()).thenReturn(tokenResponse);
		when(varClient.postRequest(anyString(), anyString(), eq(valuationRequest), eq(ValuationResponse.class)))
				.thenReturn(null);

		// When
		ValuationResponse result = varService.getRecordType(valuationRequest);

		// Then
		assertNull(result);
		verify(varClient).postRequest("https://api.var.example.com/valuation", "test-access-token",
				valuationRequest, ValuationResponse.class);
	}

	@Test
	void getRecordType_WhenResponseEntityBodyIsNull_ShouldReturnNull() {
		// Given
		when(varClient.getAccessToken(anyString(), eq(TokenResponse.class))).thenReturn(tokenResponseEntity);
		when(tokenResponseEntity.getBody()).thenReturn(tokenResponse);
		when(varClient.postRequest(anyString(), anyString(), eq(valuationRequest), eq(ValuationResponse.class)))
				.thenReturn(valuationResponseEntity);
		when(valuationResponseEntity.getBody()).thenReturn(null);

		// When
		ValuationResponse result = varService.getRecordType(valuationRequest);

		// Then
		assertNull(result);
	}

	// ========== Tests for prepareRequestAndTriggerVarInterface() ==========

	@Test
	void prepareRequestAndTriggerVarInterface_WhenCommissionNumberIsValidAndRecordTypesExist_ShouldReturnOrderPrice() {
		// Given
		String commissionNumber = "COM12345";
		RecordType130 recordType = new RecordType130();
		recordType.setS13_Order_price(25000.50);

		List<RecordType130> recordTypes = new ArrayList<>();
		recordTypes.add(recordType);

		valuationResponse.setRecordTypes(recordTypes);

		when(varClient.getAccessToken(anyString(), eq(TokenResponse.class))).thenReturn(tokenResponseEntity);
		when(tokenResponseEntity.getBody()).thenReturn(tokenResponse);
		when(varClient.postRequest(anyString(), anyString(), any(ValuationRequest.class), eq(ValuationResponse.class)))
				.thenReturn(valuationResponseEntity);
		when(valuationResponseEntity.getBody()).thenReturn(valuationResponse);

		// When
		Double result = varService.prepareRequestAndTriggerVarInterface(commissionNumber);

		// Then
		assertNotNull(result);
		assertEquals(25000.50, result);
		verify(varClient).getAccessToken(anyString(), eq(TokenResponse.class));
		verify(varClient).postRequest(anyString(), anyString(), any(ValuationRequest.class), eq(ValuationResponse.class));
	}

	@Test
	void prepareRequestAndTriggerVarInterface_WhenCommissionNumberIsBlank_ShouldReturnNull() {
		// Given
		String commissionNumber = "";

		// When
		Double result = varService.prepareRequestAndTriggerVarInterface(commissionNumber);

		// Then
		assertNull(result);
		verify(varClient, never()).getAccessToken(anyString(), any());
		verify(varClient, never()).postRequest(anyString(), anyString(), any(), any());
	}

	@Test
	void prepareRequestAndTriggerVarInterface_WhenCommissionNumberIsNull_ShouldReturnNull() {
		// Given
		String commissionNumber = null;

		// When
		Double result = varService.prepareRequestAndTriggerVarInterface(commissionNumber);

		// Then
		assertNull(result);
		verify(varClient, never()).getAccessToken(anyString(), any());
		verify(varClient, never()).postRequest(anyString(), anyString(), any(), any());
	}

	@Test
	void prepareRequestAndTriggerVarInterface_WhenCommissionNumberIsWhitespace_ShouldReturnNull() {
		// Given
		String commissionNumber = "   ";

		// When
		Double result = varService.prepareRequestAndTriggerVarInterface(commissionNumber);

		// Then
		assertNull(result);
		verify(varClient, never()).getAccessToken(anyString(), any());
		verify(varClient, never()).postRequest(anyString(), anyString(), any(), any());
	}

	@Test
	void prepareRequestAndTriggerVarInterface_WhenValuationResponseIsNull_ShouldReturnNull() {
		// Given
		String commissionNumber = "COM12345";

		when(varClient.getAccessToken(anyString(), eq(TokenResponse.class))).thenReturn(tokenResponseEntity);
		when(tokenResponseEntity.getBody()).thenReturn(tokenResponse);
		when(varClient.postRequest(anyString(), anyString(), any(ValuationRequest.class), eq(ValuationResponse.class)))
				.thenReturn(valuationResponseEntity);
		when(valuationResponseEntity.getBody()).thenReturn(null);

		// When
		Double result = varService.prepareRequestAndTriggerVarInterface(commissionNumber);

		// Then
		assertNull(result);
	}

	@Test
	void prepareRequestAndTriggerVarInterface_WhenRecordTypesIsNull_ShouldReturnNull() {
		// Given
		String commissionNumber = "COM12345";
		valuationResponse.setRecordTypes(null);

		when(varClient.getAccessToken(anyString(), eq(TokenResponse.class))).thenReturn(tokenResponseEntity);
		when(tokenResponseEntity.getBody()).thenReturn(tokenResponse);
		when(varClient.postRequest(anyString(), anyString(), any(ValuationRequest.class), eq(ValuationResponse.class)))
				.thenReturn(valuationResponseEntity);
		when(valuationResponseEntity.getBody()).thenReturn(valuationResponse);

		// When
		Double result = varService.prepareRequestAndTriggerVarInterface(commissionNumber);

		// Then
		assertNull(result);
	}

	@Test
	void prepareRequestAndTriggerVarInterface_WhenRecordTypesIsEmpty_ShouldReturnNull() {
		// Given
		String commissionNumber = "COM12345";
		valuationResponse.setRecordTypes(new ArrayList<>());

		when(varClient.getAccessToken(anyString(), eq(TokenResponse.class))).thenReturn(tokenResponseEntity);
		when(tokenResponseEntity.getBody()).thenReturn(tokenResponse);
		when(varClient.postRequest(anyString(), anyString(), any(ValuationRequest.class), eq(ValuationResponse.class)))
				.thenReturn(valuationResponseEntity);
		when(valuationResponseEntity.getBody()).thenReturn(valuationResponse);

		// When
		Double result = varService.prepareRequestAndTriggerVarInterface(commissionNumber);

		// Then
		assertNull(result);
	}

	@Test
	void prepareRequestAndTriggerVarInterface_WhenTokenResponseIsNull_ShouldReturnNull() {
		// Given
		String commissionNumber = "COM12345";

		when(varClient.getAccessToken(anyString(), eq(TokenResponse.class))).thenReturn(null);

		// When
		Double result = varService.prepareRequestAndTriggerVarInterface(commissionNumber);

		// Then
		assertNull(result);
		verify(varClient).getAccessToken(anyString(), eq(TokenResponse.class));
		verify(varClient, never()).postRequest(anyString(), anyString(), any(), any());
	}

	@Test
	void prepareRequestAndTriggerVarInterface_WhenMultipleRecordTypes_ShouldReturnFirstOrderPrice() {
		// Given
		String commissionNumber = "COM12345";

		RecordType130 recordType1 = new RecordType130();
		recordType1.setS13_Order_price(30000.00);

		RecordType130 recordType2 = new RecordType130();
		recordType2.setS13_Order_price(35000.00);

		List<RecordType130> recordTypes = new ArrayList<>();
		recordTypes.add(recordType1);
		recordTypes.add(recordType2);

		valuationResponse.setRecordTypes(recordTypes);

		when(varClient.getAccessToken(anyString(), eq(TokenResponse.class))).thenReturn(tokenResponseEntity);
		when(tokenResponseEntity.getBody()).thenReturn(tokenResponse);
		when(varClient.postRequest(anyString(), anyString(), any(ValuationRequest.class), eq(ValuationResponse.class)))
				.thenReturn(valuationResponseEntity);
		when(valuationResponseEntity.getBody()).thenReturn(valuationResponse);

		// When
		Double result = varService.prepareRequestAndTriggerVarInterface(commissionNumber);

		// Then
		assertNotNull(result);
		assertEquals(30000.00, result); // Should return first element's order price
	}

	@Test
	void prepareRequestAndTriggerVarInterface_WhenOrderPriceIsZero_ShouldReturnZero() {
		// Given
		String commissionNumber = "COM12345";
		RecordType130 recordType = new RecordType130();
		recordType.setS13_Order_price(0.0);

		List<RecordType130> recordTypes = new ArrayList<>();
		recordTypes.add(recordType);

		valuationResponse.setRecordTypes(recordTypes);

		when(varClient.getAccessToken(anyString(), eq(TokenResponse.class))).thenReturn(tokenResponseEntity);
		when(tokenResponseEntity.getBody()).thenReturn(tokenResponse);
		when(varClient.postRequest(anyString(), anyString(), any(ValuationRequest.class), eq(ValuationResponse.class)))
				.thenReturn(valuationResponseEntity);
		when(valuationResponseEntity.getBody()).thenReturn(valuationResponse);

		// When
		Double result = varService.prepareRequestAndTriggerVarInterface(commissionNumber);

		// Then
		assertNotNull(result);
		assertEquals(0.0, result);
	}

	@Test
	void prepareRequestAndTriggerVarInterface_WhenVarClientPostRequestReturnsNull_ShouldReturnNull() {
		// Given
		String commissionNumber = "COM12345";

		when(varClient.getAccessToken(anyString(), eq(TokenResponse.class))).thenReturn(tokenResponseEntity);
		when(tokenResponseEntity.getBody()).thenReturn(tokenResponse);
		when(varClient.postRequest(anyString(), anyString(), any(ValuationRequest.class), eq(ValuationResponse.class)))
				.thenReturn(null);

		// When
		Double result = varService.prepareRequestAndTriggerVarInterface(commissionNumber);

		// Then
		assertNull(result);
	}

	@Test
	void prepareRequestAndTriggerVarInterface_VerifyRequestBuiltCorrectly() {
		// Given
		String commissionNumber = "COM67890";
		RecordType130 recordType = new RecordType130();
		recordType.setS13_Order_price(45000.75);

		List<RecordType130> recordTypes = new ArrayList<>();
		recordTypes.add(recordType);

		valuationResponse.setRecordTypes(recordTypes);

		when(varClient.getAccessToken(anyString(), eq(TokenResponse.class))).thenReturn(tokenResponseEntity);
		when(tokenResponseEntity.getBody()).thenReturn(tokenResponse);
		when(varClient.postRequest(anyString(), anyString(), any(ValuationRequest.class), eq(ValuationResponse.class)))
				.thenReturn(valuationResponseEntity);
		when(valuationResponseEntity.getBody()).thenReturn(valuationResponse);

		// When
		Double result = varService.prepareRequestAndTriggerVarInterface(commissionNumber);

		// Then
		assertNotNull(result);
		assertEquals(45000.75, result);

		// Verify the request was built with correct values
		verify(varClient).postRequest(eq("https://api.var.example.com/valuation"), eq("test-access-token"),
				argThat(request -> {
					ValuationRequest req = (ValuationRequest) request;
					return OmConstants.FUNCTION_CODE.equals(req.getFunctionCode())
							&& commissionNumber.equals(req.getOrderNumber())
							&& OmConstants.RECORD_TYPE.equals(req.getRequestedRecordTypes());
				}), eq(ValuationResponse.class));
	}

	// ========== Additional Coverage Tests ==========

	@Test
	void getRecordType_WhenTokenResponseBodyIsNull_ShouldReturnNull() {
		// Given
		when(varClient.getAccessToken(anyString(), eq(TokenResponse.class))).thenReturn(tokenResponseEntity);
		when(tokenResponseEntity.getBody()).thenReturn(null);

		// When
		ValuationResponse result = varService.getRecordType(valuationRequest);

		// Then
		assertNull(result);
		verify(varClient, never()).postRequest(anyString(), anyString(), any(), any());
	}

	@Test
	void getRecordType_WhenValuationResponseEntityIsNull_ShouldReturnNull() {
		// Given
		when(varClient.getAccessToken(anyString(), eq(TokenResponse.class))).thenReturn(tokenResponseEntity);
		when(tokenResponseEntity.getBody()).thenReturn(tokenResponse);
		when(varClient.postRequest(anyString(), anyString(), eq(valuationRequest), eq(ValuationResponse.class)))
				.thenReturn(null);

		// When
		ValuationResponse result = varService.getRecordType(valuationRequest);

		// Then
		assertNull(result);
	}

	@Test
	void prepareRequestAndTriggerVarInterface_WhenOrderPriceIsNull_ShouldReturnNull() {
		// Given
		String commissionNumber = "COM12345";
		RecordType130 recordType = new RecordType130();
		recordType.setS13_Order_price(null);

		List<RecordType130> recordTypes = new ArrayList<>();
		recordTypes.add(recordType);

		valuationResponse.setRecordTypes(recordTypes);

		when(varClient.getAccessToken(anyString(), eq(TokenResponse.class))).thenReturn(tokenResponseEntity);
		when(tokenResponseEntity.getBody()).thenReturn(tokenResponse);
		when(varClient.postRequest(anyString(), anyString(), any(ValuationRequest.class), eq(ValuationResponse.class)))
				.thenReturn(valuationResponseEntity);
		when(valuationResponseEntity.getBody()).thenReturn(valuationResponse);

		// When
		Double result = varService.prepareRequestAndTriggerVarInterface(commissionNumber);

		// Then
		assertNull(result);
	}

	@Test
	void prepareRequestAndTriggerVarInterface_WhenNegativeOrderPrice_ShouldReturnNegativeValue() {
		// Given
		String commissionNumber = "COM12345";
		RecordType130 recordType = new RecordType130();
		recordType.setS13_Order_price(-5000.00);

		List<RecordType130> recordTypes = new ArrayList<>();
		recordTypes.add(recordType);

		valuationResponse.setRecordTypes(recordTypes);

		when(varClient.getAccessToken(anyString(), eq(TokenResponse.class))).thenReturn(tokenResponseEntity);
		when(tokenResponseEntity.getBody()).thenReturn(tokenResponse);
		when(varClient.postRequest(anyString(), anyString(), any(ValuationRequest.class), eq(ValuationResponse.class)))
				.thenReturn(valuationResponseEntity);
		when(valuationResponseEntity.getBody()).thenReturn(valuationResponse);

		// When
		Double result = varService.prepareRequestAndTriggerVarInterface(commissionNumber);

		// Then
		assertNotNull(result);
		assertEquals(-5000.00, result);
	}
}

