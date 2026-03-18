package com.mercedesbenz.om.common.property;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "cusmes")
public record CusmesProperty(String scheme, 
		String baseUrl, 
		String url,String chunksize, String retryLimit,
		CusmesToken cusmesToken) {

	public record CusmesToken(String baseUrl,
			String clientId, 
			String clientSecret, 
			String scope, 
			String baseAuthToken) {

	}
}
