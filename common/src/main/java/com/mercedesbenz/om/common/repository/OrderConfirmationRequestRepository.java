package com.mercedesbenz.om.common.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.mercedesbenz.om.common.entity.OrderConfirmationRequest;

@Repository
public interface OrderConfirmationRequestRepository extends JpaRepository<OrderConfirmationRequest, Long> {

	@Query(value = "SELECT * FROM order_confirmation_request ocr WHERE ocr.is_active = true AND DATE(ocr.created_date) < CURRENT_DATE", nativeQuery = true)
	List<OrderConfirmationRequest> getAllActiveOrderConfirmationRequest();

}
