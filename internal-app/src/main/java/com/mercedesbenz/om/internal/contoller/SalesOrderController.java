package com.mercedesbenz.om.internal.contoller;


import static com.mercedesbenz.om.common.enumeration.FileType.CSV;
import static com.mercedesbenz.om.common.enumeration.FileType.PDF;
import static com.mercedesbenz.om.common.enumeration.FileType.XLSX;
import static com.mercedesbenz.om.common.export.util.FileNameUtils.Header.*;
import static com.mercedesbenz.om.common.export.util.FileNameUtils.Header.ATTACHMENT_SALES_KPI_FILENAME_MONTHLY;
import static com.mercedesbenz.om.common.util.OmConstants.*;
import static java.lang.String.format;
import static org.springframework.http.HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS;
import static org.springframework.http.HttpHeaders.CONTENT_DISPOSITION;

import com.mercedesbenz.om.common.dto.AbhScopeDto;
import com.mercedesbenz.om.common.dto.IdSetResponseDto;
import com.mercedesbenz.om.common.dto.SalesOrderDetailsDto;
import com.mercedesbenz.om.common.dto.SalesOrderOverviewDto;
import com.mercedesbenz.om.common.dto.page.PageableRequest;
import com.mercedesbenz.om.common.dto.request.ExportIdSetRequest;
import com.mercedesbenz.om.common.dto.request.IdSetRequest;
import com.mercedesbenz.om.common.dto.response.ResultPage;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.enumeration.FileType;
import com.mercedesbenz.om.common.enumeration.OrderAmendStatus;
import com.mercedesbenz.om.common.enumeration.OrderConfirmationOriginEnum;
import com.mercedesbenz.om.common.enumeration.TimeRange;
import com.mercedesbenz.om.common.mapper.IdSetRequestMapper;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.OrderAmendmentSettingsService;
import com.mercedesbenz.om.common.service.OrderConfirmationService;
import com.mercedesbenz.om.common.service.SalesOrderService;
import com.mercedesbenz.om.common.service.StockVehicleCommissionNumberService;
import com.mercedesbenz.om.common.util.ApplicationContextUtil;
import com.mercedesbenz.om.common.util.OmConstants;
import com.mercedesbenz.om.common.dto.orderconfirmation.OrderConfirmationRequestDto;
import jakarta.validation.Valid;

import java.io.IOException;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RestController
@RequestMapping(path = "/api/sales-order/v1")
@RequiredArgsConstructor
public class SalesOrderController {

  private final AuthorityHelper authorityHelper;
  private final SalesOrderService salesOrderService;
  private final ApplicationContextUtil applicationContextUtil;
  private final OrderConfirmationService orderConfirmationService;
  private final StockVehicleCommissionNumberService stockVehicleService;
  private final OrderAmendmentSettingsService orderAmendmentSettingsService;
  @PostMapping("/search")
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_SOD_READ_ORDER')")
  public ResponseEntity<ResultPage<SalesOrderOverviewDto>> search(@RequestParam long brandId,
      @RequestBody PageableRequest pageableRequest,
      @RequestParam(defaultValue = "true") boolean current,
      @RequestParam(defaultValue = "ALL") OrderAmendStatus amendStatus) {
    log.info("Entering search with brandId: {}, query: {}, current: {}", brandId, pageableRequest,
        current);
    return ResponseEntity.ok(
        new ResultPage<>(salesOrderService.search(brandId, pageableRequest, current, amendStatus)
                                          .map(source ->
                                              SalesOrderOverviewDto.fromOrder(source,
                                                  applicationContextUtil.isExternalApp(),orderAmendmentSettingsService))));
  }

  @GetMapping("/filter-options")
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_SOD_READ_ORDER')")
  public ResponseEntity<List<String>> getFilterOptions(@RequestParam long brandId,
      @RequestParam String columnName,
      @RequestParam(defaultValue = "true") boolean current) {
    log.info("Entering ids with brandId: {}, columnName: {}", brandId, columnName);
    return ResponseEntity.ok(salesOrderService.getFilterOptions(brandId, columnName, current));
  }

