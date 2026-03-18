package com.mercedesbenz.om.common.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mercedesbenz.om.common.entity.BulkOrderDetails;

import jakarta.transaction.Transactional;

public interface BulkOrderDetailsRepository extends JpaRepository<BulkOrderDetails, Long> {

	@Query(value = "SELECT * FROM bulk_order_details bod WHERE bod.bulk_order_master_id = :masterId and is_active=true ORDER BY bod.id", nativeQuery = true)
	List<BulkOrderDetails> findByBulkOrderMasterIdAndActiveTrue(@Param("masterId") Long bulkOrderMasterId);

	@Query(value = "SELECT * FROM bulk_order_details bod WHERE bod.status='CREATED' and is_active=true ORDER BY bod.id limit 5 ", nativeQuery = true)
	List<BulkOrderDetails> getBulkOrderDetailsForBuildabilityCheck();

	@Query(value = "SELECT * FROM bulk_order_details bod WHERE bod.order_status='PLACED' and is_active=true ORDER BY bod.id limit 5 ", nativeQuery = true)
	List<BulkOrderDetails> getBulkOrderDetailsForOrderPlacement();

	@Query(value = "SELECT * FROM bulk_order_details b where b.session_id = :sessionId and is_active=true", nativeQuery = true)
	Optional<BulkOrderDetails> getBulkOrderDetailFromSessionId(@Param("sessionId") Long sessionId);

	@Query("SELECT b.externalOrderIds FROM BulkOrderDetails b WHERE b.session.id = :sessionId and isActive=true")
	List<String> getExternalOrderIdsFromSession(@Param("sessionId") Long sessionId);

	Optional<BulkOrderDetails> findByIdAndIsActiveTrue(Long detailId);

	@Query(value = "SELECT * FROM bulk_order_details bod WHERE bod.bulk_order_master_id = :masterId ORDER BY bod.id", nativeQuery = true)
	List<BulkOrderDetails> findByBulkOrderMasterId(@Param("masterId") Long bulkOrderMasterId);

	@Query(value = "SELECT * FROM bulk_order_details bod WHERE bod.bulk_order_master_id = :masterId and bod.status = :status and bod.order_status IS NOT NULL  ORDER BY bod.id", nativeQuery = true)
	List<BulkOrderDetails> findProcessedBulkOrderDetails(@Param("masterId") Long bulkOrderMasterId, String status);

	@Query(value = "SELECT COUNT(*) FROM bulk_order_details bod WHERE bod.bulk_order_master_id = :masterId", nativeQuery = true)
	long getBulkOrderDetailsCount(@Param("masterId") Long bulkOrderMasterId);

	@Query(value = "SELECT COUNT(*) FROM bulk_order_details bod WHERE bod.bulk_order_master_id = :masterId and bod.is_active = true", nativeQuery = true)
	long getBulkOrderDetailsCountAndActive(@Param("masterId") Long bulkOrderMasterId);
	
	@Query(value = "SELECT COUNT(*) FROM bulk_order_details bod WHERE bod.bulk_order_master_id = :masterId and bod.is_active = false", nativeQuery = true)
	long getBulkOrderDetailsCountAndInActive(@Param("masterId") Long bulkOrderMasterId);

	@Query(value = "SELECT COUNT(*) FROM bulk_order_details bod WHERE bod.bulk_order_master_id = :masterId and bod.status = :status  and bod.is_active = true", nativeQuery = true)
	long getDetailCountForAllGreen(@Param("masterId") Long bulkOrderMasterId, @Param("status") String status);

	@Transactional
	@Modifying
	@Query(value = "update order_management.bulk_order_details set order_status = :status where bulk_order_master_id = :masterId and is_active=true", nativeQuery = true)
	void updateOrderStatusToPlaced(@Param("masterId") Long bulkOrderMasterId, @Param("status") String status);

	@Transactional
	@Modifying
	@Query(value = "update order_management.bulk_order_details set is_active = false where bulk_order_master_id = :masterId and is_active=true", nativeQuery = true)
	void disableActiveBulkOrder(@Param("masterId") Long bulkOrderMasterId);

	@Query(value = "SELECT distinct b.bulk_order_master_id from bulk_order_details b where b.is_active=true", nativeQuery = true)
	List<Long> getAllBulkOrderMasterFromDetails();

	@Query(value = "SELECT COUNT(b) FROM bulk_order_details b WHERE b.bulk_order_master_id = :masterId AND b.order_status IN :statuses AND b.is_active = true", nativeQuery = true)
	long getCountForBulkOrderDetailsProcessed(@Param("masterId") Long masterId, List<String> statuses);

	@Transactional
	@Modifying
	@Query(value = "update order_management.bulk_order_details set status = 'RED', error_msg = :errorMsg where id = :detailsId", nativeQuery = true)
	void saveErrorForBuildabilityCheck(@Param("detailsId") Long detailsId, @Param("errorMsg") String errorMsg);

	@Transactional
	@Modifying
	@Query(value = "update order_management.bulk_order_details set order_status = 'FAILED', error_msg = :errorMsg  where id = :detailsId", nativeQuery = true)
	void saveErrorForOrderPlacement(@Param("detailsId") Long detailsId, @Param("errorMsg") String errorMsg);
   

}
