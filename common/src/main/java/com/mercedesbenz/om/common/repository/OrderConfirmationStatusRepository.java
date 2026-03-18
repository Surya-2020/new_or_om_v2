package com.mercedesbenz.om.common.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mercedesbenz.om.common.entity.OrderConfirmationStatus;

@Repository
public interface OrderConfirmationStatusRepository extends JpaRepository<OrderConfirmationStatus, Long> {

	OrderConfirmationStatus findByConfirmationStatus(String string);

}
