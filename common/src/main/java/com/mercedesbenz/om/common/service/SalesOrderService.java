package com.mercedesbenz.om.common.service;


import com.mercedesbenz.om.common.dto.AbhScopeDto;
import com.mercedesbenz.om.common.dto.SalesOrderDetailsDto;
import com.mercedesbenz.om.common.dto.page.PageableRequest;
import com.mercedesbenz.om.common.dto.request.IdSetRequest;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.enumeration.FileType;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import com.mercedesbenz.om.common.enumeration.OrderAmendStatus;
import org.springframework.data.domain.Page;

public interface SalesOrderService {

  Page<Order> search(long brandId, PageableRequest dto, boolean current, OrderAmendStatus amendStatus);

  Order findById(long id);

  Order filter(long brandId, String query);

  byte[] exportKpi(FileType fileType, String range);

  SalesOrderDetailsDto details(long id);

  SalesOrderDetailsDto edit(long id, SalesOrderDetailsDto dto, boolean sendToAFAB);

  Long updateOrder(long id, SalesOrderDetailsDto dto);

  Long sendToCesar(long id, SalesOrderDetailsDto dto);

  void send(Long id);

  void updateStatus(long brandId, IdSetRequest<Long> request);

  byte[] exportGeneral(long brandId, List<Long> ids, FileType fileType, String sheetName) throws IOException;

  byte[] exportLeasingList(long brandId, IdSetRequest<Long> request);

  List<String> generateGeneralFileName(long brandId, List<Long> ids, FileType fileType);

  void toggleVisibility(List<Long> ids, boolean value, long brandId);

  List<Long> ids(long brandId, String query);

  byte[] exportCarList(long brandId, LocalDate dateFrom, LocalDate dateTo, FileType fileType);

  String generateBwfpsPDFFileName(Long id);

  byte[] exportBwfpsPDF(Long id);

  List<AbhScopeDto> editAbhScopes(List<AbhScopeDto> dtos);

  void notifySalesKpiMonthlyReport();

  List<String> getFilterOptions(long brandId, String columnName, boolean current);

  List<Long> archiveOrRestore(List<Long> ids, boolean active, long brandId);

  void sodNotificationJob();

  List<Long> bulkSendToCesar(List<Long> ids, long brandId);

  Long updateOrder(long id);
}
