package com.mercedesbenz.om.common.repository;

import com.mercedesbenz.om.common.entity.AbhScope;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AbhScopeRepository extends JpaRepository<AbhScope, Long> {

  Optional<AbhScope> findByGcApprovalNumber(String gcApprovalNumber);

  List<AbhScope> findByOrderId(Long orderId);

  Optional<List<AbhScope>> findByOrderIdAndAbhId(Long orderId, String abhId);

  void deleteByOrderId(Long orderId);

}
