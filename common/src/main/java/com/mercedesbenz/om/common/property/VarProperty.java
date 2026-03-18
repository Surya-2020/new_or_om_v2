package com.mercedesbenz.om.common.property;

import org.springframework.boot.context.properties.ConfigurationProperties;


@ConfigurationProperties(prefix = "var")
public record VarProperty(String scheme,
		                  String baseUrl, 
		                  String url, VarToken varToken) {
	
	public record VarToken(String baseUrl,
			               String clientId, 
			               String clientSecret) {

	}


}
