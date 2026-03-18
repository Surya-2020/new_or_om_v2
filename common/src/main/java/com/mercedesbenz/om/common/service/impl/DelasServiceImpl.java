package com.mercedesbenz.om.common.service.impl;

import static java.util.Objects.nonNull;

import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import com.mercedesbenz.om.common.client.AccessTokenClient;
import com.mercedesbenz.om.common.client.DelasClient;
import com.mercedesbenz.om.common.dto.delas.OrderConfirmationRequestDTO;
import com.mercedesbenz.om.common.dto.delas.OrderConfirmationResponse;
import com.mercedesbenz.om.common.dto.var.TokenResponse;
import com.mercedesbenz.om.common.exception.AccessTokenGenerationException;
import com.mercedesbenz.om.common.property.DelasProperty;
import com.mercedesbenz.om.common.service.DelasService;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public record DelasServiceImpl(AccessTokenClient accessTokenClient, DelasClient delasClient,
		DelasProperty delasProperty) implements DelasService {

	@Override
	public TokenResponse getAccessToken() {
		var responseEntity = accessTokenClient.getAccessToken(TokenResponse.class, delasProperty);
		if (nonNull(responseEntity)) {
			return responseEntity.getBody();
		}
		return null;
	}

	@Override
	public OrderConfirmationResponse getOrderConfirmationPdfDocument(OrderConfirmationRequestDTO request) {
		var tokenResponse = getAccessToken();
		if (nonNull(tokenResponse)) {
			log.info("Access token generated successfully");
			String url = buildUrl().build().toUriString();
			var responseEnity = delasClient.postRequest(url, tokenResponse.getAccessToken(), request,
					OrderConfirmationResponse.class);
			if (nonNull(responseEnity)) {
				return responseEnity.getBody();
			}
		} else {
			log.info("Access token generation is unsuccessful");
			throw new AccessTokenGenerationException("Access token generation is unsuccessful");
		}
		return null;
	}

	private UriComponentsBuilder buildUrl() {
		return UriComponentsBuilder.newInstance().scheme(delasProperty.scheme()).host(delasProperty.baseUrl())
				.path(delasProperty.url());
	}
}
