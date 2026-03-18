package com.mercedesbenz.om.common.service.impl;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;
import static java.util.Objects.nonNull;
import com.mercedesbenz.om.common.client.VarClient;
import com.mercedesbenz.om.common.dto.var.ValuationRequest;
import com.mercedesbenz.om.common.dto.var.ValuationResponse;
import com.mercedesbenz.om.common.property.VarProperty;
import com.mercedesbenz.om.common.dto.var.TokenResponse;
import com.mercedesbenz.om.common.service.VarService;
import com.mercedesbenz.om.common.util.OmConstants;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public record VarServiceImpl(VarClient varClient, VarProperty varProperty) implements VarService {

	private UriComponentsBuilder buildUrl() {
		return UriComponentsBuilder.newInstance().scheme(varProperty.scheme()).host(varProperty.baseUrl())
				.path(varProperty.url());

	}
	
	private UriComponentsBuilder buildUrlForToken() {
		return UriComponentsBuilder.newInstance().scheme(varProperty.scheme()).host(varProperty.varToken().baseUrl());
	}
	
	

	@Override
	public ValuationResponse getRecordType(ValuationRequest request) {
		var tokenResponse = getAccessToken();
		if (nonNull(tokenResponse)) {
			log.info("Access token generated successfully");
			String url = buildUrl().build().toUriString();
			var responseEnity = varClient.postRequest(url, tokenResponse.getAccessToken(), request,
					ValuationResponse.class);
			if (nonNull(responseEnity)) {
				return responseEnity.getBody();
			}
		} else {
			log.info("Access token generation is unsuccessful");
		}
		return null;
	}
	
	@Override
	public TokenResponse getAccessToken() {
		String url = buildUrlForToken().build().toUriString();
		var responseEntity=varClient.getAccessToken(url, TokenResponse.class);
		if(nonNull(responseEntity)) {
			return responseEntity.getBody();
		}
		return null;
	}
	
	@Override
	public Double prepareRequestAndTriggerVarInterface(String commissionNumber) {
		if (StringUtils.isNotBlank(commissionNumber)) {
			var request = ValuationRequest.builder().functionCode(OmConstants.FUNCTION_CODE)
					.orderNumber(commissionNumber).requestedRecordTypes(OmConstants.RECORD_TYPE).build();
			var response = getRecordType(request);
			if (nonNull(response) && nonNull(response.getRecordTypes())) {
				log.info("VAR response : {}", response);
				if (!response.getRecordTypes().isEmpty()) {
					return response.getRecordTypes().get(0).getS13_Order_price();
				}
			}
		}
		return null;

	}
}

