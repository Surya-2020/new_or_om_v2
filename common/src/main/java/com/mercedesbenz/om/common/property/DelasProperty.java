package com.mercedesbenz.om.common.property;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "delas")
public record DelasProperty(String scheme,
		                  String baseUrl, 
		                  String url, String techUser, DelasToken delasToken) {
	
	public record DelasToken(String baseUrl,
			               String clientId, 
			               String clientSecret) {

	}
}