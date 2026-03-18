package com.mercedesbenz.om.common.service.impl;

import static java.util.Objects.nonNull;

import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import com.mercedesbenz.om.common.client.AccessTokenClient;
import com.mercedesbenz.om.common.client.CusmesClient;
import com.mercedesbenz.om.common.dto.cusmes.MessageRequestEnvelope;
import com.mercedesbenz.om.common.dto.cusmes.MessageResponseEnvelope;
import com.mercedesbenz.om.common.dto.var.TokenResponse;
import com.mercedesbenz.om.common.exception.AccessTokenGenerationException;
import com.mercedesbenz.om.common.property.CusmesProperty;
import com.mercedesbenz.om.common.service.CusmesService;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public record CusmesServiceImpl(AccessTokenClient accessTokenClient, CusmesClient cusmesClient,
		CusmesProperty cusmesProperty) implements CusmesService {

	@Override
	public TokenResponse getAccessToken() {
		var responseEntity = accessTokenClient.getAccessToken(TokenResponse.class, cusmesProperty);
		if (nonNull(responseEntity)) {
			return responseEntity.getBody();
		}
		return null;

	}

	@Override
	public MessageResponseEnvelope getCusmesResponse(MessageRequestEnvelope request) {
		var tokenResponse = getAccessToken();
		if (nonNull(tokenResponse)) {
			log.info("Access token generated successfully");
			String url = buildUrl().build().toUriString();
			var responseEnity = cusmesClient.postRequest(url, tokenResponse.getAccessToken(),
					cusmesProperty.cusmesToken().baseAuthToken(), request, MessageResponseEnvelope.class);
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
		return UriComponentsBuilder.newInstance().scheme(cusmesProperty.scheme()).host(cusmesProperty.baseUrl())
				.path(cusmesProperty.url());
	}
}
