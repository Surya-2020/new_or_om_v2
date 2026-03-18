package com.mercedesbenz.om.common.repository.criteria;

import java.time.LocalDate;
import java.util.List;

import com.mercedesbenz.om.common.enumeration.OrderAmendStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.mercedesbenz.om.common.dto.OrderExportDto;
import com.mercedesbenz.om.common.dto.page.PageableRequest;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.enumerated.Color;
import com.mercedesbenz.om.common.export.model.SalesOrderKpiCompleteContentHolder;
import com.mercedesbenz.om.common.export.model.SalesOrderKpiMonthlyContentHolder;
import com.mercedesbenz.om.common.repository.projection.CountPerMonthProjection;

public interface OrderCriteriaRepository {
    Page<Order> findAllActiveByExternalReferenceNumberAndBrandCustomerNumberAndVisible(boolean active, String externalReferenceNumber, boolean visible, String customerNumber, Pageable pageable);

    List<Order> findAllActiveByExternalReferenceNumberAndBrandCustomerNumberAndVisible(boolean active, String externalReferenceNumber, boolean visible, String customerNumber);

//    Page<Order> findAllByBrandIdInAndQuery(long brandId, String query, boolean active, int page, int pageSize, boolean direction, String name);

    List<Long> fetchIdsByBrandIdAndQuery(long brandId, String query, boolean active);
    List<SalesOrderKpiCompleteContentHolder> findKpiOrders();

    List<CountPerMonthProjection> countAllByBaumusterAndNstAndBrandIdAndColorAndPdi(String baumuster, String nst, long brandId, String color, int year);

    Page<Order> findAllByBrandIdInAndQueryAndActive(long brandId, PageableRequest dto, boolean active, OrderAmendStatus amendStatus, List<Integer> activeFreezePoints);

    List<Order> findAllByIbisNumberMappingCriteria(String brandName, boolean active, Color statusColor);
    
    List<Order> findByCreatedDateRange(long brandId, LocalDate  dateFrom, LocalDate  dateTo);
    
    List<SalesOrderKpiMonthlyContentHolder> getSalesOrderMonthlyReport();

    List<String> getDistinctValuesByColumnNameAndActiveAndBrand_Id(String columnName, boolean active, long brandId);
    
    List<OrderExportDto> findAllByActiveAndBrandId(long brandId, boolean isExternal, int offset, int batchSize);

	List<OrderExportDto> findAllByActiveAndBrandIdAndIdsIn(List<Long> ids, long brandId);
}
