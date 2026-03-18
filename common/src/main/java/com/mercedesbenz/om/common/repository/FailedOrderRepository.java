package com.mercedesbenz.om.common.repository;

import com.mercedesbenz.om.common.entity.AfabFailedOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FailedOrderRepository extends JpaRepository<AfabFailedOrder, Long> {

}
