package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.dto.cusmes.MessageRequestEnvelope;
import com.mercedesbenz.om.common.dto.cusmes.MessageResponseEnvelope;
import com.mercedesbenz.om.common.dto.var.TokenResponse;

public interface CusmesService {
	
    TokenResponse getAccessToken();
    
	MessageResponseEnvelope getCusmesResponse(MessageRequestEnvelope request);

}
