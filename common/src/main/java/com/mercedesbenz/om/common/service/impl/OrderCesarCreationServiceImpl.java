package com.mercedesbenz.om.common.service.impl;


import static com.mercedesbenz.om.common.util.OmConstants.DEALER_ORDER_SEQUENCE_NAME;
import static java.util.Objects.nonNull;
import static org.apache.commons.lang3.StringUtils.EMPTY;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import com.mercedesbenz.om.common.repository.MasterDataRepository;
import org.springframework.stereotype.Service;

import com.mercedesbenz.om.common.client.CesarClient;
import com.mercedesbenz.om.common.dto.OrderRequestDto;
import com.mercedesbenz.om.common.entity.BrandAdditionalOrderInfo;
import com.mercedesbenz.om.common.entity.CustomerInfo;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.enumeration.MasterDataType;
import com.mercedesbenz.om.common.repository.OrderRepository;
import com.mercedesbenz.om.common.service.OrderCesarCreationService;
import com.mercedesbenz.om.common.util.CesarPayloadCreationUtils;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class OrderCesarCreationServiceImpl implements OrderCesarCreationService {

	private final MasterDataRepository masterDataRepository;
	private final OrderRepository orderRepository;
	private final CesarClient cesarClient;

	@Override
	public void create(Order order, BrandAdditionalOrderInfo brandInfo, CustomerInfo customerInfo) {
		String commissionNumber = order.getNumber();
		log.info("Cesar Order creation for order with commission number {} started", commissionNumber);
		var brandId = order.getBrand().getId();
		try {
			order.setTransmissionFailure(false);	
			if (nonNull(order.getErrorReason())) {
				order.setErrorReason(null);
			}
			var portfolio = masterDataRepository.findByPortfolioIdAndBrandIdAndType(order.getPortfolioId(), brandId, MasterDataType.SALES_TYPES.getTypeId());
			setDealerOrderNumber(order);
			
			OrderRequestDto cesarRequest = CesarPayloadCreationUtils.createCesarOrderRequest(order, customerInfo, portfolio, brandInfo);
			var recordMetadata = cesarClient.sendRequest(cesarRequest);
			if (nonNull(recordMetadata))
				order.setTransferRequestTimestamp(Instant.now());
			else
				order.setTransmissionFailure(true);

		} catch (Exception exp) {
			order.setTransmissionFailure(true);
			log.error("Error occurred in Cesar flow: {}", exp.getMessage());
		}
	}


	private void setDealerOrderNumber(Order order) {
		order.setDealerOrderNumber(orderRepository.getdealerOrderNumber(DEALER_ORDER_SEQUENCE_NAME));
	}

	
}
