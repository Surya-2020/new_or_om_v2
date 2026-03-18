package com.mercedesbenz.om.common.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mercedesbenz.om.common.entity.VanDCData;

@Repository
public interface VanDCDataRepository extends JpaRepository<VanDCData, Long> {

  List<VanDCData> findByCommissionNumber(String commissionNumber);

	@Query(value = "SELECT * FROM order_management.vandc_data "
			+ "WHERE commission_number = :commissionNumber and version_number is not null "
			+ "ORDER BY CAST(version_number AS BIGINT) DESC " + "LIMIT 1", nativeQuery = true)
  Optional<VanDCData> findFirstByCommissionNumberOrderByVersionNumberDesc(@Param("commissionNumber") String commissionNumber);

  @Query(value = "with latest_record as ( select distinct on (v.commission_number)  * from order_management.vandc_data v "
			 + "where NOT EXISTS ( SELECT 1 FROM order_management.order o where o.commission_number = v.commission_number) "
			 + "and v.source like '%event.vandc.globalorderreplication.confidential%' "	        
	         + "and v.customer_number = :customerNumber "
	         + "and v.ordering_market = :orderingMarket "
	         + "and v.baumuster like CONCAT('%',:baumuster,'%') "
	         + "and (v.model_year IS NULL OR TRIM(v.model_year)='') "
	         + "and v.delivery_period IS NOT NULL "
	         + "and v.commission_number IS NOT NULL "
	         + "and ( (:accuracyType = 'Month' and TO_DATE(v.delivery_period::TEXT, 'YYYY-MM-DD') >= DATE_TRUNC('month', CAST(:requestedDeliveryDate AS DATE)) "
	         + "and TO_DATE(v.delivery_period::TEXT, 'YYYY-MM-DD') < DATE_TRUNC('month', CAST(:requestedDeliveryDate AS DATE)) + INTERVAL '1 month') "
	         + "OR  (:accuracyType = 'Week' and TO_DATE(v.delivery_period, 'YYYY-MM-DD') >= GREATEST("
	         + "DATE_TRUNC('week', CAST(:requestedDeliveryDate AS DATE)),"
	         + "DATE_TRUNC('month', CAST(:requestedDeliveryDate AS DATE))) "
	         + "and TO_DATE(v.delivery_period, 'YYYY-MM-DD') < LEAST("
	         + "DATE_TRUNC('week',CAST(:requestedDeliveryDate AS DATE)) + INTERVAL '7 days', "
	         + "DATE_TRUNC('month', CAST(:requestedDeliveryDate AS DATE)) + INTERVAL '1 month')"
	         + "and v.delivery_period NOT LIKE '%-00')) "
	         + "and TO_DATE(v.not_amendable, 'YYYY-MM-DD') >= CURRENT_DATE "
	         + "and v.is_valid_customer = 'true' "
	         + "and (v.annulment IS NULL OR v.annulment <>'9') "
	         + "and ( :applyFilter = false OR TRIM(v.national_sales_type) IN (:dummyNst)) "
	         + "order by v.commission_number ,v.created_date desc) "
	         + ", onerecord AS (select ls.*, ROW_NUMBER() OVER (ORDER BY ls.not_amendable ASC, ls.confirmed_production_date ASC) AS rn "
	         + "from latest_record ls) select * from onerecord WHERE rn = 1"
	        ,nativeQuery = true)
  VanDCData findPreBookingByBaumusterAndOrderingMarketAndModelYearIsNullOrEmpty( @Param("baumuster")String baumuster,
			  @Param("orderingMarket")String orderingMarket,
			  @Param("accuracyType")String accuracyType,
			  @Param("requestedDeliveryDate")LocalDate requestedDeliveryDate, @Param("customerNumber")String customerNumber, 
			  @Param("dummyNst")List<String> nstArray, @Param("applyFilter")boolean applyFilter);

