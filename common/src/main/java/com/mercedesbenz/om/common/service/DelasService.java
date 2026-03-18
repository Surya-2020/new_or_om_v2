package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.dto.delas.OrderConfirmationRequestDTO;
import com.mercedesbenz.om.common.dto.delas.OrderConfirmationResponse;
import com.mercedesbenz.om.common.dto.var.TokenResponse;

public interface DelasService {
	
	TokenResponse getAccessToken();
    
	OrderConfirmationResponse getOrderConfirmationPdfDocument(OrderConfirmationRequestDTO request);
}
