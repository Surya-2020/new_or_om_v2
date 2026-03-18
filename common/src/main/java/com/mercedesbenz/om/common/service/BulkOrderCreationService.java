package com.mercedesbenz.om.common.service;

import java.util.List;

import com.mercedesbenz.om.common.dto.SessionOrderRequest;
import com.mercedesbenz.om.common.entity.Order;

public interface BulkOrderCreationService {

	List<Order> createBulkOrdersForDE(SessionOrderRequest request);

	List<Order> createBulkOrdersForMOC(SessionOrderRequest request);
}