  @Query(value = "with latest_record as ( select distinct on (v.commission_number)  * from order_management.vandc_data v "
			+ "where NOT EXISTS ( SELECT 1 FROM order_management.order o where o.commission_number = v.commission_number) "
			+ "and v.source like '%event.vandc.globalorderreplication.confidential%' "
			+ "and v.customer_number = :customerNumber "
			+ "and v.ordering_market = :orderingMarket "
			+ "and v.baumuster like CONCAT('%',:baumuster,'%') "
			+ "and (v.model_year IS NULL OR TRIM(v.model_year)='') "
			+ "and v.delivery_period IS NOT NULL "
			+ "and v.commission_number IS NOT NULL "
			+ "and ( (:accuracyType = 'Month' and TO_DATE(v.delivery_period::TEXT, 'YYYY-MM-DD') >= DATE_TRUNC('month', CAST(:requestedDeliveryDate AS DATE)) "
			+ "and TO_DATE(v.delivery_period::TEXT, 'YYYY-MM-DD') < DATE_TRUNC('month', CAST(:requestedDeliveryDate AS DATE)) + INTERVAL '1 month') "
			+ "OR  (:accuracyType = 'Week' and TO_DATE(v.delivery_period, 'YYYY-MM-DD') >= GREATEST("
			+ "DATE_TRUNC('week', CAST(:requestedDeliveryDate AS DATE)),"
			+ "DATE_TRUNC('month', CAST(:requestedDeliveryDate AS DATE))) "
			+ "and TO_DATE(v.delivery_period, 'YYYY-MM-DD') < LEAST("
			+ "DATE_TRUNC('week',CAST(:requestedDeliveryDate AS DATE)) + INTERVAL '7 days', "
			+ "DATE_TRUNC('month', CAST(:requestedDeliveryDate AS DATE)) + INTERVAL '1 month')"
			+ "and v.delivery_period NOT LIKE '%-00')) "
			+ "and TO_DATE(v.not_amendable, 'YYYY-MM-DD') >= CURRENT_DATE "
			+ "and v.is_valid_customer = 'true' "
			+ "and (v.annulment IS NULL OR v.annulment <>'9') "
			+ "and ( :applyFilter = false OR TRIM(v.national_sales_type) IN (:dummyNst)) "
			+ "order by v.commission_number ,v.created_date desc) "
			+ ", onerecord AS (select ls.*, ROW_NUMBER() OVER (ORDER BY ls.not_amendable ASC, ls.confirmed_production_date ASC) AS rn "
			+ "from latest_record ls) select * from onerecord WHERE rn <= :requiredCount"
			,nativeQuery = true)
  List<VanDCData> findAllPreBookingByBaumusterAndOrderingMarketAndModelYearIsNullOrEmpty( @Param("baumuster")String baumuster,
																							@Param("orderingMarket")String orderingMarket,
																							@Param("accuracyType")String accuracyType,
																							@Param("requestedDeliveryDate")LocalDate requestedDeliveryDate, @Param("customerNumber")String customerNumber,
																							@Param("dummyNst")List<String> nstArray, @Param("applyFilter")boolean applyFilter,
																							@Param("requiredCount")long requiredCount);
	
 @Query(value = "with latest_record as ( select distinct on (v.commission_number)  * from order_management.vandc_data v "
 			 + "where NOT EXISTS ( SELECT 1 FROM order_management.order o where o.commission_number = v.commission_number) "
 			 + "and v.source like '%event.vandc.globalorderreplication.confidential%' "	        
	         + "and v.customer_number = :customerNumber "
	         + "and v.ordering_market = :orderingMarket "
	         + "and v.baumuster like CONCAT('%',:baumuster,'%') "
	         + "and (v.model_year IS NULL OR TRIM(v.model_year)='') "
	         + "and v.delivery_period IS NOT NULL "
	         + "and v.commission_number IS NOT NULL "
	         + "and ( (:accuracyType = 'Month' and TO_DATE(v.delivery_period::TEXT, 'YYYY-MM-DD') >= DATE_TRUNC('month', CAST(:requestedDeliveryDate AS DATE)) "
	         + "and TO_DATE(v.delivery_period::TEXT, 'YYYY-MM-DD') < DATE_TRUNC('month', CAST(:requestedDeliveryDate AS DATE)) + INTERVAL '1 month') "
	         + "OR  (:accuracyType = 'Week' and TO_DATE(v.delivery_period, 'YYYY-MM-DD') >= GREATEST("
	         + "DATE_TRUNC('week', CAST(:requestedDeliveryDate AS DATE)),"
	         + "DATE_TRUNC('month', CAST(:requestedDeliveryDate AS DATE))) "
	         + "and TO_DATE(v.delivery_period, 'YYYY-MM-DD') < LEAST("
	         + "DATE_TRUNC('week',CAST(:requestedDeliveryDate AS DATE)) + INTERVAL '7 days', "
	         + "DATE_TRUNC('month', CAST(:requestedDeliveryDate AS DATE)) + INTERVAL '1 month')"
	         + "and v.delivery_period NOT LIKE '%-00')) "
	         + "and TO_DATE(v.not_amendable, 'YYYY-MM-DD') >= CURRENT_DATE "
	         + "and v.is_valid_customer = 'true' "
	         + "and (v.annulment IS NULL OR v.annulment <>'9') "
	         + "and ( :applyFilter = false OR TRIM(v.national_sales_type) IN (:dummyNst)) "
	         + "order by v.commission_number ,v.created_date desc) "
	         + "select * from latest_record ls order by ls.not_amendable asc, ls.confirmed_production_date asc"
	        ,nativeQuery = true)
 List<VanDCData> findAllByBaumusterAndOrderingMarketAndModelYearIsNullOrEmpty(
		  @Param("baumuster")String baumuster, 
		  @Param("orderingMarket")String orderingMarket,
		  @Param("accuracyType")String accuracyType,
		  @Param("requestedDeliveryDate")LocalDate requestedDeliveryDate, @Param("customerNumber")String customerNumber, 
		  @Param("dummyNst")List<String> nstArray, @Param("applyFilter")boolean applyFilter);


