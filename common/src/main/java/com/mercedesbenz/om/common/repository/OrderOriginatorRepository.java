package com.mercedesbenz.om.common.repository;

import com.mercedesbenz.om.common.entity.OrderOriginator;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderOriginatorRepository extends JpaRepository<OrderOriginator, Long> {
    OrderOriginator findByCode(String code);
}
