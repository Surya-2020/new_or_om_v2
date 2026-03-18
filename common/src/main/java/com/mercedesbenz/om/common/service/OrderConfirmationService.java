package com.mercedesbenz.om.common.service;

import java.util.List;

import com.mercedesbenz.om.common.dto.orderconfirmation.OrderConfirmationRequestDto;
import com.mercedesbenz.om.common.entity.Contact;
import com.mercedesbenz.om.common.entity.OrderConfirmationRequest;
import com.mercedesbenz.om.common.enumeration.OrderConfirmationOriginEnum;

public interface OrderConfirmationService {

	Long triggerOrderConfirmation(OrderConfirmationOriginEnum orderConfirmationOriginEnum, OrderConfirmationRequestDto request, Long brandId);

	List<OrderConfirmationRequest> getActiveOrderConfirmationRequest();
	
	void saveOrderConfirmationRequest(OrderConfirmationRequest request);
	
	List<Contact> getAllContactsFromBrand(Long brandId);
}