	@Modifying
	@Transactional
	@Query(value = "DELETE FROM order_management.vandc_data v " +
			"WHERE v.ordering_market IN :markets " +
			"AND (v.model_year IS NULL OR TRIM(v.model_year)='') " +
			"AND TO_DATE(v.not_amendable, 'YYYY-MM-DD') < CURRENT_DATE " +
			"AND v.last_modified_date::date < :date", nativeQuery = true)
	int delete507EntriesOlderThan4Months(@Param("markets") List<String> markets,
										 @Param("date") LocalDate date);

	@Modifying
	@Transactional
	@Query(value = "DELETE FROM order_management.vandc_data v " +
			"WHERE v.ordering_market IN :markets " +
			"AND (v.model_year IS NULL OR TRIM(v.model_year)='') " +
			"AND v.last_modified_date::date < :date " +
			"AND v.commission_number IN (select commission_number from order_management.order)", nativeQuery = true)
	int delete507EntriesOlderThanMonth(@Param("markets") List<String> markets,
									   @Param("date") LocalDate date);

	@Modifying
	@Transactional
	@Query(value = "DELETE FROM order_management.vandc_data v " +
			"WHERE v.ordering_market NOT IN :markets " +
			"AND v.last_modified_date::date < :date", nativeQuery = true)
	int deleteOtherEntriesOlderThanMonth(@Param("markets") List<String> markets,
										 @Param("date") LocalDate date);
	
	@Query(value = "SELECT * FROM order_management.vandc_data v " +
			"WHERE v.commission_number IN :commissionNumber " +
			"and (v.model_year IS NULL OR TRIM(v.model_year)='') " +
			"and v.source like '%event.vandc.globalorderreplication.confidential%' " +
			"AND v.is_valid_customer = 'true' order by v.created_date desc", nativeQuery = true)
	List<VanDCData> findByCommissionBumberInAndValidCustomer(@Param("commissionNumber")Set<String> preBookingcommissionNumbers);

	@Query(value = "SELECT distinct on (v.commission_number) * FROM order_management.vandc_data v " +
			"WHERE v.commission_number IN :commissionNumbers " +
			"and (v.model_year IS NULL OR TRIM(v.model_year)='') " +
			"and v.source like '%event.vandc.globalorderreplication.confidential%' " +
			"and (v.annulment IS NULL OR v.annulment <>'9')" +
			"order by v.commission_number, v.created_date desc", nativeQuery = true)
	List<VanDCData> findAllByCommissionBumberInPreBookings(@Param("commissionNumbers")Set<String> preBookingcommissionNumbers);

	@Modifying
	@Transactional
	@Query(value = "UPDATE order_management.vandc_data "
			+ "set annulment = :annulment , last_modified_date = CURRENT_TIMESTAMP, last_modified_by = 'SYSTEM',is_valid_customer = 'false'"
			+ "WHERE commission_number IN :commissionNumber "
			+ "and (annulment IS NULL OR annulment <>'9') "
			+ "and (model_year IS NULL OR TRIM(model_year)='') "
			+ "and source like '%event.vandc.globalorderreplication.confidential%' ", nativeQuery = true)
	void updatePreBooingWithCancellationCode(@Param("commissionNumber")Set<String> existingOrderCommissionNumber,
			@Param("annulment")String annulment);

}
