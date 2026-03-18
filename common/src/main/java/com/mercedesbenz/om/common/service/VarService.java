package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.dto.var.TokenResponse;
import com.mercedesbenz.om.common.dto.var.ValuationRequest;
import com.mercedesbenz.om.common.dto.var.ValuationResponse;

public interface VarService {
	
	ValuationResponse getRecordType(ValuationRequest request);
	
	TokenResponse getAccessToken();
	
	Double prepareRequestAndTriggerVarInterface(String commissionNumber);

}
