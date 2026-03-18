package com.mercedesbenz.om.common.service.impl;

import static com.mercedesbenz.om.common.util.OmConstants.COMMA;
import static java.util.Objects.nonNull;
import static java.util.stream.IntStream.range;
import static org.apache.commons.collections4.CollectionUtils.isNotEmpty;

import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Service;

import com.mercedesbenz.om.common.dto.SessionOrderRequest;
import com.mercedesbenz.om.common.entity.DeliveryLocation;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.repository.BulkOrderDetailsRepository;
import com.mercedesbenz.om.common.service.BrandOrderInfoService;
import com.mercedesbenz.om.common.service.BulkOrderCreationService;
import com.mercedesbenz.om.common.service.DeliveryLocationService;
import com.mercedesbenz.om.common.service.OrderOriginatorService;
import com.mercedesbenz.om.common.service.SessionService;
import com.mercedesbenz.om.common.util.OmConstants;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class BulkOrderCreationServiceImpl implements BulkOrderCreationService {

	private final OrderOriginatorService orderOriginatorService;
	private final DeliveryLocationService deliveryLocationService;
	private final BrandOrderInfoService brandOrderInfoService;
	private final SessionService sessionService;
	private final OrderServiceImpl orderServiceImpl;
	private final BulkOrderDetailsRepository bulkOrderDetailsRepository;

	@Override
	public List<Order> createBulkOrdersForDE(SessionOrderRequest request) {
		var session = sessionService.findById(request.getId());
		var externalOrderIds = getExternalOrderIdsFromBulkOrderDtls(session.getId());
		var portfolio = session.getMasterData();
		var brand = session.getBrand();
		var baumuster = portfolio.getBaumuster();
		DeliveryLocation deliveryLocation =orderServiceImpl.resolveActiveDeliveryLocation(portfolio.getDeliveryLocation(),baumuster, brand.getId());

		var orginator = orderOriginatorService.findByCode(OmConstants.UI);
		var brandAdditionalOrderInfo = brandOrderInfoService.getOrderTransmissionSettings(brand.getId());
		var orderList = range(0, request.getVehiclesToOrder()).mapToObj(
				i -> orderServiceImpl.process(request, isNotEmpty(externalOrderIds) ? externalOrderIds.get(i) : null,
						portfolio, session, session.getBaseVehicleInfo(), deliveryLocation, orginator,
						brandAdditionalOrderInfo, request.getPricingDate(), request.getIsBulkOrder()))
				.toList();
		return orderList;

	}

	@Override
	public List<Order> createBulkOrdersForMOC(SessionOrderRequest request) {
		var session = sessionService.findById(request.getId());
		var externalOrderIds = getExternalOrderIdsFromBulkOrderDtls(session.getId());
		var portfolio = session.getMasterData();
		var brand = session.getBrand();

		var orginator = orderOriginatorService.findByCode(OmConstants.UI);
		var brandAdditionalOrderInfo = brandOrderInfoService.getOrderTransmissionSettings(brand.getId());

		var orderList = range(0, request.getVehiclesToOrder()).mapToObj(
				i -> orderServiceImpl.process(request, isNotEmpty(externalOrderIds) ? externalOrderIds.get(i) : null,
						portfolio, session, session.getBaseVehicleInfo(), null, orginator, brandAdditionalOrderInfo,
						request.getPricingDate(), request.getIsBulkOrder()))
				.toList();

		return orderList;

	}

	public List<String> getExternalOrderIdsFromBulkOrderDtls(Long sessionId) {
		var externalOrderId = bulkOrderDetailsRepository.getExternalOrderIdsFromSession(sessionId);
		if (nonNull(externalOrderId) && !externalOrderId.isEmpty() && !externalOrderId.get(0).isEmpty()) {
			return Arrays.asList(externalOrderId.get(0).split(COMMA));
		}
		return null;
	}
}
