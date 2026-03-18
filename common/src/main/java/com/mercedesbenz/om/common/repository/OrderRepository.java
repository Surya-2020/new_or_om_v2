package com.mercedesbenz.om.common.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mercedesbenz.om.common.dto.notification.order.OrderDto;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.enumerated.Color;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import com.mercedesbenz.om.common.repository.criteria.OrderCriteriaRepository;
import jakarta.transaction.Transactional;

import jakarta.transaction.Transactional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long>, OrderCriteriaRepository {

  String SELECT_BY_COMMISSION_NUMBER_AND_BRAND_ID_QUERY = """
      select * from order_management.order
       where
       commission_number is not null and
       trim(commission_number) <> '' and
       CAST(commission_number AS bigint) >= ?2 and
       CAST(commission_number AS bigint) <= ?3 and
       brand_id = ?1 and active = true
      """;
  String SELECT_BY_BAUMUSTER_PREFIX_AND_BRAND_ID = """
      select max(o.commission_number)
      from order_management.order o
      where SUBSTRING(o.baumuster, 1,3) IN :prefix
      AND date_part('Year', requested_delivery_date_from) = :year
      AND commission_number is not null
      AND o.brand_id= :brandId
      """;

  Optional<Order> findByNumberAndBrand_CustomerNumberAndVisible(String number,
      String customerNumber, boolean visible);

  Optional<Order> findByNumberAndBrand_CustomerNumber(String number, String customerNumber);

  Optional<Order> findByNumber(String number);
  
  Optional<Order> findByNumberAndActiveTrue(String number);

  List<Order> findAllByIdInAndActiveAndBrand_Id(List<Long> id, boolean active, long brandId);

  boolean existsByExternalReferenceNumberAndStatus_StateNotIn(String externalRefNumber,
      List<StatusState> states);

  Optional<Order> findByExternalReferenceNumberAndActive(String externalReferenceNumber,
      boolean active);

  List<Order> findAllByActiveAndBrand_Id(boolean active, long brandId);

  List<Order> findAllByActiveAndVisibleNotAndIdIn(boolean active, boolean visible, List<Long> ids);

  List<Order> findAllByActiveAndBrand_IdAndVisibleNot(boolean active, long brandId,
      boolean visible);

  @Modifying
  @Query(value = "update order_management.order set visible=:visible where active=:active and brand_id=:brandId", nativeQuery = true)
  void updateAllByActiveAndBrand_IdAndVisibleNot(boolean active, long brandId, boolean visible);

  @Modifying
  @Query(value = "update order_management.order set visible=:visible where active=:active and id in :ids", nativeQuery = true)
  void updateAllByActiveAndVisibleNotAndIdIn(boolean active, boolean visible, List<Long> ids);

  boolean existsByBelnrAndNumberIsNotNull(Long belnr);

  boolean existsByBelnrAndPkwAndNumberIsNull(Long belnr, boolean pkw);

  boolean existsByExternalReferenceNumberAndPkwAndNumberIsNull(String ExternalReferenceNumber,
      boolean pkw);

  @Query(value = "SELECT nextval('bwfps_order_commission_number_sequence')", nativeQuery = true)
  BigDecimal getNextValueFromBwfpsOrderCommissionNumberSequence();

  List<Order> findAllByBrand_IdAndActiveNot(long brandId, boolean active);

  List<Order> findAllByActiveNotAndIdIn(boolean active, List<Long> ids);

  List<Order> findAllByBrand_CustomerNumberAndStatus_ColorAndActive(String customerNumber,
      Color color, boolean active);

  Optional<Order> findByNumberAndBrand_CustomerNumberAndActive(String number,
      String customerNumber, boolean active);

  List<Order> findAllByBrand_CustomerNumberAndStatus_ColorAndActiveAndNumberIn(
      String customerNumber,
      Color color, boolean active, Set<String> ids);

//  @Query(value = "select max(cast(right(commission_number,5) as integer)) + 1 "
//      + "from order_management.order o "
//      + "where commission_number is not null "
//      + "  and date_part('Year', now()) = date_part('Year', created_date) -- only consider orders from this year"
//      + "  and left(commission_number,1) = ?1 --baumuster starts with"
//      + "  and brand_id =  ?2 ", nativeQuery = true)
//  Long getNextSequence(String baumusterPrefix, long brandId);

  @Query(value = SELECT_BY_BAUMUSTER_PREFIX_AND_BRAND_ID, nativeQuery = true)
  String getNextSequence(@Param("prefix") List<String> baumusterPrefixes,
      @Param("brandId") long brandId, @Param("year") int year);

  List<Order> findAllByActiveAndVisibleAndBrand_Id(boolean active, boolean visible, long brandId);

  @Query(value = SELECT_BY_COMMISSION_NUMBER_AND_BRAND_ID_QUERY, nativeQuery = true)
  List<Order> findByBrandIdAndInCommissionNumberRange(long brandId, long commissionNumberFrom,
      long commissionNumberTo);

  List<Order> findByBrandIdAndPortfolioIdAndBaumusterAndActiveTrueOrderById(long brandId, long portfolioId,
                                                      String baumuster);

  List<Order> findAllByBrand_Id(long brandId);

  List<Order> findAllByExternalReferenceNumber(String externalReferenceNumber);

  List<Order> findAllByNumberInAndActiveAndBrandId(Collection<String> commissionNumbers,
      boolean active, long brandId);

  long countAllByExternalOrderIdIn(List<String> externalOrderIdIn);

  List<Order> findAllByActive(boolean active);

  @Query(value = "select new com.mercedesbenz.om.common.dto.notification.order.OrderDto(id, brand, status) from Order where active=true")
  List<OrderDto> fetchAllActiveOrders();
  
  @Query(value = "select nextval(:dealerOrderSequenceName)")
  Long getdealerOrderNumber(@Param("dealerOrderSequenceName")  String dealerOrderSequenceName);

  List<Order> findAllByBrandIdAndActiveAndNumberIn(Long brandId, boolean active, List<String> commissionNumbers);

  List<Order> findAllByBrandIdAndActive(Long brandId, boolean active);
  
  @Query(value = "select * from order_management.order "
	         + "where o.active=:active "
	         + "and o.brand_id= :brandId "
	         + "and o.baumuster= :baumuster"  		         
	         + "and (model_year IS NULL OR TRIM(model_year)='')"
	        ,nativeQuery = true)
  List<Order> findAllByBrandIdAndActiveAndBaumusterAndModelYearIsNullOrEmpty(Long brandId, boolean active, String baumuster);
	  
	  @Query(value = "select o.brand_id AS brandId, COUNT(*) AS orderCount "
				 + "from order_management.order o "
				 + "JOIN order_management.order_amendment_settings oas ON o.brand_id = oas.brand_id "
		         + "where o.active= true "
		         + "and o.changeability_date IS NOT NULL "
		         + "and o.changeability_date > CURRENT_DATE "
		         + "and (o.changeability_date + (oas.configuration_freeze_point * INTERVAL '1 day')) "
		         + "BETWEEN CURRENT_DATE AND CURRENT_DATE + INTERVAL '3 days' "
		         + "and o.brand_id in (:brandId) "
		         + "GROUP BY o.brand_id "
		         + "HAVING COUNT(*) >= 1"
		        ,nativeQuery = true)
	  List<Object[]> fetchOrderCountForConfigChangeByBrandID(@Param("brandId")List<Long> configChangeBrandIds);

	@Query(value = "select o.brand_id AS brandId, COUNT(*) AS orderCount "
				 + "from order_management.order o "
				 + "JOIN order_management.order_amendment_settings oas ON o.brand_id = oas.brand_id "
		         + "where o.active = true "
		         + "and o.changeability_date IS NOT NULL "
		         + "and o.changeability_date > CURRENT_DATE "
		         + "and (o.changeability_date + (oas.type_freeze_point * INTERVAL '1 day')) "
		         + "BETWEEN CURRENT_DATE AND CURRENT_DATE + INTERVAL '3 days' "
		         + "and o.brand_id in (:brandId) "
		         + "GROUP BY o.brand_id "
		         + "HAVING COUNT(*) >= 1"
		        ,nativeQuery = true)
	List<Object[]> fetchOrderCountForTypeChangeByBrandID(@Param("brandId")List<Long> typeBrandIds);

    @Query(value = "SELECT count(o) FROM order_management.order o WHERE o.id != :orderId AND o.external_order_id = :externalOrderId", nativeQuery = true)
    long countByExternalOrderId(@Param("orderId") Long orderId, @Param("externalOrderId") String externalOrderId);

    boolean existsByNumberAndIdNot(String number, Long id);

	List<Order> findByIdIn(List<Long> ids);
	
	@Query(value = "SELECT * from order_management.order o where o.active=true and o.brand_id = :brandId and o.commission_number IN :commissionNumbers", nativeQuery = true)
	List<Order> findByNumbersAndActiveTrue(@Param("commissionNumbers") List<String> commissionNumbers,@Param("brandId") Long brandId);

	@Query(value = "SELECT * from order_management.order o where o.active=true and o.brand_id = :brandId and o.external_order_id IN :externalOrderIds", nativeQuery = true)
	List<Order> findByExtOrderIdndActiveTrue(@Param("externalOrderIds") List<String> externalOrderIds,@Param("brandId") Long brandId);

	@Query(value = "SELECT * from order_management.order o where o.active=true and o.brand_id = :brandId and DATE(o.created_date) IN :dates", nativeQuery = true)
	List<Order> findByOrderDateAndActiveTrue(@Param("dates") List<LocalDate> dates, @Param("brandId") Long brandId);
	
	@Transactional
	@Modifying
	@Query(value = "update order_management.order set order_confirmation_status_id = :confirmationStatusId where commission_number IN :commissionNumbers", nativeQuery = true)
	void bulkUpdateConfirmationStatus(@Param("confirmationStatusId")Long confirmationStatusId, @Param("commissionNumbers")List<String> commissionNumbers);

	@Query(value = "SELECT o.* from order_management.order"
			+ " o inner join  order_management.order_status os ON o.status_id = os.id"
			+ "  WHERE o.active=true and o.is_aoc_trigger_eligible=true "
			+ "and o.metadata is not null and o.metadata ->> :key = :value"
			+ " and os.state IN  (:statusState)", nativeQuery = true)
	List<Order> findOrdersForAOCTrigger(@Param("key") String key, @Param("value") String value,
			@Param("statusState") List<String> statusState);
}
