package com.mercedesbenz.om.common.repository;

import static com.mercedesbenz.om.common.util.OmConstants.AMENDMENT_RETRY_LIMIT;

import com.mercedesbenz.om.common.entity.AfabOrderQueue;
import java.util.Collection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface AfabOrderQueueRepository extends JpaRepository<AfabOrderQueue, Long> {

  @Query(value = "select * from order_management.afab_order_queue a "
      + "where a.type in :queueTypes and (a.type !=4 or a.execution_delay_in_minutes is null "
      + "or a.created_date + INTERVAL '1 Minutes' * a.execution_delay_in_minutes < now() at time zone 'utc')"
      + "order by a.priority, a.id for update skip locked limit 1", nativeQuery = true)
  AfabOrderQueue getNextInQueueFor(@Param("queueTypes") Collection<Integer> queueTypes);

  @Modifying
  @Transactional
  @Query(value = "insert into order_management.afab_order_queue(type, order_id) "
      + "select 3, id from order_management.order where active = true "
      + "and commission_number is not null and is_valid = true "
      + "and status_id in (select id from order_management.order_status where color in ('RED', 'DARKGREY', 'VIOLET', 'GREEN')) "
      + "and id not in (select order_id from order_management.afab_order_queue where type in (0, 1, 2));", nativeQuery = true)
  void addOrdersForReplication();

  @Modifying
  @Transactional
  @Query(value =
      "insert into order_management.afab_order_queue(type, order_id, priority, created_date) "
          + "select 1, id, 1, now() from order_management.order where active = true "
          + "and status_id in (select id from order_management.order_status where state in :statusStates) "
          + "and brand_id in (select id from order_management.brand where name in :brands and prebooking = true and enhanced_prebooking = false) "
          + "and id not in (select order_id from order_management.afab_order_queue)"
          + "and (afab_process_count <= " + AMENDMENT_RETRY_LIMIT
          + " or afab_process_count is null);", nativeQuery = true)
  void addOrdersForAmendmentRetry(@Param("statusStates") Collection<String> statusStates,
      @Param("brands") Collection<String> brands);
}