  @GetMapping("/ids")
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_SOD_READ_ORDER')")
  public ResponseEntity<List<Long>> search(@RequestParam long brandId,
      @RequestParam(required = false) String query) {
    log.info("Entering ids with brandId: {}, query: {}", brandId, query);
    return ResponseEntity.ok(salesOrderService.ids(brandId, query));
  }

  @GetMapping("/{id}/details")
  @PreAuthorize("hasAnyRole('OR_SOD_READ_ORDER')")
  public ResponseEntity<SalesOrderDetailsDto> details(@PathVariable("id") long id) {
    log.info("Entering sales order details with id: {}", id);
    return ResponseEntity.ok(salesOrderService.details(id));
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasAnyRole('OR_SOD_UPDATE_ORDER')")
  public ResponseEntity<SalesOrderDetailsDto> edit(@PathVariable("id") long id,
      @RequestBody SalesOrderDetailsDto dto,
      @RequestParam(defaultValue = "true") boolean sendToAFAB) {
    log.info("Entering edit with id: {}, dto: {}, sendToAFAB: {}", id, dto, sendToAFAB);
    return ResponseEntity.ok(salesOrderService.edit(id, dto, sendToAFAB));
  }
  
  

  @GetMapping("/filter")
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_SOD_READ_ORDER')")
  public ResponseEntity<Order> filter(@RequestParam long brandId,
      @RequestParam(required = false) String query) {
    log.info("Entering filter with brandId: {}, query: {}", brandId, query);
    return ResponseEntity.ok(salesOrderService.filter(brandId, query));
  }

  @GetMapping("/export")
  public ResponseEntity<ByteArrayResource> exportCsv(@RequestParam FileType fileType,
                                                     @RequestParam TimeRange timeRange) {
    var range = timeRange.getTimeRange();
    log.info("Entering exportKpi with fileType: {}, range: {}", fileType, range);
    var isComplete = range.equals(TimeRange.COMPLETE.getTimeRange());
    return ResponseEntity.ok()
            .contentType(MediaType.asMediaType(fileType.getMediaType()))
            .header(CONTENT_DISPOSITION, format(isComplete ?
                            ATTACHMENT_SALES_KPI_FILENAME_COMPLETE :
                            ATTACHMENT_SALES_KPI_FILENAME_MONTHLY,
                    DateTimeFormatter.ofPattern(SALES_KPI_FILE_NAME_TIMESTAMP)
                            .format(Instant.now().atZone(ZoneId.of(BERLIN_TIMEZONE))))
                    + fileType.getExtension())
            .header(ACCESS_CONTROL_EXPOSE_HEADERS, CONTENT_DISPOSITION)
            .body(new ByteArrayResource(salesOrderService.exportKpi(fileType, range)));
  }

  @PatchMapping("/archive-or-restore")
  @PreAuthorize("hasAnyRole('OR_SOD_READ_ORDER')")
  public ResponseEntity<IdSetResponseDto> archiveOrRestore(@RequestParam boolean active,
      @RequestBody IdSetRequest<Long> request,
      @RequestParam long brandId) {
    log.info("Entering archiveOrRestore with request: {}, active: {}", request, active);
    return ResponseEntity.ok(IdSetRequestMapper.INSTANCE.mapIdsToResponse(
        salesOrderService.archiveOrRestore(request.getIds(), active, brandId)));
  }

  @GetMapping("/{id}/afab")
  @PreAuthorize("hasRole('OR_SOD_UPDATE_ORDER')")
  public void send(@PathVariable Long id) {
    log.info("Entering AFAB with id: {}", id);
    salesOrderService.send(id);
  }

  @PutMapping("/status")
  @PreAuthorize("hasAnyRole('OR_SOD_UPDATE_ORDER')")
  public void updateStatus(@RequestParam long brandId,
      @RequestBody @Valid IdSetRequest<Long> request) {
    log.info("Entering update with brandId: {}, request: {}", brandId, request);
    salesOrderService.updateStatus(brandId, request);
  }

  @PostMapping("/export/general")
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_SOD_READ_ORDER')")
  public ResponseEntity<ByteArrayResource> exportGeneral(@RequestParam long brandId,
      @RequestBody @Valid ExportIdSetRequest<Long> request) throws IOException {
    log.info("Entering exportCsvGeneral with brandId: {}, request: {}", brandId, request);
    request.validateFileType(CSV, XLSX);

    var fileName = salesOrderService.generateGeneralFileName(brandId, request.getIds(),
        request.getFileType());
    return ResponseEntity.ok()
                         .contentType(
                             MediaType.asMediaType(request.getFileType()
                                                          .getMediaType()))
                         .header(CONTENT_DISPOSITION, fileName.get(1))
                         .header(ACCESS_CONTROL_EXPOSE_HEADERS,
                             CONTENT_DISPOSITION)
                         .body(new ByteArrayResource(
                             salesOrderService.exportGeneral(brandId, request.getIds(),
                                 request.getFileType(), fileName.get(0))));
  }

  @PatchMapping
  @PreAuthorize("hasAnyRole('OR_SOD_UPDATE_ORDER')")
  public ResponseEntity<Void> toggleVisibility(@RequestBody IdSetRequest<Long> request,
      @RequestParam boolean value,
      @RequestParam long brandId) {
    log.info("Entering toggleVisibility with request: {}, value: {}", request, value);
    salesOrderService.toggleVisibility(request.getIds(), value, brandId);
    return ResponseEntity.noContent()
                         .build();
  }

  @PostMapping("/upload")
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_SOD_READ_CREATE_STOCK_VEHICLES')")
  public ResponseEntity<Void> uploadExcel(@RequestParam("file") MultipartFile file,
      @RequestParam long brandId) {
    log.info("Entering uploadExcel with brandId: {}", brandId);
    return ResponseEntity
        .status(stockVehicleService.uploadExcel(file, brandId))
        .build();
  }

  @GetMapping("/export/sales-kpi")
  public void notifySalesKpiMonthlyReport() {
    log.info("Entering Sales KPI monthly report generator at :{}", LocalDateTime.now());
    salesOrderService.notifySalesKpiMonthlyReport();
  }

  @PostMapping("/export/leasing-list")
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_SOD_READ_CREATE_LEASING_INFO')")
  public ResponseEntity<ByteArrayResource> exportLeasingList(@RequestParam long brandId,
      @RequestBody @Valid ExportIdSetRequest<Long> request) {
    log.info("Entering exportCsvGeneral with brandId: {}, request: {}", brandId, request);
    request.validateFileType(XLSX);
    return ResponseEntity.ok()
                         .contentType(
                             MediaType.asMediaType(XLSX.getMediaType()))
                         .header(CONTENT_DISPOSITION,
                             ATTACHMENT_LEASING_FAKTOR_FILENAME.formatted(
                                 DateTimeFormatter.ofPattern(YYYYMMDD_HHMM)
                                                  .format(Instant.now(Clock.systemUTC())
                                                                 .atZone(
                                                                     ZoneId.of(BERLIN_TIMEZONE))))
                             + request.getFileType()
                                      .getExtension())
                         .header(ACCESS_CONTROL_EXPOSE_HEADERS,
                             CONTENT_DISPOSITION)
                         .body(new ByteArrayResource(
                             salesOrderService.exportLeasingList(brandId, request)));
  }


  @GetMapping("/export/car-list")
  @PreAuthorize("hasAnyRole('OR_SOD_READ_CREATE_LEASING_INFO')")
  public ResponseEntity<ByteArrayResource> exportCarList(@RequestParam long brandId,
      @RequestParam LocalDate dateFrom, @RequestParam LocalDate dateTo,
      @RequestParam FileType fileType) {
    log.info("Entering exportCsvCarList() with brandId:{}  date from: {} date to:{} fileType: {}",
        brandId, dateFrom, dateTo, fileType);
    return ResponseEntity.ok()
                         .contentType(
                             MediaType.asMediaType(fileType.getMediaType()))
                         .header(CONTENT_DISPOSITION,
                             format(ATTACHMENT_CAR_LIST_FILENAME,
                                 DateTimeFormatter.ofPattern(OmConstants.CSV_FILE_NAME_TIMESTAMP)
                                                  .format(Instant.now()
                                                                 .atZone(ZoneId.of(
                                                                     OmConstants.BERLIN_TIMEZONE))))
                             + fileType.getExtension())
                         .header(ACCESS_CONTROL_EXPOSE_HEADERS,
                             CONTENT_DISPOSITION)
                         .body(new ByteArrayResource(
                             salesOrderService.exportCarList(brandId, dateFrom, dateTo, fileType)));
  }

  @GetMapping("/export/pdf")
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_SOD_READ_ORDER')")
  public ResponseEntity<ByteArrayResource> exportPDF(@RequestParam long brandId,
      @RequestParam Long id) {
    log.info("Entering export pdf with id: {}", id);

    return ResponseEntity.ok()
                         .contentType(MediaType.asMediaType(PDF.getMediaType()))
                         .header(CONTENT_DISPOSITION,
                             salesOrderService.generateBwfpsPDFFileName(id))
                         .header(ACCESS_CONTROL_EXPOSE_HEADERS,
                             CONTENT_DISPOSITION)
                         .body(new ByteArrayResource(salesOrderService.exportBwfpsPDF(id)));
  }

  @PutMapping("/abh")
  @PreAuthorize("hasAnyRole('OR_SOD_UPDATE_ORDER')")
  public ResponseEntity<List<AbhScopeDto>> editAbhScopes(@RequestBody List<AbhScopeDto> dtos) {
    log.info("Entering abh scope edit with dtos: {}", dtos);
    return ResponseEntity.ok(salesOrderService.editAbhScopes(dtos));
  }

  @PutMapping("update-order/{id}")
  @PreAuthorize("hasAnyRole('OR_MOC_SOD_ORDERREPLICATION')")
  public ResponseEntity<Long> updateOrder(@PathVariable("id") long id,
                                                   @RequestBody SalesOrderDetailsDto dto) {
    log.info("Entering updateOrder with id: {}, dto: {}", id, dto);
    return ResponseEntity.ok(salesOrderService.updateOrder(id, dto));
  }

  @PutMapping("/{id}/send-to-cesar")
  @PreAuthorize("hasAnyRole('OR_SOD_CREATE_CESAR_ORDER')")
  public ResponseEntity<Long> sendToCesar(@PathVariable("id") long id,
                                                          @RequestBody SalesOrderDetailsDto dto) {
    log.info("Entering sendToCesar with id: {}, dto: {}", id, dto);
    return ResponseEntity.ok(salesOrderService.sendToCesar(id, dto));
  }
  
  @PutMapping("/{id}/update")
  @PreAuthorize("hasAnyRole('OR_SOD_UPDATE_ORDER')")
  public ResponseEntity<Long> deleteCommissionNumber(@PathVariable("id") long id) {
    log.info("Entering update order with id: {}, dto: {}", id);
    return ResponseEntity.ok(salesOrderService.updateOrder(id));
  }

  @PutMapping("/bulk/send-to-cesar")
  @PreAuthorize("hasAnyRole('OR_SOD_CREATE_CESAR_ORDER')")
  public ResponseEntity<List<Long>> bulkSendToCesar(@RequestBody IdSetRequest<Long> request,
                                                           @RequestParam long brandId) {
    log.info("Entering bulkSendToCesar with request: {}, brandId: {}", request, brandId);
    return ResponseEntity.ok(salesOrderService.bulkSendToCesar(request.getIds(), brandId));
  }
  
  @PostMapping("/order-confirmation")
  @PreAuthorize("hasAnyRole('OR_SOC_WRITE_AOC')")
  public ResponseEntity<Long> triggerOrderConfirmation(@RequestParam OrderConfirmationOriginEnum orderConfirmationOriginEnum,@RequestParam Long brandId, @RequestBody OrderConfirmationRequestDto request) {
	  return ResponseEntity.ok(orderConfirmationService.triggerOrderConfirmation(orderConfirmationOriginEnum,request,brandId));  
	}
}
