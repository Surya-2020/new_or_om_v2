package com.mercedesbenz.om.common.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mercedesbenz.om.common.entity.OrderAmendment;

public interface OrderAmendmentRepository extends JpaRepository<OrderAmendment, Long> {

	@Query("SELECT o FROM OrderAmendment o WHERE o.session.id = :sessionId")
	OrderAmendment getOrderAmendmentBySessionId(@Param("sessionId") Long sessionId);
	
	@Query("SELECT o FROM OrderAmendment o WHERE o.order.id = :orderId and sendToAfab=true ORDER BY id DESC LIMIT 1")
	OrderAmendment getPreviousOrderState(@Param("orderId") Long orderId);
	
	@Query("SELECT o FROM OrderAmendment o WHERE o.order.id = :orderId ORDER BY id DESC LIMIT 1")
	Optional<OrderAmendment> getOrderAmendmentByOrderId(@Param("orderId") Long orderId);
} 
